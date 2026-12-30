package com.seguidorpro.mod.client;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.network.PacketSkinSync;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Mouse;

import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@SideOnly(Side.CLIENT)
public class SkinManagerSeguidor {

    private static final Map SKINS_ENT = new HashMap();
    private static boolean abrirAlInvocarPendiente = false;

    public static void marcarAbrirAlInvocar() {
        abrirAlInvocarPendiente = true;
    }

    public static boolean consumirProximoInvocado() {
        if (abrirAlInvocarPendiente) {
            abrirAlInvocarPendiente = false;
            return true;
        }
        return false;
    }

    public static boolean consumirProximaInvocacion() {
        return consumirProximoInvocado();
    }

    public static ResourceLocation obtenerSkinEntidad(EntitySeguidor seg) {
        if (seg == null) return null;
        ResourceLocation rl = (ResourceLocation) SKINS_ENT.get(seg.getUniqueID());
        if (rl == null && seg.getSkinBytes() != null && seg.getSkinBytes().length != 0) {
            registrarSkinDesdeBytes(seg, seg.getSkinBytes());
            rl = (ResourceLocation) SKINS_ENT.get(seg.getUniqueID());
        }
        return rl;
    }

    public static void registrarSkinDesdeBytes(EntitySeguidor seg, byte[] bytes) {
        if (seg == null || bytes == null || bytes.length == 0) return;
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img != null) {
                DynamicTexture tex = new DynamicTexture(img);
                ResourceLocation rl = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("seg_skin_" + seg.getUniqueID().toString(), tex);
                SKINS_ENT.put(seg.getUniqueID(), rl);
            }
        } catch (Exception ignored) {}
    }

    public static void enviarSkinAlServidor(EntitySeguidor seg, File file) {
        if (seg == null || file == null || !file.exists()) return;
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
            seg.setSkinBytes(data);
            registrarSkinDesdeBytes(seg, data);
            SeguidorMod.network.sendToServer(new PacketSkinSync(seg.getEntityId(), data));
        } catch (Exception ignored) {}
    }

    public static void abrirBuscadorDeSkin(final EntitySeguidor seguidor) {
        final Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null) {
            mc.player.sendMessage(new TextComponentString("\u00a7e[Seguidor] Abriendo buscador de skins (.png)..."));
        }
        Mouse.setGrabbed(false);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    File carpetaSkins = new File(mc.mcDataDir, "skins_seguidor");
                    if (!carpetaSkins.exists()) carpetaSkins.mkdirs();

                    JDialog dialog = new JDialog();
                    dialog.setAlwaysOnTop(true);
                    dialog.setModal(true);

                    JFileChooser chooser = new JFileChooser(carpetaSkins);
                    chooser.setDialogTitle("Seleccionar Skin (.png)");
                    chooser.setFileFilter(new FileNameExtensionFilter("Imagenes PNG (*.png)", "png"));

                    int res = chooser.showOpenDialog(dialog);
                    dialog.dispose();

                    if (res == JFileChooser.APPROVE_OPTION) {
                        final File seleccionado = chooser.getSelectedFile();
                        if (seleccionado != null && seleccionado.exists()) {
                            final Path destino = new File(carpetaSkins, "skin_" + System.currentTimeMillis() + ".png").toPath();
                            Files.copy(seleccionado.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
                            mc.addScheduledTask(new Runnable() {
                                @Override
                                public void run() {
                                    if (seguidor != null) {
                                        enviarSkinAlServidor(seguidor, destino.toFile());
                                    }
                                    if (mc.player != null) {
                                        mc.player.sendMessage(new TextComponentString("\u00a7a[Seguidor] Skin aplicada y guardada en el mundo."));
                                    }
                                }
                            });
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, "Selector-Skin-Seguidor").start();
    }
}