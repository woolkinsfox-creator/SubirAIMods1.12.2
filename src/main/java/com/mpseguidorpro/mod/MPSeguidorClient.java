package com.mpseguidorpro.mod; 
 
import com.seguidorpro.mod.entity.EntitySeguidor; 
import com.seguidorpro.mod.entity.RenderSeguidor; 
import net.minecraft.client.Minecraft; 
import net.minecraft.client.renderer.GlStateManager; 
import net.minecraft.client.renderer.entity.RenderManager; 
import net.minecraft.client.renderer.texture.DynamicTexture; 
import net.minecraft.client.renderer.texture.ITextureObject; 
import net.minecraft.nbt.NBTTagCompound; 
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
import java.nio.IntBuffer; 
import java.util.*; 
 
@SideOnly(Side.CLIENT) 
public class MPSeguidorClient extends MPSeguidorMod.ServerProxy { 
    private static final Map<UUID, ResourceLocation> SKINS_POR_SEGUIDOR = new HashMap<UUID, ResourceLocation>(); 
    private static final Map<UUID, String> ULTIMA_TEXTURA_BASE = new HashMap<UUID, String>(); 
    private static final Set<UUID> PETICIONES_ENVIADAS = new HashSet<UUID>(); 
    private int tickScan = 0; 
 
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
                    SKINS_POR_SEGUIDOR.put(uuid, rl); 
                } 
            } catch (Exception ignored) {} 
        }); 
    } 
 
    @SubscribeEvent 
    public void alDesconectar(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) { 
        SKINS_POR_SEGUIDOR.clear(); 
        ULTIMA_TEXTURA_BASE.clear(); 
        PETICIONES_ENVIADAS.clear(); 
    } 
 
    @SubscribeEvent 
    public void alAparecerSeguidor(EntityJoinWorldEvent event) { 
        if (!event.getWorld().isRemote || !(event.getEntity() instanceof EntitySeguidor)) return; 
        EntitySeguidor seg = (EntitySeguidor) event.getEntity(); 
        UUID segId = seg.getUniqueID(); 
        UUID duenoId = obtenerDuenoUUID(seg); 
        if (!SKINS_POR_SEGUIDOR.containsKey(segId) && !PETICIONES_ENVIADAS.contains(segId)) { 
            PETICIONES_ENVIADAS.add(segId); 
            MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(duenoId, segId)); 
        } 
    } 
 
    @SubscribeEvent 
    public void onClientTick(TickEvent.ClientTickEvent event) { 
        if (event.phase != TickEvent.Phase.END) return; 
        Minecraft mc = Minecraft.getMinecraft(); 
        if (mc.world == null || mc.player == null) return; 
        if (10 > ++this.tickScan) return; 
        this.tickScan = 0; 
 
        for (Object obj : mc.world.loadedEntityList) { 
            if (obj instanceof EntitySeguidor) { 
                EntitySeguidor seg = (EntitySeguidor) obj; 
                UUID segId = seg.getUniqueID(); 
                UUID duenoId = obtenerDuenoUUID(seg); 
                if (duenoId != null && duenoId.equals(mc.player.getUniqueID())) { 
                    verificarCambioSkinEnModBase(mc, seg, duenoId, segId); 
                } else if (!SKINS_POR_SEGUIDOR.containsKey(segId) && !PETICIONES_ENVIADAS.contains(segId)) { 
                    PETICIONES_ENVIADAS.add(segId); 
                    MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(duenoId, segId)); 
                } 
            } 
        } 
    } 
 
    private void verificarCambioSkinEnModBase(Minecraft mc, EntitySeguidor seg, UUID duenoId, UUID segId) { 
        try { 
            Object renderObj = mc.getRenderManager().getEntityRenderObject(seg); 
            if (!(renderObj instanceof RenderSeguidorMP)) return; 
            ResourceLocation baseLoc = ((RenderSeguidorMP) renderObj).obtenerTexturaOriginal(seg); 
            if (baseLoc == null) return; 
            String claveActual = baseLoc.toString(); 
            String clavePrevia = ULTIMA_TEXTURA_BASE.get(segId); 
            if (!claveActual.equals(clavePrevia)) { 
                ULTIMA_TEXTURA_BASE.put(segId, claveActual); 
                if (claveActual.contains("dynamic") || claveActual.contains("skin") || clavePrevia != null) { 
                    byte[] pngBytes = extraerBytesDeTexturaGL(mc, baseLoc); 
                    if (pngBytes != null && pngBytes.length > 0) { 
                        aplicarSkinRemota(segId, pngBytes); 
                        MPSeguidorMod.network.sendToServer(new PacketMPSkinSync(duenoId, segId, pngBytes)); 
                    } 
                } 
            } 
        } catch (Exception ignored) {} 
    } 
 
    private byte[] extraerBytesDeTexturaGL(Minecraft mc, ResourceLocation loc) { 
        try { 
            ITextureObject texObj = mc.getTextureManager().getTexture(loc); 
            if (texObj == null) return null; 
            int glId = texObj.getGlTextureId(); 
            if (0 >= glId) return null; 
            GlStateManager.bindTexture(glId); 
            int width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH); 
            int height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT); 
            if (0 >= width || 0 >= height) return null; 
            IntBuffer buffer = BufferUtils.createIntBuffer(width * height); 
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, 32993, 33639, buffer); 
            int[] pixels = new int[width * height]; 
            buffer.get(pixels); 
            BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB); 
            img.setRGB(0, 0, width, height, pixels, 0, width); 
            ByteArrayOutputStream baos = new ByteArrayOutputStream(); 
            ImageIO.write(img, "PNG", baos); 
            return baos.toByteArray(); 
        } catch (Exception e) { return null; } 
    } 
 
    private static UUID obtenerDuenoUUID(EntitySeguidor seg) { 
        try { 
            NBTTagCompound tag = new NBTTagCompound(); 
            seg.writeToNBT(tag); 
            String s = tag.getString("DuenoUUID"); 
            if (!s.isEmpty()) return UUID.fromString(s); 
        } catch (Exception ignored) {} 
        return null; 
    } 
 
    public static class RenderSeguidorMP extends RenderSeguidor { 
        public RenderSeguidorMP(RenderManager manager) { super(manager); } 
        public ResourceLocation obtenerTexturaOriginal(EntitySeguidor entity) { return super.getEntityTexture(entity); } 
        @Override 
        protected ResourceLocation getEntityTexture(EntitySeguidor entity) { 
            if (entity != null) { 
                UUID id = entity.getUniqueID(); 
                ResourceLocation rl = SKINS_POR_SEGUIDOR.get(id); 
                if (rl != null) return rl; 
                if (!PETICIONES_ENVIADAS.contains(id)) { 
                    PETICIONES_ENVIADAS.add(id); 
                    MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(obtenerDuenoUUID(entity), id)); 
                } 
            } 
            return super.getEntityTexture(entity); 
        } 
    } 
} 
