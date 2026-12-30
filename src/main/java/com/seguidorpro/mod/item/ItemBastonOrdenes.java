package com.seguidorpro.mod.item;

import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.world.AlmacenAldeaData;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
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
        ModoBaston(String nombre, TextFormatting color) { this.nombre = nombre; this.color = color; }
    }

    public ItemBastonOrdenes() {
        this.setUnlocalizedName("baston_ordenes");
        this.setRegistryName("baston_ordenes");
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.TOOLS);
    }

    public static ModoBaston getModo(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        int ordinal = stack.getTagCompound().getInteger("Modo");
        ModoBaston[] modos = ModoBaston.values();
        return modos[Math.abs(ordinal) % modos.length];
    }

    public static void cambiarModo(ItemStack stack, int direccion, EntityPlayer player) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        ModoBaston[] modos = ModoBaston.values();
        int actual = stack.getTagCompound().getInteger("Modo");
        int siguiente = (actual + (direccion > 0 ? -1 : 1) + modos.length) % modos.length;
        stack.getTagCompound().setInteger("Modo", siguiente);
        ModoBaston nuevoModo = modos[siguiente];
        player.sendStatusMessage(new TextComponentString(nuevoModo.color + "Baston: " + nuevoModo.nombre), true);
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (player.world.isRemote || !(target instanceof EntityColono)) return true;
        EntityColono colono = (EntityColono) target;
        ModoBaston modo = getModo(stack);
        if (modo == ModoBaston.GUARDIA) {
            colono.setProfesion(EntityColono.Profesion.GUARDIA);
            player.sendMessage(new TextComponentString(modo.color + "Colono asignado como Guardia!"));
        } else if (modo == ModoBaston.MINERO) {
            colono.setProfesion(EntityColono.Profesion.MINERO);
            player.sendMessage(new TextComponentString(modo.color + "Colono asignado como Minero!"));
        } else if (modo == ModoBaston.TALAR) {
            colono.setProfesion(EntityColono.Profesion.TALAR);
            player.sendMessage(new TextComponentString(modo.color + "Colono asignado como Lenador!"));
        } else if (modo != ModoBaston.ALMACEN) {
            if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound().setUniqueId("ColonoSeleccionado", colono.getUniqueID());
            stack.getTagCompound().setInteger("ModoPendiente", modo.ordinal());
            player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Colono seleccionado. Ahora toca el bloque objetivo."));
        }
        return true;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return EnumActionResult.SUCCESS;
        ItemStack stack = player.getHeldItem(hand);
        ModoBaston modo = getModo(stack);
        if (modo == ModoBaston.ALMACEN) {
            boolean ok = AlmacenAldeaData.get(world).escanearYRegistrar(world, pos);
            if (ok) player.sendMessage(new TextComponentString(TextFormatting.LIGHT_PURPLE + "Almacen registrado con exito!"));
            else player.sendMessage(new TextComponentString(TextFormatting.RED + "Almacen invalido: requiere puerta, cofres y 2 bloques de alto."));
            return EnumActionResult.SUCCESS;
        }
        if (stack.hasTagCompound() && stack.getTagCompound().hasUniqueId("ColonoSeleccionado")) {
            UUID colonoId = stack.getTagCompound().getUniqueId("ColonoSeleccionado");
            ModoBaston modoPendiente = ModoBaston.values()[stack.getTagCompound().getInteger("ModoPendiente")];
            Entity ent = ((WorldServer) world).getEntityFromUuid(colonoId);
            if (ent instanceof EntityColono) {
                EntityColono colono = (EntityColono) ent;
                if (modoPendiente == ModoBaston.CASA) {
                    if (world.getBlockState(pos).getBlock() instanceof BlockBed) {
                        colono.setCamaPos(pos);
                        player.sendMessage(new TextComponentString(TextFormatting.GREEN + "Cama asignada al colono!"));
                    } else {
                        player.sendMessage(new TextComponentString(TextFormatting.RED + "Debes tocar una cama en Modo Casa."));
                    }
                } else if (modoPendiente == ModoBaston.FARMER) {
                    colono.setProfesion(EntityColono.Profesion.FARMER);
                    colono.setTrabajoPos(pos);
                    player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Zona de cultivo asignada al Granjero!"));
                } else if (modoPendiente == ModoBaston.TRADER) {
                    Block b = world.getBlockState(pos).getBlock();
                    int tipoTrader = 0;
                    if (b == Blocks.ANVIL || b == Blocks.FURNACE) tipoTrader = 1;
                    else if (b == Blocks.BOOKSHELF || b == Blocks.ENCHANTING_TABLE) tipoTrader = 2;
                    else if (b == Blocks.BREWING_STAND) tipoTrader = 3;
                    colono.setProfesion(EntityColono.Profesion.TRADER);
                    colono.setTrabajoPos(pos);
                    colono.setTipoTrader(tipoTrader);
                    player.sendMessage(new TextComponentString(TextFormatting.AQUA + "Profesion de Trader fijada permanentemente!"));
                } else if (modoPendiente == ModoBaston.CRAFTEO) {
                    colono.setProfesion(EntityColono.Profesion.CRAFTEO);
                    colono.setTrabajoPos(pos);
                    player.sendMessage(new TextComponentString(TextFormatting.GOLD + "Cofre y taller asignados al Artesano!"));
                }
            }
            stack.getTagCompound().removeTag("ColonoSeleccionado");
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.PASS;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        ModoBaston modo = getModo(stack);
        tooltip.add("Modo actual: " + modo.color + modo.nombre);
        tooltip.add(TextFormatting.GRAY + "Agachate + Rueda del raton para cambiar");
    }
}
