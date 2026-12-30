package com.seguidorpro.mod.item;

import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.world.AlmacenAldeaData;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.material.Material;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber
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

    @SubscribeEvent
    public static void onInteractEntity(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != EnumHand.MAIN_HAND) return;
        ItemStack s = event.getItemStack();
        if (!(s.getItem() instanceof ItemBastonOrdenes) || !(event.getTarget() instanceof EntityColono)) return;
        event.setCanceled(true);
        if (event.getWorld().isRemote) return;

        EntityPlayer pl = event.getEntityPlayer();
        EntityColono c = (EntityColono) event.getTarget();
        ModoBaston m = getModo(s);

        if (m == ModoBaston.GUARDIA) {
            c.setProfesion(EntityColono.Profesion.GUARDIA);
            pl.sendMessage(new TextComponentString(m.color + "Guardia asignado!"));
        } else if (m == ModoBaston.MINERO) {
            c.setProfesion(EntityColono.Profesion.MINERO);
            pl.sendMessage(new TextComponentString(m.color + "Minero asignado!"));
        } else if (m == ModoBaston.TALAR) {
            c.setProfesion(EntityColono.Profesion.TALAR);
            pl.sendMessage(new TextComponentString(m.color + "Lenador asignado!"));
        } else if (m != ModoBaston.ALMACEN) {
            if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
            s.getTagCompound().setUniqueId("ColonoSel", c.getUniqueID());
            s.getTagCompound().setInteger("ModoPend", m.ordinal());
            pl.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Colono seleccionado. Presiona INTERACTUAR dentro de la casa o sembrado."));
        }
    }

    @SubscribeEvent
    public static void onInteractBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != EnumHand.MAIN_HAND) return;
        ItemStack s = event.getItemStack();
        if (!(s.getItem() instanceof ItemBastonOrdenes)) return;
        event.setCanceled(true);
        if (event.getWorld().isRemote) return;
        procesarInteraccionZona(event.getEntityPlayer(), event.getWorld(), event.getPos(), event.getPos().offset(event.getFace()), s);
    }

    @SubscribeEvent
    public static void onInteractItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != EnumHand.MAIN_HAND) return;
        ItemStack s = event.getItemStack();
        if (!(s.getItem() instanceof ItemBastonOrdenes) || event.getWorld().isRemote) return;
        BlockPos pies = new BlockPos(event.getEntityPlayer());
        procesarInteraccionZona(event.getEntityPlayer(), event.getWorld(), pies.down(), pies, s);
    }

    private static void procesarInteraccionZona(EntityPlayer pl, World w, BlockPos posBloque, BlockPos interior, ItemStack s) {
        ModoBaston m = getModo(s);
        if (m == ModoBaston.ALMACEN) {
            boolean ok = AlmacenAldeaData.get(w).escanearYRegistrar(w, interior) || AlmacenAldeaData.get(w).escanearYRegistrar(w, posBloque);
            pl.sendMessage(new TextComponentString(ok ? TextFormatting.LIGHT_PURPLE + "Almacen registrado!" : TextFormatting.RED + "Almacen invalido: minimo puerta, cofres y 2 de alto."));
            return;
        }

        if (s.hasTagCompound() && s.getTagCompound().hasUniqueId("ColonoSel")) {
            Entity e = ((WorldServer) w).getEntityFromUuid(s.getTagCompound().getUniqueId("ColonoSel"));
            ModoBaston mp = ModoBaston.values()[s.getTagCompound().getInteger("ModoPend")];
            if (e instanceof EntityColono) {
                EntityColono c = (EntityColono) e;
                if (mp == ModoBaston.CASA) {
                    BlockPos cama = validarCasaSinLimite(w, interior);
                    if (cama == null) cama = validarCasaSinLimite(w, posBloque);
                    if (cama != null) {
                        c.setCamaPos(cama);
                        pl.sendMessage(new TextComponentString(TextFormatting.GREEN + "Casa y cama asignadas!"));
                    } else {
                        pl.sendMessage(new TextComponentString(TextFormatting.RED + "Casa invalida: minimo 3x3 interior, paredes de 2 de alto, puerta y cama."));
                    }
                } else if (mp == ModoBaston.FARMER) {
                    BlockPos suelo = validarSembradoSinLimite(w, posBloque) ? posBloque : (validarSembradoSinLimite(w, interior) ? interior : null);
                    if (suelo != null) {
                        c.setProfesion(EntityColono.Profesion.FARMER);
                        c.setTrabajoPos(suelo);
                        pl.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Sembrado asignado al Granjero!"));
                    } else {
                        pl.sendMessage(new TextComponentString(TextFormatting.RED + "Sembrado invalido: minimo 3x3 con agua, tierra y un cofre."));
                    }
                } else if (mp == ModoBaston.TRADER) {
                    int tt = detectarTraderSinLimite(w, interior);
                    if (tt == -1) tt = detectarTraderSinLimite(w, posBloque);
                    if (tt != -1) {
                        c.setProfesion(EntityColono.Profesion.TRADER);
                        c.setTrabajoPos(interior);
                        c.setTipoTrader(tt);
                        String[] nTr = {"Granjero", "Herrero", "Bibliotecario", "Alquimista ^(Pociones^)"};
                        pl.sendMessage(new TextComponentString(TextFormatting.AQUA + "Trader asignado: " + nTr[tt]));
                    } else {
                        pl.sendMessage(new TextComponentString(TextFormatting.RED + "No se encontro mesa de profesion dentro de la casa."));
                    }
                } else if (mp == ModoBaston.CRAFTEO) {
                    BlockPos mesa = buscarMesaSinLimite(w, posBloque);
                    if (mesa == null) mesa = buscarMesaSinLimite(w, interior);
                    if (mesa != null) {
                        c.setProfesion(EntityColono.Profesion.CRAFTEO);
                        c.setTrabajoPos(mesa);
                        pl.sendMessage(new TextComponentString(TextFormatting.GOLD + "Mesa de crafteo asignada al Artesano!"));
                    } else {
                        pl.sendMessage(new TextComponentString(TextFormatting.RED + "Toca una Mesa de Crafteo o dentro de su taller."));
                    }
                }
            }
            s.getTagCompound().removeTag("ColonoSel");
        }
    }

    private static BlockPos validarCasaSinLimite(World w, BlockPos inicio) {
        boolean puerta = false;
        BlockPos cama = null;
        int paredesAlto2 = 0;
        Set<BlockPos> visitados = new HashSet<>();
        Queue<BlockPos> cola = new ArrayDeque<>();
        cola.add(inicio);
        visitados.add(inicio);

        while (!cola.isEmpty() && visitados.size() < 3000) {
            BlockPos actual = cola.poll();
            for (int dy = -1; dy <= 2; dy++) {
                Block b = w.getBlockState(actual.up(dy)).getBlock();
                if (b instanceof BlockDoor) puerta = true;
                if (b instanceof BlockBed) cama = actual.up(dy);
            }
            for (EnumFacing dir : EnumFacing.HORIZONTALS) {
                BlockPos sig = actual.offset(dir);
                if (visitados.contains(sig)) continue;
                Block b0 = w.getBlockState(sig).getBlock();
                boolean esPuerta = b0 instanceof BlockDoor || w.getBlockState(sig.up(1)).getBlock() instanceof BlockDoor;
                boolean esCama = b0 instanceof BlockBed;
                if (!w.getBlockState(sig).isFullCube() || esPuerta || esCama) {
                    visitados.add(sig);
                    if (!esPuerta) cola.add(sig);
                } else if (w.getBlockState(sig).isFullCube() && w.getBlockState(sig.up(1)).isFullCube()) {
                    paredesAlto2++;
                }
            }
        }
        return (puerta && cama != null && visitados.size() >= 9 && paredesAlto2 >= 8) ? cama : null;
    }

    private static boolean validarSembradoSinLimite(World w, BlockPos inicio) {
        boolean agua = false, tierra = false, cofre = false;
        Set<BlockPos> visitados = new HashSet<>();
        Queue<BlockPos> cola = new ArrayDeque<>();
        cola.add(inicio);
        visitados.add(inicio);

        while (!cola.isEmpty() && visitados.size() < 4000) {
            BlockPos actual = cola.poll();
            Block b = w.getBlockState(actual).getBlock();
            if (w.getBlockState(actual).getMaterial() == Material.WATER || b instanceof BlockLiquid) agua = true;
            if (b == Blocks.DIRT || b == Blocks.GRASS || b instanceof BlockFarmland) tierra = true;
            if (w.getTileEntity(actual) instanceof TileEntityChest || w.getTileEntity(actual.up()) instanceof TileEntityChest) cofre = true;

            for (EnumFacing dir : EnumFacing.HORIZONTALS) {
                BlockPos sig = actual.offset(dir);
                if (visitados.contains(sig)) continue;
                Block bs = w.getBlockState(sig).getBlock();
                boolean esParte = bs == Blocks.DIRT || bs == Blocks.GRASS || bs instanceof BlockFarmland || w.getBlockState(sig).getMaterial() == Material.WATER || w.getTileEntity(sig) instanceof TileEntityChest || w.getTileEntity(sig.up()) instanceof TileEntityChest;
                if (esParte) {
                    visitados.add(sig);
                    cola.add(sig);
                }
            }
        }
        return agua && tierra && cofre && visitados.size() >= 9;
    }

    private static int detectarTraderSinLimite(World w, BlockPos inicio) {
        Set<BlockPos> visitados = new HashSet<>();
        Queue<BlockPos> cola = new ArrayDeque<>();
        cola.add(inicio);
        visitados.add(inicio);
        while (!cola.isEmpty() && visitados.size() < 2000) {
            BlockPos actual = cola.poll();
            for (int dy = -1; dy <= 2; dy++) {
                Block b = w.getBlockState(actual.up(dy)).getBlock();
                if (b == Blocks.BREWING_STAND) return 3;
                if (b == Blocks.ANVIL || b == Blocks.FURNACE) return 1;
                if (b == Blocks.BOOKSHELF || b == Blocks.ENCHANTING_TABLE) return 2;
                if (b == Blocks.CRAFTING_TABLE) return 0;
            }
            for (EnumFacing dir : EnumFacing.HORIZONTALS) {
                BlockPos sig = actual.offset(dir);
                if (!visitados.contains(sig) && !w.getBlockState(sig).isFullCube()) {
                    visitados.add(sig);
                    cola.add(sig);
                }
            }
        }
        return -1;
    }

    private static BlockPos buscarMesaSinLimite(World w, BlockPos inicio) {
        if (w.getBlockState(inicio).getBlock() instanceof BlockWorkbench) return inicio;
        for (int x = -12; x <= 12; x++) for (int y = -2; y <= 3; y++) for (int z = -12; z <= 12; z++) {
            BlockPos p = inicio.add(x, y, z);
            if (w.getBlockState(p).getBlock() instanceof BlockWorkbench) return p;
        }
        return null;
    }

    @Override
    public void addInformation(ItemStack s, @Nullable World w, List<String> t, ITooltipFlag f) {
        t.add("Modo: " + getModo(s).color + getModo(s).nombre);
        t.add(TextFormatting.GRAY + "Shift + Rueda para cambiar");
    }
}

