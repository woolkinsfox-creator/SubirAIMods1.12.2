package com.mpseguidorpro.mod;

import com.seguidorpro.mod.client.SkinManagerSeguidor;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.entity.RenderSeguidor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.*;

@SideOnly(Side.CLIENT)
public class MPSeguidorClient extends MPSeguidorMod.ServerProxy {
    private static final Map<UUID, ResourceLocation> SKINS_SINCRONIZADAS = new HashMap<UUID, ResourceLocation>();
    private static final Map<UUID, ResourceLocation> ULTIMA_EN_MANAGER = new HashMap<UUID, ResourceLocation>();
    private static final Set<UUID> PETICIONES_ENVIADAS = new HashSet<UUID>();
    private static Field campoSkinsBase = null;
    private int tickScan = 0;

    static {
        try {
            campoSkinsBase = SkinManagerSeguidor.class.getDeclaredField("SKINS");
            campoSkinsBase.setAccessible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<UUID, ResourceLocation> obtenerMapaSkinsBase() {
        try {
            if (campoSkinsBase != null) {
                return (Map<UUID, ResourceLocation>) campoSkinsBase.get(null);
            }
        } catch (Exception ignored) {}
        return null;
    }

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);
        RenderingRegistry.registerEntityRenderingHandler(EntitySeguidor.class, RenderSeguidorMP::new);
    }

    public static void aplicarSkinRemota(UUID uuid, byte[] bytes) {
        if (uuid == null || bytes == null || bytes.length == 0) return;
        Minecraft.getMinecraft().addScheduledTask(() -> {
            try {
                BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
                if (img != null) {
                    DynamicTexture tex = new DynamicTexture(img);
                    ResourceLocation rl = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("mp_seg_" + uuid.toString(), tex);
                    SKINS_SINCRONIZADAS.put(uuid, rl);
                    ULTIMA_EN_MANAGER.put(uuid, rl);
                    Map<UUID, ResourceLocation> baseMap = obtenerMapaSkinsBase();
                    if (baseMap != null) {
                        baseMap.put(uuid, rl);
                    }
                }
            } catch (Exception ignored) {}
        });
    }

    @SubscribeEvent
    public void alDesconectar(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        SKINS_SINCRONIZADAS.clear();
        ULTIMA_EN_MANAGER.clear();
        PETICIONES_ENVIADAS.clear();
        Map<UUID, ResourceLocation> baseMap = obtenerMapaSkinsBase();
        if (baseMap != null) {
            baseMap.clear();
        }
    }

    @SubscribeEvent
    public void alAparecerSeguidor(EntityJoinWorldEvent event) {
        if (!event.getWorld().isRemote || !(event.getEntity() instanceof EntitySeguidor)) return;
        EntitySeguidor seg = (EntitySeguidor) event.getEntity();
        UUID segId = seg.getUniqueID();
        UUID duenoId = seg.getDuenoUUID();

        if (!SKINS_SINCRONIZADAS.containsKey(segId) && !PETICIONES_ENVIADAS.contains(segId)) {
            PETICIONES_ENVIADAS.add(segId);
            MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(duenoId, segId));
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        if (5 > ++this.tickScan) return;
        this.tickScan = 0;

        Map<UUID, ResourceLocation> baseMap = obtenerMapaSkinsBase();

        // 1. Detecta cualquier cambio directo en SkinManagerSeguidor.SKINS (funciona en solitario y multijugador)
        if (baseMap != null) {
            for (Map.Entry<UUID, ResourceLocation> entry : new HashMap<UUID, ResourceLocation>(baseMap).entrySet()) {
                UUID segId = entry.getKey();
                ResourceLocation actual = entry.getValue();
                if (actual == null) continue;

                ResourceLocation previa = ULTIMA_EN_MANAGER.get(segId);
                if (!actual.equals(previa)) {
                    ULTIMA_EN_MANAGER.put(segId, actual);
                    SKINS_SINCRONIZADAS.put(segId, actual);

                    UUID duenoId = buscarDuenoDeSeguidorEnMundo(mc, segId);
                    if (duenoId == null) duenoId = mc.player.getUniqueID();

                    byte[] pngBytes = extraerBytesRGBA(mc, actual);
                    if (pngBytes != null && pngBytes.length > 0) {
                        MPSeguidorMod.network.sendToServer(new PacketMPSkinSync(duenoId, segId, pngBytes));
                    }
                }
            }
        }

        // 2. Asegura que todos los seguidores cargados tengan su skin pedida al mundo
        for (Object obj : mc.world.loadedEntityList) {
            if (obj instanceof EntitySeguidor) {
                EntitySeguidor seg = (EntitySeguidor) obj;
                UUID segId = seg.getUniqueID();
                if (!SKINS_SINCRONIZADAS.containsKey(segId) && !PETICIONES_ENVIADAS.contains(segId)) {
                    PETICIONES_ENVIADAS.add(segId);
                    MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(seg.getDuenoUUID(), segId));
                }
            }
        }
    }

    private UUID buscarDuenoDeSeguidorEnMundo(Minecraft mc, UUID segId) {
        for (Object obj : mc.world.loadedEntityList) {
            if (obj instanceof EntitySeguidor) {
                EntitySeguidor seg = (EntitySeguidor) obj;
                if (seg.getUniqueID().equals(segId)) {
                    return seg.getDuenoUUID();
                }
            }
        }
        return null;
    }

    private byte[] extraerBytesRGBA(Minecraft mc, ResourceLocation loc) {
        try {
            ITextureObject texObj = mc.getTextureManager().getTexture(loc);
            if (texObj == null) {
                mc.getTextureManager().bindTexture(loc);
                texObj = mc.getTextureManager().getTexture(loc);
            }
            if (texObj == null) return null;

            int glId = texObj.getGlTextureId();
            if (0 >= glId) return null;

            GlStateManager.bindTexture(glId);
            int width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
            int height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
            if (0 >= width || 0 >= height) return null;

            ByteBuffer buffer = BufferUtils.createByteBuffer(width * height * 4);
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);

            BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; height > y; y++) {
                for (int x = 0; width > x; x++) {
                    int idx = (y * width + x) * 4;
                    int r = buffer.get(idx) & 0xFF;
                    int g = buffer.get(idx + 1) & 0xFF;
                    int b = buffer.get(idx + 2) & 0xFF;
                    int a = buffer.get(idx + 3) & 0xFF;
                    int argb = (a << 24) | (r << 16) | (g << 8) | b;
                    img.setRGB(x, y, argb);
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "PNG", baos);
            return baos.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    public static class RenderSeguidorMP extends RenderSeguidor {
        public RenderSeguidorMP(RenderManager manager) {
            super(manager);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntitySeguidor entity) {
            if (entity != null) {
                UUID id = entity.getUniqueID();
                ResourceLocation rl = SKINS_SINCRONIZADAS.get(id);
                if (rl != null) return rl;
                if (!PETICIONES_ENVIADAS.contains(id)) {
                    PETICIONES_ENVIADAS.add(id);
                    MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(entity.getDuenoUUID(), id));
                }
            }
            return super.getEntityTexture(entity);
        }
    }
}

