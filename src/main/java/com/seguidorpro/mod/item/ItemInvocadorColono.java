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
        setUnlocalizedName("invocador_colono");
        setRegistryName("invocador_colono");
        setCreativeTab(CreativeTabs.MISC);
    }
    @Override
    public EnumActionResult onItemUse(EntityPlayer pl, World w, BlockPos p, EnumHand h, EnumFacing f, float x, float y, float z) {
        if (!w.isRemote) {
            BlockPos sp = p.offset(f);
            EntityColono c = new EntityColono(w);
            c.setPosition(sp.getX() + 0.5, sp.getY(), sp.getZ() + 0.5);
            c.setOwnerId(pl.getUniqueID());
            w.spawnEntity(c);
            if (!pl.capabilities.isCreativeMode) pl.getHeldItem(h).shrink(1);
            pl.sendMessage(new TextComponentString(TextFormatting.GREEN + "Colono convocado!"));
        }
        return EnumActionResult.SUCCESS;
    }
}
