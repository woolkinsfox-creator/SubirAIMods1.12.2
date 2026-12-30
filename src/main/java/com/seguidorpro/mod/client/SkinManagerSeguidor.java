package com.seguidorpro.mod.client;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import javax.imageio.ImageIO;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FilenameFilter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@SideOnly(Side.CLIENT)
public class SkinManagerSeguidor {
    private static final Map<UUID, ResourceLocation> SKINS = new HashMap<UUID, ResourceLocation>();
    private static final ResourceLocation DEFAULT_SKIN = new ResourceLocation("textures/entity/steve.png");
    private static final Set<UUID> YA_PREGUNTADOS = new HashSet<UUID>();
    private static volatile boolean invocandoReciente = false;
    private static volatile long tiempoInvocacion = 0L;
    private static volatile boolean buscadorAbierto = false;

    static {
        MinecraftForge.EVENT_BUS.register(new SkinManagerSeguidor());
    }

    public static void marcarInvocacionLocal() {
        invocandoReciente = true;
        tiempoInvocacion = System.currentTimeMillis();
    }

    public static boolean consumirProximaInvocacion() {
        if (invocandoReciente && (System.currentTimeMillis() - tiempoInvocacion) < 5000L) {
            invocandoReciente = false;
            return true;
        }
        return false;
    }

    public static boolean consumirProximoInvocado() {
        return consumirProximaInvocacion();
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (!event.getWorld().isRemote) return;
        if (!(event.getEntity() instanceof EntitySeguidor)) return;
        final EntitySeguidor seg = (EntitySeguidor) event.getEntity();
        UUID id = seg.getUniqueID();

        if (consumirProximaInvocacion() && !YA_PREGUNTADOS.contains(id)) {
            YA_PREGUNTADOS.add(id);
            abrirBuscadorSkin(id);
        }
    }

    public static ResourceLocation getSkin(UUID entityUUID) {
        return SKINS.getOrDefault(entityUUID, DEFAULT_SKIN);
    }

    private static BufferedImage prepararSkin64x64(BufferedImage raw) {
        if (raw == null) return null;
        if (raw.getWidth() == 64 && raw.getHeight() == 32) {
            ImageBufferDownload converter = new ImageBufferDownload();
            BufferedImage conv = converter.parseUserSkin(raw);
            if (conv != null) return conv;
        }
        if (raw.getWidth() == raw.getHeight() && raw.getWidth() >= 64) {
            BufferedImage copy = new BufferedImage(raw.getWidth(), raw.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = copy.createGraphics();
            g.drawImage(raw, 0, 0, null);
            g.dispose();
            return copy;
        }
        BufferedImage fixed = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = fixed.createGraphics();
        g.drawImage(raw, 0, 0, 64, 64, null);
        g.dispose();
        return fixed;
    }

    public static void abrirBuscadorSkin(final UUID entityUUID) {
        if (buscadorAbierto) return;
        buscadorAbierto = true;

        new Thread(new Runnable() {
            @Override
            public void run() {
                Frame frame = null;
                try {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc != null && mc.isFullScreen()) {
                        mc.addScheduledTask(new Runnable() {
                            @Override
                            public void run() {
                                if (Minecraft.getMinecraft().isFullScreen()) {
                                    Minecraft.getMinecraft().toggleFullscreen();
                                }
                            }
                        });
                        Thread.sleep(250);
                    }

                    frame = new Frame();
                    frame.setUndecorated(true);
                    frame.setAlwaysOnTop(true);
                    frame.setLocationRelativeTo(null);

                    FileDialog dialog = new FileDialog(frame, "Selecciona una Skin (.png)", FileDialog.LOAD);
                    dialog.setFilenameFilter(new FilenameFilter() {
                        @Override
                        public boolean accept(File dir, String name) {
                            return name != null && name.toLowerCase().endsWith(".png");
                        }
                    });
                    dialog.setVisible(true);

                    String dir = dialog.getDirectory();
                    String file = dialog.getFile();
                    if (dir != null && file != null) {
                        File archivo = new File(dir, file);
                        BufferedImage raw = ImageIO.read(archivo);
                        final BufferedImage lista = prepararSkin64x64(raw);
                        if (lista != null) {
                            Minecraft.getMinecraft().addScheduledTask(new Runnable() {
                                @Override
                                public void run() {
                                    DynamicTexture dynTex = new DynamicTexture(lista);
                                    ResourceLocation loc = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation(
                                        "skin_seg_" + entityUUID.toString() + "_" + System.currentTimeMillis(), dynTex
                                    );
                                    SKINS.put(entityUUID, loc);
                                }
                            });
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (frame != null) frame.dispose();
                    buscadorAbierto = false;
                }
            }
        }, "Selector-Skin-Seguidor").start();
    }
}
