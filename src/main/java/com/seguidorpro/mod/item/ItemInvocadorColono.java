package com.seguidorpro.mod.item;

import com.seguidorpro.mod.entity.EntityColono;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

public class ItemInvocadorColono extends Item {
    public ItemInvocadorColono() {
        this.setUnlocalizedName("invocador_colono");
        this.setRegistryName("invocador_colono");
        this.setCreativeTab(CreativeTabs.MISC);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            BlockPos spawnPos = pos.offset(facing);
            EntityColono colono = new EntityColono(world);
            colono.setPosition(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
            colono.setOwnerId(player.getUniqueID());
            world.spawnEntity(colono);
            if (!player.capabilities.isCreativeMode) player.getHeldItem(hand).shrink(1);
            player.sendMessage(new TextComponentString(TextFormatting.GREEN + "Colono convocado! Asignale una cama con el Baston de Ordenes."));
        }
        return EnumActionResult.SUCCESS;
    }
}
