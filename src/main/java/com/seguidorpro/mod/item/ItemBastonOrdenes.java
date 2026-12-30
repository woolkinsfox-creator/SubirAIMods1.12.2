package com.seguidorpro.mod.item;

import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.world.AlmacenAldeaData;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class ItemBastonOrdenes extends Item {
    public enum ModoBaston {
        CASA("Modo Casa", TextFormatting.GREEN),
        FARMER("Modo Farmer", TextFormatting.YELLOW),
        TRADER("Modo Trader", TextFormatting.AQUA),
        GUARDIA("Modo Guardia", TextFormatting.RED),
        CRAFTEO("Modo Crafteo", TextFormatting.GOLD),
        MINERO("Modo Minero", TextFormatting.GRAY),
        TALAR("Modo Talar", TextFormatting.DARK_GREEN),
        ALMACEN("Modo Almacen", TextFormatting.LIGHT_PURPLE);
        public final String nombre;
        public final TextFormatting color;
        ModoBaston(String n, TextFormatting c) { nombre = n; color = c; }
    }

    public ItemBastonOrdenes() {
        setUnlocalizedName("baston_ordenes");
        setRegistryName("baston_ordenes");
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.TOOLS);
    }

    public static ModoBaston getModo(ItemStack s) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        return ModoBaston.values()[Math.abs(s.getTagCompound().getInteger("Modo")) % 8];
    }

    public static void cambiarModo(ItemStack s, int d, EntityPlayer p) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        int sig = (s.getTagCompound().getInteger("Modo") + (d > 0 ? -1 : 1) + 8) % 8;
        s.getTagCompound().setInteger("Modo", sig);
        ModoBaston m = ModoBaston.values()[sig];
        p.sendStatusMessage(new TextComponentString(m.color + "Baston: " + m.nombre), true);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack s, EntityPlayer pl, EntityLivingBase t, EnumHand h) {
        if (pl.world.isRemote || !(t instanceof EntityColono)) return true;
        EntityColono c = (EntityColono) t;
        ModoBaston m = getModo(s);
        if (m == ModoBaston.GUARDIA) { c.setProfesion(EntityColono.Profesion.GUARDIA); pl.sendMessage(new TextComponentString(m.color + "Guardia asignado!")); }
        else if (m == ModoBaston.MINERO) { c.setProfesion(EntityColono.Profesion.MINERO); pl.sendMessage(new TextComponentString(m.color + "Minero asignado!")); }
        else if (m == ModoBaston.TALAR) { c.setProfesion(EntityColono.Profesion.TALAR); pl.sendMessage(new TextComponentString(m.color + "Lenador asignado!")); }
        else if (m != ModoBaston.ALMACEN) {
            if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
            s.getTagCompound().setUniqueId("ColonoSel", c.getUniqueID());
            s.getTagCompound().setInteger("ModoPend", m.ordinal());
            pl.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Colono seleccionado. Toca dentro del cuadrilatero/casa."));
        }
        return true;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer pl, World w, BlockPos pos, EnumHand h, EnumFacing f, float hx, float hy, float hz) {
        if (w.isRemote) return EnumActionResult.SUCCESS;
        ItemStack s = pl.getHeldItem(h);
        ModoBaston m = getModo(s);
        if (m == ModoBaston.ALMACEN) {
            pl.sendMessage(new TextComponentString(AlmacenAldeaData.get(w).escanearYRegistrar(w, pos) ? TextFormatting.LIGHT_PURPLE + "Almacen registrado!" : TextFormatting.RED + "Almacen invalido: requiere puerta, cofres y 2 de alto."));
            return EnumActionResult.SUCCESS;
        }
        if (s.hasTagCompound() && s.getTagCompound().hasUniqueId("ColonoSel")) {
            Entity e = ((WorldServer) w).getEntityFromUuid(s.getTagCompound().getUniqueId("ColonoSel"));
            ModoBaston mp = ModoBaston.values()[s.getTagCompound().getInteger("ModoPend")];
            if (e instanceof EntityColono) {
                EntityColono c = (EntityColono) e;
                if (mp == ModoBaston.CASA) {
                    BlockPos cama = buscarCama(w, pos);
                    if (cama != null) { c.setCamaPos(cama); pl.sendMessage(new TextComponentString(TextFormatting.GREEN + "Casa y cama asignadas!")); }
                    else pl.sendMessage(new TextComponentString(TextFormatting.RED + "No hay cama y puerta en este cuadrilatero."));
                } else if (mp == ModoBaston.FARMER) {
                    if (hayTierra(w, pos)) { c.setProfesion(EntityColono.Profesion.FARMER); c.setTrabajoPos(pos); pl.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Sembradio asignado!")); }
                    else pl.sendMessage(new TextComponentString(TextFormatting.RED + "Toca dentro del cercado con tierra arada."));
                } else if (mp == ModoBaston.TRADER) {
                    int tt = detectarTrader(w, pos);
                    if (tt != -1) { c.setProfesion(EntityColono.Profesion.TRADER); c.setTrabajoPos(pos); c.setTipoTrader(tt); pl.sendMessage(new TextComponentString(TextFormatting.AQUA + "Trader asignado!")); }
                    else pl.sendMessage(new TextComponentString(TextFormatting.RED + "No hay mesa de profesion dentro de la casa."));
                } else if (mp == ModoBaston.CRAFTEO) {
                    BlockPos mesa = buscarMesa(w, pos);
                    if (mesa != null) { c.setProfesion(EntityColono.Profesion.CRAFTEO); c.setTrabajoPos(mesa); pl.sendMessage(new TextComponentString(TextFormatting.GOLD + "Mesa de crafteo asignada!")); }
                    else pl.sendMessage(new TextComponentString(TextFormatting.RED + "No hay mesa de crafteo cerca."));
                }
            }
            s.getTagCompound().removeTag("ColonoSel");
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.PASS;
    }

    private BlockPos buscarCama(World w, BlockPos c) { boolean p = false; BlockPos b = null; for (int x = -5; x <= 5; x++) for (int y = -1; y <= 3; y++) for (int z = -5; z <= 5; z++) { Block bl = w.getBlockState(c.add(x, y, z)).getBlock(); if (bl instanceof BlockDoor) p = true; if (bl instanceof BlockBed) b = c.add(x, y, z); } return (p && b != null) ? b : null; }
    private boolean hayTierra(World w, BlockPos c) { for (int x = -6; x <= 6; x++) for (int y = -1; y <= 1; y++) for (int z = -6; z <= 6; z++) if (w.getBlockState(c.add(x, y, z)).getBlock() instanceof BlockFarmland) return true; return false; }
    private int detectarTrader(World w, BlockPos c) { for (int x = -4; x <= 4; x++) for (int y = -1; y <= 2; y++) for (int z = -4; z <= 4; z++) { Block b = w.getBlockState(c.add(x, y, z)).getBlock(); if (b == Blocks.BREWING_STAND) return 3; if (b == Blocks.ANVIL || b == Blocks.FURNACE) return 1; if (b == Blocks.BOOKSHELF || b == Blocks.ENCHANTING_TABLE) return 2; if (b == Blocks.CRAFTING_TABLE) return 0; } return -1; }
    private BlockPos buscarMesa(World w, BlockPos c) { for (int x = -4; x <= 4; x++) for (int y = -1; y <= 2; y++) for (int z = -4; z <= 4; z++) if (w.getBlockState(c.add(x, y, z)).getBlock() instanceof BlockWorkbench) return c.add(x, y, z); return null; }
    @Override public void addInformation(ItemStack s, @Nullable World w, List<String> t, ITooltipFlag f) { t.add("Modo: " + getModo(s).color + getModo(s).nombre); t.add(TextFormatting.GRAY + "Shift + Rueda para cambiar"); }
}
