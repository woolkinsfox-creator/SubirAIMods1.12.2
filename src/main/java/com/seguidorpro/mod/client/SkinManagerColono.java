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
    private static final Map<UUID, ResourceLocation> C = new HashMap<>();
    private static final ResourceLocation DEF = new ResourceLocation("seguidorpro", "textures/entity/colono.png");
    public static void guardarYCargarSkin(UUID id, File f) { try { File d = new File(Minecraft.getMinecraft().mcDataDir, "colonos_skins"); d.mkdirs(); File dst = new File(d, id + ".png"); Files.copy(f.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING); load(id, dst); } catch (Exception e) {} }
    private static void load(UUID id, File f) { try (InputStream i = new FileInputStream(f)) { BufferedImage b = ImageIO.read(i); if (b != null) C.put(id, Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("col_" + id, new DynamicTexture(b))); } catch (Exception e) {} }
    public static ResourceLocation getSkin(UUID id) { if (C.containsKey(id)) return C.get(id); File f = new File(new File(Minecraft.getMinecraft().mcDataDir, "colonos_skins"), id + ".png"); if (f.exists()) { load(id, f); if (C.containsKey(id)) return C.get(id); } return DEF; }
}
