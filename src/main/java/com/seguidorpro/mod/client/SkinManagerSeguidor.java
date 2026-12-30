package com.seguidorpro.mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SkinManagerSeguidor {
    private static final Map<UUID, ResourceLocation> SKINS = new HashMap<UUID, ResourceLocation>();
    private static final ResourceLocation DEFAULT_SKIN = new ResourceLocation("textures/entity/steve.png");
    private static long tiempoInvocacion = 0L;

    public static void marcarProximoInvocado() {
        tiempoInvocacion = System.currentTimeMillis();
    }

    public static boolean consumirProximoInvocado() {
        if (System.currentTimeMillis() - tiempoInvocacion < 3000L) {
            tiempoInvocacion = 0L;
            return true;
        }
        return false;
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

    public static void abrirBuscadorSkin(UUID entityUUID) {
        new Thread(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Selecciona una Skin (.png)");
            chooser.setFileFilter(new FileNameExtensionFilter("Imagenes PNG (*.png)", "png"));
            int res = chooser.showOpenDialog(null);
            if (res == JFileChooser.APPROVE_OPTION) {
                File archivo = chooser.getSelectedFile();
                try {
                    BufferedImage raw = ImageIO.read(archivo);
                    BufferedImage lista = prepararSkin64x64(raw);
                    if (lista != null) {
                        Minecraft.getMinecraft().addScheduledTask(() -> {
                            DynamicTexture dynTex = new DynamicTexture(lista);
                            ResourceLocation loc = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("skin_seg_" + entityUUID.toString() + "_" + System.currentTimeMillis(), dynTex);
                            SKINS.put(entityUUID, loc);
                        });
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }, "Selector-Skin-Seguidor").start();
    }
}
