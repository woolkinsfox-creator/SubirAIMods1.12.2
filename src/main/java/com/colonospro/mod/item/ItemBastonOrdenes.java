package com.colonospro.mod.item;
import com.colonospro.mod.entity.EntityColono;
import com.colonospro.mod.world.AlmacenAldeaData;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.*;
import net.minecraft.world.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber
public class ItemBastonOrdenes extends Item {
    public enum ModoBaston {
        CASA("Modo Casa", TextFormatting.GREEN), FARMER("Modo Farmer", TextFormatting.YELLOW), TRADER("Modo Trader", TextFormatting.AQUA),
        GUARDIA("Modo Guardia", TextFormatting.RED), CRAFTEO("Modo Crafteo", TextFormatting.GOLD), MINERO("Modo Minero", TextFormatting.GRAY),
        TALAR("Modo Talar", TextFormatting.DARK_GREEN), ALMACEN("Modo Almacen", TextFormatting.LIGHT_PURPLE),
        TRABAJO("Modo Trabajo", TextFormatting.GREEN), DESCANSO("Modo Descanso", TextFormatting.BLUE);
        public final String nombre; public final TextFormatting color;
        ModoBaston(String n, TextFormatting c) { nombre = n; color = c; }
    }
    public ItemBastonOrdenes() { setUnlocalizedName("baston_ordenes"); setRegistryName("baston_ordenes"); setMaxStackSize(1); setCreativeTab(CreativeTabs.TOOLS); }
    public static ModoBaston getModo(ItemStack s) { if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound()); return ModoBaston.values()[Math.abs(s.getTagCompound().getInteger("Modo")) % 10]; }
    public static void cambiarModo(ItemStack s, int d, EntityPlayer p) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        int sig = (s.getTagCompound().getInteger("Modo") + (d > 0 ? -1 : 1) + 10) % 10;
        s.getTagCompound().setInteger("Modo", sig); ModoBaston m = ModoBaston.values()[sig];
        p.sendStatusMessage(new TextComponentString(m.color + "Baston: " + m.nombre), true);
    }
    @SubscribeEvent public static void onInteractEntity(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != EnumHand.MAIN_HAND) return;
        ItemStack s = event.getItemStack(); if (!(s.getItem() instanceof ItemBastonOrdenes)) return;
        event.setCanceled(true); if (event.getWorld().isRemote) return;
        EntityPlayer pl = event.getEntityPlayer(); ModoBaston m = getModo(s);
        if (m == ModoBaston.TRABAJO || m == ModoBaston.DESCANSO) { ordenGlobal(pl, event.getWorld(), m); return; }
        if (!(event.getTarget() instanceof EntityColono)) return;
        EntityColono c = (EntityColono) event.getTarget();
        if (m == ModoBaston.GUARDIA) { c.setProfesion(EntityColono.Profesion.GUARDIA); pl.sendMessage(new TextComponentString(m.color + "Guardia asignado!")); }
        else if (m == ModoBaston.MINERO) { c.setProfesion(EntityColono.Profesion.MINERO); pl.sendMessage(new TextComponentString(m.color + "Minero asignado!")); }
        else if (m == ModoBaston.TALAR) { c.setProfesion(EntityColono.Profesion.TALAR); pl.sendMessage(new TextComponentString(m.color + "Lenador asignado!")); }
        else if (m != ModoBaston.ALMACEN) {
            if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
            s.getTagCompound().setUniqueId("ColonoSel", c.getUniqueID()); s.getTagCompound().setInteger("ModoPend", m.ordinal()); s.getTagCompound().setLong("TickSel", event.getWorld().getTotalWorldTime());
            pl.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Colono seleccionado. Presiona INTERACTUAR dentro de la casa o sembrado."));
        }
    }
    @SubscribeEvent public static void onInteractAir(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != EnumHand.MAIN_HAND || event.getWorld().isRemote) return;
        ItemStack s = event.getItemStack(); if (!(s.getItem() instanceof ItemBastonOrdenes)) return;
        ModoBaston m = getModo(s); if (m == ModoBaston.TRABAJO || m == ModoBaston.DESCANSO) ordenGlobal(event.getEntityPlayer(), event.getWorld(), m);
    }
    private static void ordenGlobal(EntityPlayer pl, World w, ModoBaston m) {
        boolean desc = (m == ModoBaston.DESCANSO); AlmacenAldeaData.get(w).setModoDescanso(desc);
        for (EntityColono c : w.getEntitiesWithinAABB(EntityColono.class, pl.getEntityBoundingBox().grow(64.0D))) {
            if (c.getProfesion() == EntityColono.Profesion.GUARDIA) { if (desc) c.setModoPatrulla(true); } else c.setDurmiendo(false);
        }
        pl.sendMessage(new TextComponentString(desc ? TextFormatting.BLUE + "Modo Descanso: Todos a sus casas ^(Guardias patrullando^)." : TextFormatting.GREEN + "Modo Trabajo: Todos a trabajar!"));
    }
    @SubscribeEvent public static void onInteractBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != EnumHand.MAIN_HAND) return;
        ItemStack s = event.getItemStack(); if (!(s.getItem() instanceof ItemBastonOrdenes)) return;
        event.setCanceled(true); if (event.getWorld().isRemote) return;
        EntityPlayer pl = event.getEntityPlayer(); World w = event.getWorld(); ModoBaston m = getModo(s);
        if (m == ModoBaston.TRABAJO || m == ModoBaston.DESCANSO) { ordenGlobal(pl, w, m); return; }
        if (s.hasTagCompound() && s.getTagCompound().hasKey("TickSel")) { if (w.getTotalWorldTime() - s.getTagCompound().getLong("TickSel") < 4) return; }
        BlockPos posBloque = event.getPos(), interior = posBloque.offset(event.getFace());
        if (m == ModoBaston.ALMACEN) {
            boolean ok = AlmacenAldeaData.get(w).escanearYRegistrar(w, interior) || AlmacenAldeaData.get(w).escanearYRegistrar(w, posBloque);
            pl.sendMessage(new TextComponentString(ok ? TextFormatting.LIGHT_PURPLE + "Almacen registrado!" : TextFormatting.RED + "Almacen invalido.")); return;
        }
        if (s.hasTagCompound() && s.getTagCompound().hasUniqueId("ColonoSel")) {
            Entity e = ((WorldServer) w).getEntityFromUuid(s.getTagCompound().getUniqueId("ColonoSel"));
            ModoBaston mp = ModoBaston.values()[s.getTagCompound().getInteger("ModoPend")];
            if (e instanceof EntityColono) {
                EntityColono c = (EntityColono) e;
                if (mp == ModoBaston.CASA) {
                    if (!AlmacenAldeaData.get(w).dentroDeFrontera(posBloque)) { pl.sendMessage(new TextComponentString(TextFormatting.RED + "La casa debe estar cerca del Estandarte!")); return; }
                    BlockPos cama = validarCasa(w, interior); if (cama == null) cama = validarCasa(w, posBloque);
                    if (cama != null) { c.setCamaPos(cama); pl.sendMessage(new TextComponentString(TextFormatting.GREEN + "Casa y cama asignadas!")); } else pl.sendMessage(new TextComponentString(TextFormatting.RED + "Casa invalida."));
                } else if (mp == ModoBaston.FARMER) {
                    BlockPos suelo = validarSembrado(w, posBloque) ? posBloque : (validarSembrado(w, interior) ? interior : null);
                    if (suelo != null) { c.setProfesion(EntityColono.Profesion.FARMER); c.setTrabajoPos(suelo); pl.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Sembrado asignado!")); } else pl.sendMessage(new TextComponentString(TextFormatting.RED + "Sembrado invalido."));
                } else if (mp == ModoBaston.TRADER) {
                    int tt = detectarTrader(w, interior); if (tt == -1) tt = detectarTrader(w, posBloque);
                    if (tt != -1) { c.setProfesion(EntityColono.Profesion.TRADER); c.setTrabajoPos(interior); c.setTipoTrader(tt); pl.sendMessage(new TextComponentString(TextFormatting.AQUA + "Trader asignado!")); } else pl.sendMessage(new TextComponentString(TextFormatting.RED + "Sin mesa de profesion."));
                } else if (mp == ModoBaston.CRAFTEO) {
                    BlockPos mesa = buscarMesa(w, posBloque); if (mesa == null) mesa = buscarMesa(w, interior);
                    if (mesa != null) { c.setProfesion(EntityColono.Profesion.CRAFTEO); c.setTrabajoPos(mesa); pl.sendMessage(new TextComponentString(TextFormatting.GOLD + "Mesa asignada!")); } else pl.sendMessage(new TextComponentString(TextFormatting.RED + "Toca una Mesa de Crafteo."));
                }
            }
            s.getTagCompound().removeTag("ColonoSel");
        }
    }
    private static BlockPos validarCasa(World w, BlockPos ini) {
        boolean p = false; BlockPos cama = null; int par = 0; Set<BlockPos> v = new HashSet<>(); Queue<BlockPos> q = new ArrayDeque<>(); q.add(ini); v.add(ini);
        while (!q.isEmpty() && v.size() < 3000) {
            BlockPos a = q.poll();
            for (int dy = -1; dy <= 2; dy++) { Block b = w.getBlockState(a.up(dy)).getBlock(); if (b instanceof BlockDoor) p = true; if (b instanceof BlockBed) cama = a.up(dy); }
            for (EnumFacing d : EnumFacing.HORIZONTALS) {
                BlockPos s = a.offset(d); if (v.contains(s)) continue; Block b0 = w.getBlockState(s).getBlock(); boolean ep = b0 instanceof BlockDoor || w.getBlockState(s.up(1)).getBlock() instanceof BlockDoor;
                if (!w.getBlockState(s).isFullCube() || ep || b0 instanceof BlockBed) { v.add(s); if (!ep) q.add(s); } else if (w.getBlockState(s).isFullCube() && w.getBlockState(s.up(1)).isFullCube()) par++;
            }
        }
        return (p && cama != null && v.size() >= 9 && par >= 8) ? cama : null;
    }
    private static boolean validarSembrado(World w, BlockPos ini) {
        boolean ag = false, ti = false, co = false; Set<BlockPos> v = new HashSet<>(); Queue<BlockPos> q = new ArrayDeque<>(); q.add(ini); v.add(ini);
        while (!q.isEmpty() && v.size() < 4000) {
            BlockPos a = q.poll(); Block b = w.getBlockState(a).getBlock();
            if (w.getBlockState(a).getMaterial() == Material.WATER || b instanceof BlockLiquid) ag = true;
            if (b == Blocks.DIRT || b == Blocks.GRASS || b instanceof BlockFarmland) ti = true;
            if (w.getTileEntity(a) instanceof TileEntityChest || w.getTileEntity(a.up()) instanceof TileEntityChest) co = true;
            for (EnumFacing d : EnumFacing.HORIZONTALS) { BlockPos s = a.offset(d); if (v.contains(s)) continue; Block bs = w.getBlockState(s).getBlock(); if (bs == Blocks.DIRT || bs == Blocks.GRASS || bs instanceof BlockFarmland || w.getBlockState(s).getMaterial() == Material.WATER || w.getTileEntity(s) instanceof TileEntityChest) { v.add(s); q.add(s); } }
        }
        return ag && ti && co && v.size() >= 9;
    }
    private static int detectarTrader(World w, BlockPos ini) {
        for (int x = -6; x <= 6; x++) for (int y = -1; y <= 2; y++) for (int z = -6; z <= 6; z++) { Block b = w.getBlockState(ini.add(x,y,z)).getBlock(); if (b == Blocks.BREWING_STAND) return 3; if (b == Blocks.ANVIL || b == Blocks.FURNACE) return 1; if (b == Blocks.BOOKSHELF || b == Blocks.ENCHANTING_TABLE) return 2; if (b == Blocks.CRAFTING_TABLE) return 0; }
        return -1;
    }
    private static BlockPos buscarMesa(World w, BlockPos ini) {
        for (int x = -8; x <= 8; x++) for (int y = -2; y <= 3; y++) for (int z = -8; z <= 8; z++) { BlockPos p = ini.add(x,y,z); if (w.getBlockState(p).getBlock() instanceof BlockWorkbench) return p; }
        return null;
    }
    @Override public void addInformation(ItemStack s, @Nullable World w, List<String> t, ITooltipFlag f) { t.add("Modo: " + getModo(s).color + getModo(s).nombre); t.add(TextFormatting.GRAY + "Shift + Rueda para cambiar"); }
}
