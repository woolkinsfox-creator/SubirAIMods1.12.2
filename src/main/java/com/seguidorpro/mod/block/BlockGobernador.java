package com.seguidorpro.mod.block;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.gui.GuiHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBanner;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

public class BlockGobernador extends Block {
    public BlockGobernador() {
        super(Material.IRON);
        setUnlocalizedName("bloque_gobernador");
        setRegistryName("bloque_gobernador");
        setHardness(3.0F);
        setCreativeTab(CreativeTabs.BUILDING_BLOCKS);
    }
    @Override
    public boolean onBlockActivated(World w, BlockPos p, IBlockState s, EntityPlayer pl, EnumHand h, EnumFacing f, float x, float y, float z) {
        if (!(w.getBlockState(p.up()).getBlock() instanceof BlockBanner)) {
            if (!w.isRemote) pl.sendMessage(new TextComponentString(TextFormatting.RED + "Pon un Estandarte arriba para crear una Civilizacion."));
            return true;
        }
        if (w.isRemote) pl.openGui(SeguidorMod.instance, GuiHandler.GUI_CIVILIZACION, w, p.getX(), p.getY(), p.getZ());
        return true;
    }
}
