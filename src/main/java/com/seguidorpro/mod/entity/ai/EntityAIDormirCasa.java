package com.seguidorpro.mod.entity.ai;

import com.seguidorpro.mod.entity.EntityColono;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.BlockPos;

public class EntityAIDormirCasa extends EntityAIBase {
    private final EntityColono c;
    public EntityAIDormirCasa(EntityColono c) { this.c = c; setMutexBits(3); }

    @Override
    public boolean shouldExecute() {
        return !c.world.isDaytime() && c.tieneCamaValida() && c.getProfesion() != EntityColono.Profesion.GUARDIA;
    }

    @Override
    public void updateTask() {
        BlockPos p = c.getCamaPos();
        if (p == null) return;
        if (c.getDistanceSq(p) > 3.0D) {
            c.setDurmiendo(false);
            c.getNavigator().tryMoveToXYZ(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 1.0D);
        } else {
            c.getNavigator().clearPath();
            c.setPosition(p.getX() + 0.5, p.getY() + 0.56D, p.getZ() + 0.5);
            c.setDurmiendo(true);
        }
    }

    @Override
    public void resetTask() {
        c.setDurmiendo(false);
    }
}
