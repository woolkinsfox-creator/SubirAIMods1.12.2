package com.baculopets.mod.item;

import com.baculopets.mod.logic.GestorSeguidores;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber
public class ItemBaculoOrdenes extends Item {
    public enum Orden {
        QUIETO("1. Quieto / Sentado", TextFormatting.YELLOW),
        SIGUEME("2. Sigueme", TextFormatting.GREEN),
        PATRULLA("3. Patrullen ^(Spawn^)", TextFormatting.AQUA),
        ATACA("4. Ataca ^(Toca objetivo^)", TextFormatting.RED),
        DEFENSIVO("5. Defensivos ^(Esquivar^)", TextFormatting.BLUE),
        LIBRE("6. Sean Libres", TextFormatting.GRAY);

        public final String titulo;
        public final TextFormatting color;
        Orden(String t, TextFormatting c) { titulo = t; color = c; }
    }

    public ItemBaculoOrdenes() {
        setUnlocalizedName("baculo_ordenes");
        setRegistryName("baculo_ordenes");
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.TOOLS);
    }

    public static Orden getOrden(ItemStack s) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        return Orden.values()[Math.abs(s.getTagCompound().getInteger("Orden")) % 6];
    }

    public static void cambiarOrden(ItemStack s, int dir, EntityPlayer p) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        int sig = (s.getTagCompound().getInteger("Orden") + (dir > 0 ? -1 : 1) + 6) % 6;
        s.getTagCompound().setInteger("Orden", sig);
        Orden o = Orden.values()[sig];
        p.sendStatusMessage(new TextComponentString(o.color + "Baculo: " + o.titulo), true);
    }

    @SubscribeEvent
    public static void onInteractEntity(PlayerInteractEvent.EntityInteract event) {
        EntityPlayer pl = event.getEntityPlayer();
        ItemStack s = event.getItemStack();
        if (!(s.getItem() instanceof ItemBaculoOrdenes)) return;
        event.setCanceled(true);
        if (event.getHand() != EnumHand.MAIN_HAND || pl.world.isRemote) return;
        if (!(event.getTarget() instanceof EntityLivingBase)) return;

        EntityLivingBase target = (EntityLivingBase) event.getTarget();
        Orden orden = getOrden(s);

        if (orden == Orden.ATACA) {
            if (GestorSeguidores.esSeguidorDe(target, pl)) {
                pl.sendMessage(new TextComponentString(TextFormatting.RED + "No puedes ordenar atacar a tu propio seguidor!"));
                return;
            }
            int n = GestorSeguidores.ordenarAtacar(pl, target);
            pl.sendMessage(new TextComponentString(TextFormatting.RED + "Orden ATACA enviada a " + n + " seguidores hacia " + target.getName() + "!"));
        } else if (orden == Orden.LIBRE && target instanceof EntityLiving && GestorSeguidores.esSeguidorDe(target, pl)) {
            GestorSeguidores.liberarMob((EntityLiving) target);
            pl.sendMessage(new TextComponentString(TextFormatting.GRAY + target.getName() + " ahora es libre!"));
        } else {
            aplicarOrdenMasiva(pl, orden);
        }
    }

    @SubscribeEvent
    public static void onInteractAir(PlayerInteractEvent.RightClickItem event) {
        EntityPlayer pl = event.getEntityPlayer();
        ItemStack s = event.getItemStack();
        if (!(s.getItem() instanceof ItemBaculoOrdenes) || event.getHand() != EnumHand.MAIN_HAND || pl.world.isRemote) return;
        aplicarOrdenMasiva(pl, getOrden(s));
    }

    @SubscribeEvent
    public static void onInteractBlock(PlayerInteractEvent.RightClickBlock event) {
        EntityPlayer pl = event.getEntityPlayer();
        ItemStack s = event.getItemStack();
        if (!(s.getItem() instanceof ItemBaculoOrdenes) || event.getHand() != EnumHand.MAIN_HAND || pl.world.isRemote) return;
        event.setCanceled(true);
        aplicarOrdenMasiva(pl, getOrden(s));
    }

    private static void aplicarOrdenMasiva(EntityPlayer pl, Orden orden) {
        int count = GestorSeguidores.aplicarOrdenATodos(pl, orden);
        pl.sendMessage(new TextComponentString(orden.color + "Orden [" + orden.titulo + "] aplicada a " + count + " mascotas/seguidores."));
    }

    @Override
    public void addInformation(ItemStack s, @Nullable World w, List<String> t, ITooltipFlag f) {
        Orden o = getOrden(s);
        t.add("Orden actual: " + o.color + o.titulo);
        t.add(TextFormatting.GRAY + "Agachate + Rueda del raton para cambiar");
    }
}
