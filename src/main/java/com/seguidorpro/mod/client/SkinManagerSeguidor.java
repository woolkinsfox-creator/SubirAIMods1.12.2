/*    */ package com.seguidorpro.mod.client;
/*    */ import java.awt.Graphics2D;
/*    */ import java.awt.image.BufferedImage;
/*    */ import java.io.File;
/*    */ import java.util.HashMap;
/*    */ import java.util.Map;
/*    */ import java.util.UUID;
/*    */ import javax.imageio.ImageIO;
/*    */ import javax.swing.JFileChooser;
/*    */ import javax.swing.UIManager;
/*    */ import javax.swing.filechooser.FileNameExtensionFilter;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraft.client.renderer.ImageBufferDownload;
/*    */ import net.minecraft.client.renderer.texture.DynamicTexture;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ 
/*    */ public class SkinManagerSeguidor {
/* 18 */   private static final Map<UUID, ResourceLocation> SKINS = new HashMap<>();
/* 19 */   private static final ResourceLocation DEFAULT_SKIN = new ResourceLocation("textures/entity/steve.png");
/* 20 */   private static long tiempoInvocacion = 0L;
/*    */   
/*    */   public static void marcarProximoInvocado() {
/* 23 */     tiempoInvocacion = System.currentTimeMillis();
/*    */   }
/*    */   
/*    */   public static boolean consumirProximoInvocado() {
/* 27 */     if (System.currentTimeMillis() - tiempoInvocacion < 3000L) {
/* 28 */       tiempoInvocacion = 0L;
/* 29 */       return true;
/*    */     } 
/* 31 */     return false;
/*    */   }
/*    */   
/*    */   public static ResourceLocation getSkin(UUID entityUUID) {
/* 35 */     return SKINS.getOrDefault(entityUUID, DEFAULT_SKIN);
/*    */   }
/*    */   
/*    */   private static BufferedImage prepararSkin64x64(BufferedImage raw) {
/* 39 */     if (raw == null) return null; 
/* 40 */     if (raw.getWidth() == 64 && raw.getHeight() == 32) {
/* 41 */       ImageBufferDownload converter = new ImageBufferDownload();
/* 42 */       BufferedImage conv = converter.func_78432_a(raw);
/* 43 */       if (conv != null) return conv; 
/*    */     } 
/* 45 */     if (raw.getWidth() == raw.getHeight() && raw.getWidth() >= 64) {
/* 46 */       BufferedImage copy = new BufferedImage(raw.getWidth(), raw.getHeight(), 2);
/* 47 */       Graphics2D graphics2D = copy.createGraphics();
/* 48 */       graphics2D.drawImage(raw, 0, 0, (ImageObserver)null);
/* 49 */       graphics2D.dispose();
/* 50 */       return copy;
/*    */     } 
/* 52 */     BufferedImage fixed = new BufferedImage(64, 64, 2);
/* 53 */     Graphics2D g = fixed.createGraphics();
/* 54 */     g.drawImage(raw, 0, 0, 64, 64, null);
/* 55 */     g.dispose();
/* 56 */     return fixed;
/*    */   }
/*    */   
/*    */   public static void abrirBuscadorSkin(UUID entityUUID) {
/* 60 */     (new Thread(() -> {
/*    */           try {
/*    */             UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
/* 63 */           } catch (Exception exception) {}
/*    */           
/*    */           JFileChooser chooser = new JFileChooser();
/*    */           
/*    */           chooser.setDialogTitle("Selecciona una Skin (.png)");
/*    */           
/*    */           chooser.setFileFilter(new FileNameExtensionFilter("Imagenes PNG (*.png)", new String[] { "png" }));
/*    */           
/*    */           int res = chooser.showOpenDialog(null);
/*    */           if (res == 0) {
/*    */             File archivo = chooser.getSelectedFile();
/*    */             
/*    */             try { BufferedImage raw = ImageIO.read(archivo);
/*    */               BufferedImage lista = prepararSkin64x64(raw);
/*    */               if (lista != null) {
/*    */                 Minecraft.func_71410_x().func_152344_a(());
/*    */               } }
/* 80 */             catch (Exception e) { e.printStackTrace(); } 
/*    */           } 
/* 82 */         }"Selector-Skin-Seguidor")).start();
/*    */   }
/*    */ 
    private static final java.util.Map<java.util.UUID, net.minecraft.util.ResourceLocation> SKINS_POR_ENTIDAD = new java.util.HashMap<java.util.UUID, net.minecraft.util.ResourceLocation>();
    public static net.minecraft.util.ResourceLocation obtenerSkinEntidad(com.seguidorpro.mod.entity.EntitySeguidor seg) {
        if (seg == null) return null;
        net.minecraft.util.ResourceLocation rl = SKINS_POR_ENTIDAD.get(seg.getUniqueID());
        if (rl == null && seg.getSkinBytes() != null && seg.getSkinBytes().length > 0) { registrarSkinDesdeBytes(seg, seg.getSkinBytes()); rl = SKINS_POR_ENTIDAD.get(seg.getUniqueID()); }
        return rl;
    }
    public static void registrarSkinDesdeBytes(com.seguidorpro.mod.entity.EntitySeguidor seg, byte[] bytes) {
        if (seg == null || bytes == null || bytes.length == 0) return;
        try {
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(bytes));
            if (img != null) {
                net.minecraft.client.renderer.texture.DynamicTexture tex = new net.minecraft.client.renderer.texture.DynamicTexture(img);
                SKINS_POR_ENTIDAD.put(seg.getUniqueID(), net.minecraft.client.Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("seguidor_skin_" + seg.getUniqueID().toString(), tex));
            }
        } catch (Exception ignored) {}
    }
    public static void enviarSkinAlServidor(com.seguidorpro.mod.entity.EntitySeguidor seg, java.io.File file) {
        if (seg == null || file == null || !file.exists()) return;
        try {
            java.awt.image.BufferedImage orig = javax.imageio.ImageIO.read(file);
            if (orig == null) return;
            java.awt.image.BufferedImage esc = new java.awt.image.BufferedImage(64, 64, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = esc.createGraphics(); g.drawImage(orig, 0, 0, 64, 64, null); g.dispose();
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(esc, "PNG", baos);
            byte[] data = baos.toByteArray();
            seg.setSkinBytes(data); registrarSkinDesdeBytes(seg, data);
            com.seguidorpro.mod.SeguidorMod.network.sendToServer(new com.seguidorpro.mod.network.PacketSkinSync(seg.getEntityId(), data));
        } catch (Exception ignored) {}
    }
}


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\client\SkinManagerSeguidor.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */