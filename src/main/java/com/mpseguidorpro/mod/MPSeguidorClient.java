package com.mpseguidorpro.mod;

import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.entity.RenderSeguidor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@SideOnly(Side.CLIENT)
public class MPSeguidorClient extends MPSeguidorMod.ServerProxy {

    private static final Map<UUID, ResourceLocation> SKINS_POR_SEGUIDOR = new HashMap<UUID, ResourceLocation>();
    private static final Set<UUID> PETICIONES_ENVIADAS = new HashSet<UUID>();
    private static KeyBinding keyCambiarSkin;
    private static UUID ultimoSeguidorActivo = null;

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);
        keyCambiarSkin = new KeyBinding("Cambiar Skin Seguidor", Keyboard.KEY_K, "MP Seguidor Pro");
        ClientRegistry.registerKeyBinding(keyCambiarSkin);
        RenderingRegistry.registerEntityRenderingHandler(EntitySeguidor.class, manager -> new RenderSeguidorMP(manager));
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
        PETICIONES_ENVIADAS.clear();
        ultimoSeguidorActivo = null;
    }

    @SubscribeEvent
    public void alAparecerSeguidor(EntityJoinWorldEvent event) {
        if (!event.getWorld().isRemote) return;
        if (!(event.getEntity() instanceof EntitySeguidor)) return;

        EntitySeguidor seg = (EntitySeguidor) event.getEntity();
        UUID id = seg.getUniqueID();

        if (!SKINS_POR_SEGUIDOR.containsKey(id) && !PETICIONES_ENVIADAS.contains(id)) {
            PETICIONES_ENVIADAS.add(id);
            MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(id));
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        if (mc.pointedEntity instanceof EntitySeguidor) {
            EntitySeguidor apuntado = (EntitySeguidor) mc.pointedEntity;
            ultimoSeguidorActivo = apuntado.getUniqueID();
            if (!SKINS_POR_SEGUIDOR.containsKey(ultimoSeguidorActivo) && !PETICIONES_ENVIADAS.contains(ultimoSeguidorActivo)) {
                PETICIONES_ENVIADAS.add(ultimoSeguidorActivo);
                MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(ultimoSeguidorActivo));
            }
        }
    }

    @SubscribeEvent
    public void alPulsarTecla(InputEvent.KeyInputEvent event) {
        if (keyCambiarSkin != null && keyCambiarSkin.isPressed()) {
            Minecraft mc = Minecraft.getMinecraft();
            UUID objetivo = (mc.pointedEntity instanceof EntitySeguidor) ? mc.pointedEntity.getUniqueID() : ultimoSeguidorActivo;
            if (objetivo == null) {
                if (mc.player != null) {
                    mc.player.sendMessage(new TextComponentString("\u00a7c[Seguidor] Mira primero a tu seguidor y pulsa K para cambiarle la skin."));
                }
                return;
            }
            abrirSelectorSkinAsincrono(objetivo);
        }
    }

    private void abrirSelectorSkinAsincrono(final UUID uuid) {
        final Minecraft mc = Minecraft.getMinecraft();
        Mouse.setGrabbed(false);
        Thread hilo = new Thread(() -> {
            try {
                File carpeta = new File(mc.mcDataDir, "skins_seguidor");
                if (!carpeta.exists()) carpeta.mkdirs();

                JFileChooser chooser = new JFileChooser(carpeta);
                chooser.setDialogTitle("Seleccionar Skin PNG para el Seguidor");
                chooser.setFileFilter(new FileNameExtensionFilter("Imagenes PNG (*.png)", "png"));

                int res = chooser.showOpenDialog(null);
                if (res == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
                    enviarSkinArchivo(uuid, chooser.getSelectedFile());
                    mc.addScheduledTask(() -> {
                        if (mc.player != null) {
                            mc.player.sendMessage(new TextComponentString("\u00a7a[Seguidor] \u00a7fSkin guardada en el mundo y sincronizada."));
                        }
                    });
                }
            } catch (Exception ignored) {}
        }, "MP-Skin-Chooser");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void enviarSkinArchivo(UUID uuid, File file) {
        try {
            BufferedImage orig = ImageIO.read(file);
            if (orig == null) return;
            BufferedImage esc = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = esc.createGraphics();
            g.drawImage(orig, 0, 0, 64, 64, null);
            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(esc, "PNG", baos);
            byte[] data = baos.toByteArray();

            aplicarSkinRemota(uuid, data);
            MPSeguidorMod.network.sendToServer(new PacketMPSkinSync(uuid, data));
        } catch (Exception ignored) {}
    }

    public static class RenderSeguidorMP extends RenderSeguidor {
        public RenderSeguidorMP(RenderManager manager) {
            super(manager);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntitySeguidor entity) {
            if (entity != null) {
                UUID id = entity.getUniqueID();
                ResourceLocation rl = SKINS_POR_SEGUIDOR.get(id);
                if (rl != null) return rl;
                if (!PETICIONES_ENVIADAS.contains(id)) {
                    PETICIONES_ENVIADAS.add(id);
                    MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(id));
                }
            }
            return super.getEntityTexture(entity);
        }
    }
}
