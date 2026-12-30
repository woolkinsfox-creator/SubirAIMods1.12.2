package com.seguidorpro.mod.entity.ai;
import com.seguidorpro.mod.entity.EntityColono;
import com.seguidorpro.mod.world.AlmacenAldeaData;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.math.BlockPos;

public class EntityAIGuardia extends EntityAIBase {
    private final EntityColono g; private int cd = 0, cdPat = 0;
    public EntityAIGuardia(EntityColono g) { this.g = g; setMutexBits(3); }
    @Override public boolean shouldExecute() { return g.getProfesion() == EntityColono.Profesion.GUARDIA && g.tieneCamaValida(); }
    @Override public void updateTask() {
        if (cd > 0) cd--;
        BlockPos centro = AlmacenAldeaData.get(g.world).getEstandartePos() != null ? AlmacenAldeaData.get(g.world).getEstandartePos() : g.getCamaPos();
        // Si se aleja mas de 20 bloques de la aldea, regresa de inmediato
        if (centro != null && g.getDistanceSq(centro) > 400.0D) {
            g.getNavigator().tryMoveToXYZ(centro.getX() + 0.5, centro.getY(), centro.getZ() + 0.5, 1.2D);
            return;
        }
        double r = g.tieneArco() ? 28.0D : 14.0D;
        List<EntityLivingBase> en = g.world.getEntitiesWithinAABB(EntityLivingBase.class, g.getEntityBoundingBox().grow(r, 8.0D, r), e -> e instanceof IMob && e.isEntityAlive() && estaCercaDeAldeaOColono(e, centro));
        if (!en.isEmpty()) {
            EntityLivingBase o = en.get(0); g.getLookHelper().setLookPositionWithEntity(o, 30.0F, 30.0F);
            if (g.tieneArco() && g.tieneFlechas()) {
                g.getNavigator().clearPath();
                if (cd == 0 && g.canEntityBeSeen(o)) { g.attackEntityWithRangedAttack(o, 1.0F); cd = Math.max(12, 30 - g.getNivel()); }
            } else {
                if (g.isModoPatrulla()) g.getNavigator().tryMoveToEntityLiving(o, 1.15D);
                if (g.getDistanceSq(o) <= 6.5D && cd == 0) { g.attackEntityAsMob(o); cd = Math.max(8, 20 - g.getNivel()); }
            }
            return;
        }
        if (!g.isModoPatrulla()) g.getNavigator().clearPath();
        else if (cdPat-- <= 0 && centro != null) {
            g.getNavigator().tryMoveToXYZ(centro.getX() + g.getRNG().nextInt(17) - 8, centro.getY(), centro.getZ() + g.getRNG().nextInt(17) - 8, 0.85D);
            cdPat = 70;
        }
    }
    private boolean estaCercaDeAldeaOColono(EntityLivingBase enemigo, BlockPos centro) {
        if (centro != null && enemigo.getDistanceSq(centro) <= 324.0D) return true;
        List<EntityColono> cercanos = g.world.getEntitiesWithinAABB(EntityColono.class, enemigo.getEntityBoundingBox().grow(12.0D));
        return !cercanos.isEmpty();
    }
}
