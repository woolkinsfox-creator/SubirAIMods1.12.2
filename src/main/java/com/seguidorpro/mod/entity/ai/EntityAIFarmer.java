package com.seguidorpro.mod.entity.ai;

import com.seguidorpro.mod.entity.EntityColono;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.BlockFence;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public class EntityAIFarmer extends EntityAIBase {
    private final EntityColono colono;
    private BlockPos objetivoActual;
    private int cooldown = 0;

    public EntityAIFarmer(EntityColono colono) {
        this.colono = colono;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        if (colono.getProfesion() != EntityColono.Profesion.FARMER) return false;
        if (!colono.puedeTrabajar() || colono.getTrabajoPos() == null) return false;
        if (!(colono.getHeldItemMainhand().getItem() instanceof ItemHoe)) return false;
        if (cooldown > 0) { cooldown--; return false; }
        objetivoActual = buscarCultivoObjetivo();
        return objetivoActual != null;
    }

    @Override
    public void updateTask() {
        if (objetivoActual == null) return;
        double distSq = colono.getDistanceSq(objetivoActual);
        if (distSq > 4.0D) {
            colono.getNavigator().tryMoveToXYZ(objetivoActual.getX() + 0.5, objetivoActual.getY() + 1.0, objetivoActual.getZ() + 0.5, 1.0D);
        } else {
            colono.getNavigator().clearPath();
            colono.getLookHelper().setLookPosition(objetivoActual.getX() + 0.5, objetivoActual.getY() + 1.0, objetivoActual.getZ() + 0.5, 10.0F, 10.0F);
            colono.swingArm(EnumHand.MAIN_HAND);
            procesarBloque(objetivoActual);
            objetivoActual = null;
            cooldown = 20;
        }
    }

    private List<BlockPos> obtenerCofresDentroDeVallas(BlockPos centro) {
        List<BlockPos> cofres = new ArrayList<>();
        for (int x = -8; x <= 8; x++) {
            for (int y = -1; y <= 2; y++) {
                for (int z = -8; z <= 8; z++) {
                    BlockPos p = centro.add(x, y, z);
                    if (colono.world.getBlockState(p).getBlock() == Blocks.CHEST) {
                        if (estaRodeadoDeVallas(p)) cofres.add(p);
                    }
                }
            }
        }
        return cofres;
    }

    private boolean estaRodeadoDeVallas(BlockPos pos) {
        int vallasDetectadas = 0;
        int[][] dirs = {{1,0}, {-1,0}, {0,1}, {0,-1}};
        for (int[] d : dirs) {
            for (int r = 1; r <= 12; r++) {
                BlockPos check = pos.add(d[0] * r, 0, d[1] * r);
                if (colono.world.getBlockState(check).getBlock() instanceof BlockFence ||
                    colono.world.getBlockState(check.up()).getBlock() instanceof BlockFence) {
                    vallasDetectadas++;
                    break;
                }
            }
        }
        return vallasDetectadas >= 3;
    }

    private BlockPos buscarCultivoObjetivo() {
        BlockPos centro = colono.getTrabajoPos();
        List<BlockPos> cofres = obtenerCofresDentroDeVallas(centro);
        boolean haySemillas = haySemillasEnCofres(cofres);

        for (int x = -8; x <= 8; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -8; z <= 8; z++) {
                    BlockPos tierra = centro.add(x, y, z);
                    if (colono.world.getBlockState(tierra).getBlock() instanceof BlockFarmland && estaRodeadoDeVallas(tierra)) {
                        BlockPos arriba = tierra.up();
                        IBlockState estadoArriba = colono.world.getBlockState(arriba);
                        if (estadoArriba.getBlock() instanceof BlockCrops) {
                            BlockCrops crop = (BlockCrops) estadoArriba.getBlock();
                            if (crop.isMaxAge(estadoArriba)) return tierra;
                        } else if (colono.world.isAirBlock(arriba) && haySemillas) {
                            return tierra;
                        }
                    }
                }
            }
        }
        return null;
    }

    private boolean haySemillasEnCofres(List<BlockPos> cofres) {
        for (BlockPos cPos : cofres) {
            TileEntity te = colono.world.getTileEntity(cPos);
            if (te instanceof TileEntityChest) {
                IItemHandler inv = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (inv != null) {
                    for (int i = 0; i < inv.getSlots(); i++) {
                        ItemStack s = inv.getStackInSlot(i);
                        if (!s.isEmpty() && s.getItem() instanceof IPlantable) return true;
                    }
                }
            }
        }
        return false;
    }

    private void procesarBloque(BlockPos tierra) {
        BlockPos arriba = tierra.up();
        IBlockState estadoArriba = colono.world.getBlockState(arriba);
        List<BlockPos> cofres = obtenerCofresDentroDeVallas(colono.getTrabajoPos());

        if (estadoArriba.getBlock() instanceof BlockCrops) {
            BlockCrops crop = (BlockCrops) estadoArriba.getBlock();
            if (crop.isMaxAge(estadoArriba)) {
                NonNullList<ItemStack> drops = NonNullList.create();
                crop.getDrops(drops, colono.world, arriba, estadoArriba, colono.getNivelFortuna());
                colono.world.destroyBlock(arriba, false);
                for (ItemStack drop : drops) guardarEnCofresGranja(cofres, drop);
                colono.ganarExperiencia(10);
                return;
            }
        }

        if (colono.world.isAirBlock(arriba)) {
            ItemStack semilla = extraerSemillaDeCofres(cofres);
            if (!semilla.isEmpty() && semilla.getItem() instanceof IPlantable) {
                IPlantable plantable = (IPlantable) semilla.getItem();
                colono.world.setBlockState(arriba, plantable.getPlant(colono.world, arriba));
                colono.ganarExperiencia(5);
            }
        }
    }

    private ItemStack extraerSemillaDeCofres(List<BlockPos> cofres) {
        for (BlockPos cPos : cofres) {
            TileEntity te = colono.world.getTileEntity(cPos);
            if (te instanceof TileEntityChest) {
                IItemHandler inv = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (inv != null) {
                    for (int i = 0; i < inv.getSlots(); i++) {
                        ItemStack s = inv.getStackInSlot(i);
                        if (!s.isEmpty() && s.getItem() instanceof IPlantable) return inv.extractItem(i, 1, false);
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private void guardarEnCofresGranja(List<BlockPos> cofres, ItemStack stack) {
        ItemStack restante = stack.copy();
        for (BlockPos cPos : cofres) {
            TileEntity te = colono.world.getTileEntity(cPos);
            if (te instanceof TileEntityChest) {
                IItemHandler inv = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (inv != null) {
                    restante = ItemHandlerHelper.insertItemStacked(inv, restante, false);
                    if (restante.isEmpty()) break;
                }
            }
        }
    }
}
