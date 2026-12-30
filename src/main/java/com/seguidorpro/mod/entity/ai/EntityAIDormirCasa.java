package com.seguidorpro.mod.entity.ai;

import com.seguidorpro.mod.entity.EntityColono;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.BlockPos;

public class EntityAIDormirCasa extends EntityAIBase {
    private final EntityColono colono;
    public EntityAIDormirCasa(EntityColono colono) { this.colono = colono; this.setMutexBits(3); }
    @Override public boolean shouldExecute() { return !colono.world.isDaytime() && colono.tieneCamaValida() && colono.getProfesion() != EntityColono.Profesion.GUARDIA; }
    @Override public void updateTask() {
        BlockPos cama = colono.getCamaPos();
        if (cama == null) return;
        if (colono.getDistanceSq(cama) > 2.5D) {
            colono.setDurmiendo(false);
            colono.getNavigator().tryMoveToXYZ(cama.getX() + 0.5, cama.getY() + 0.5, cama.getZ() + 0.5, 1.0D);
        } else {
            colono.getNavigator().clearPath();
            colono.setDurmiendo(true);
        }
    }
    @Override public void resetTask() { colono.setDurmiendo(false); }
}
