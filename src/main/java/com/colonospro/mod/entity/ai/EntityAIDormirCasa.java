package com.colonospro.mod.entity.ai;
import com.colonospro.mod.entity.EntityColono;
import com.colonospro.mod.world.AlmacenAldeaData;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.BlockPos;

public class EntityAIDormirCasa extends EntityAIBase {
    private final EntityColono c;
    public EntityAIDormirCasa(EntityColono c) { this.c = c; setMutexBits(3); }
    @Override public boolean shouldExecute() {
        boolean descansar = !c.world.isDaytime() || AlmacenAldeaData.get(c.world).isModoDescanso();
        return descansar && c.tieneCamaValida() && c.getProfesion() != EntityColono.Profesion.GUARDIA;
    }
    @Override public void updateTask() {
        BlockPos p = c.getCamaPos(); if (p == null) return;
        if (c.getDistanceSq(p) > 2.8D) {
            c.setDurmiendo(false);
            c.getNavigator().tryMoveToXYZ(p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 1.0D);
        } else {
            c.getNavigator().clearPath();
            c.motionX = c.motionY = c.motionZ = 0;
            c.setPosition(p.getX() + 0.5, p.getY() + 0.58D, p.getZ() + 0.5);
            c.setDurmiendo(true);
        }
    }
    @Override public void resetTask() { c.setDurmiendo(false); }
}
