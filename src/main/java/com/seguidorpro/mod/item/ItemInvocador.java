package com.seguidorpro.mod.item;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.SkinManagerSeguidor;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ItemInvocador extends Item {
    public ItemInvocador() {
        this.setRegistryName(SeguidorMod.MODID, "invocador_seguidor");
        this.setUnlocalizedName("invocador_seguidor");
        this.setCreativeTab(CreativeTabs.MISC);
        this.setMaxStackSize(1);
        this.setMaxDamage(5);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        if (!worldIn.isRemote) {
            BlockPos spawnPos = pos.offset(facing);
            EntitySeguidor seg = new EntitySeguidor(worldIn);
            seg.setPosition(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
            worldIn.spawnEntity(seg);
            stack.damageItem(1, player);
        } else {
            SkinManagerSeguidor.marcarProximoInvocado();
        }
        return EnumActionResult.SUCCESS;
    }
}
