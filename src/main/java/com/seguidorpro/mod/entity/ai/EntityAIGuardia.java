package com.seguidorpro.mod.entity.ai;

import com.seguidorpro.mod.entity.EntityColono;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class EntityAIGuardia extends EntityAIBase {
    private final EntityColono guardia;
    private EntityLivingBase objetivo;
    private int cooldownAtaque = 0;
    private int cooldownPatrulla = 0;

    public EntityAIGuardia(EntityColono guardia) { this.guardia = guardia; this.setMutexBits(3); }
    @Override public boolean shouldExecute() { return guardia.getProfesion() == EntityColono.Profesion.GUARDIA && guardia.tieneCamaValida(); }

    @Override
    public void updateTask() {
        if (cooldownAtaque > 0) cooldownAtaque--;
        double radio = guardia.tieneArco() ? 50.0D : 10.0D;
        AxisAlignedBB area = guardia.getEntityBoundingBox().grow(radio, 12.0D, radio);
        List<EntityLivingBase> enemigos = guardia.world.getEntitiesWithinAABB(EntityLivingBase.class, area, e -> e instanceof IMob && e.isEntityAlive());

        if (!enemigos.isEmpty()) {
            objetivo = enemigos.get(0);
            guardia.getLookHelper().setLookPositionWithEntity(objetivo, 30.0F, 30.0F);
            double distSq = guardia.getDistanceSq(objetivo);
            if (guardia.tieneArco() && guardia.tieneFlechas()) {
                if (distSq > 400.0D && guardia.isModoPatrulla()) guardia.getNavigator().tryMoveToEntityLiving(objetivo, 1.1D);
                else guardia.getNavigator().clearPath();
                if (cooldownAtaque == 0 && guardia.canEntityBeSeen(objetivo)) {
                    guardia.attackEntityWithRangedAttack(objetivo, 1.0F);
                    cooldownAtaque = Math.max(12, 30 - guardia.getNivel());
                }
            } else {
                if (guardia.isModoPatrulla()) guardia.getNavigator().tryMoveToEntityLiving(objetivo, 1.2D);
                if (distSq <= 6.5D && cooldownAtaque == 0) {
                    guardia.attackEntityAsMob(objetivo);
                    cooldownAtaque = Math.max(8, 20 - guardia.getNivel());
                }
            }
            return;
        }

        if (!guardia.isModoPatrulla()) {
            guardia.getNavigator().clearPath();
        } else {
            if (cooldownPatrulla > 0) { cooldownPatrulla--; return; }
            List<EntityColono> colonos = guardia.world.getEntitiesWithinAABB(EntityColono.class, guardia.getEntityBoundingBox().grow(30.0D));
            BlockPos destino = guardia.getCamaPos();
            if (!colonos.isEmpty()) {
                EntityColono rc = colonos.get(guardia.getRNG().nextInt(colonos.size()));
                if (rc.getCamaPos() != null) destino = rc.getCamaPos();
            }
            if (destino != null) guardia.getNavigator().tryMoveToXYZ(destino.getX() + guardia.getRNG().nextInt(9) - 4, destino.getY(), destino.getZ() + guardia.getRNG().nextInt(9) - 4, 0.85D);
            cooldownPatrulla = 80;
        }
    }
}
