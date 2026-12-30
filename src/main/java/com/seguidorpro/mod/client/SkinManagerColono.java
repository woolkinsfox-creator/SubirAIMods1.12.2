package com.seguidorpro.mod.client;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class SkinManagerColono {
    private static final Map<UUID, ResourceLocation> CACHE_SKINS = new HashMap<>();
    private static final ResourceLocation DEFAULT_SKIN = new ResourceLocation("seguidorpro", "textures/entity/colono.png");

    public static File getCarpetaSkins() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "colonos_skins");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static void guardarYCargarSkin(UUID colonoId, File archivoOrigen) {
        try {
            File destino = new File(getCarpetaSkins(), colonoId.toString() + ".png");
            Files.copy(archivoOrigen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
            cargarDesdeArchivo(colonoId, destino);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static void cargarDesdeArchivo(UUID colonoId, File archivo) {
        try (InputStream in = new FileInputStream(archivo)) {
            BufferedImage img = ImageIO.read(in);
            if (img != null) {
                DynamicTexture dynTex = new DynamicTexture(img);
                ResourceLocation loc = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("colono_" + colonoId.toString(), dynTex);
                CACHE_SKINS.put(colonoId, loc);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static ResourceLocation getSkin(UUID colonoId) {
        if (CACHE_SKINS.containsKey(colonoId)) return CACHE_SKINS.get(colonoId);
        File guardado = new File(getCarpetaSkins(), colonoId.toString() + ".png");
        if (guardado.exists()) {
            cargarDesdeArchivo(colonoId, guardado);
            if (CACHE_SKINS.containsKey(colonoId)) return CACHE_SKINS.get(colonoId);
        }
        return DEFAULT_SKIN;
    }
}
