package com.seguidorpro.mod.entity.ai;

import com.seguidorpro.mod.entity.EntityColono;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.math.BlockPos;

public class EntityAIGuardia extends EntityAIBase {
    private final EntityColono g;
    private int cd = 0, cdPat = 0;
    public EntityAIGuardia(EntityColono g) { this.g = g; setMutexBits(3); }

    @Override
    public boolean shouldExecute() {
        return g.getProfesion() == EntityColono.Profesion.GUARDIA && g.tieneCamaValida();
    }

    @Override
    public void updateTask() {
        if (cd > 0) cd--;
        double r = g.tieneArco() ? 50.0D : 10.0D;
        List<EntityLivingBase> en = g.world.getEntitiesWithinAABB(EntityLivingBase.class, g.getEntityBoundingBox().grow(r, 12.0D, r), e -> e instanceof IMob && e.isEntityAlive());
        if (!en.isEmpty()) {
            EntityLivingBase o = en.get(0);
            g.getLookHelper().setLookPositionWithEntity(o, 30.0F, 30.0F);
            if (g.tieneArco() && g.tieneFlechas()) {
                if (g.isModoPatrulla() && g.getDistanceSq(o) > 400.0D) g.getNavigator().tryMoveToEntityLiving(o, 1.1D);
                else g.getNavigator().clearPath();
                if (cd == 0 && g.canEntityBeSeen(o)) { g.attackEntityWithRangedAttack(o, 1.0F); cd = Math.max(12, 30 - g.getNivel()); }
            } else {
                if (g.isModoPatrulla()) g.getNavigator().tryMoveToEntityLiving(o, 1.2D);
                if (g.getDistanceSq(o) <= 6.5D && cd == 0) { g.attackEntityAsMob(o); cd = Math.max(8, 20 - g.getNivel()); }
            }
            return;
        }
        if (!g.isModoPatrulla()) {
            g.getNavigator().clearPath();
        } else if (cdPat-- <= 0) {
            List<EntityColono> todos = g.world.getEntitiesWithinAABB(EntityColono.class, g.getEntityBoundingBox().grow(35.0D));
            BlockPos obj = g.getCamaPos();
            if (!todos.isEmpty()) {
                EntityColono rc = todos.get(g.getRNG().nextInt(todos.size()));
                if (rc.getCamaPos() != null) obj = rc.getCamaPos();
            }
            if (obj != null) g.getNavigator().tryMoveToXYZ(obj.getX() + g.getRNG().nextInt(11) - 5, obj.getY(), obj.getZ() + g.getRNG().nextInt(11) - 5, 0.9D);
            cdPat = 60;
        }
    }
}
