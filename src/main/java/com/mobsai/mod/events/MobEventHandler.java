package com.mobsai.mod.events; 
 
import com.mobsai.mod.ai.EntityAIPickupAndEquip; 
import com.mobsai.mod.ai.EntityAIProgressiveCraft; 
import com.mobsai.mod.ai.EntityAIWarehouseAndWalls; 
import com.mobsai.mod.factions.FactionManager; 
import net.minecraft.entity.EntityLiving; 
import net.minecraft.entity.EntityLivingBase; 
import net.minecraft.entity.ai.EntityAIAttackMelee; 
import net.minecraft.entity.ai.EntityAINearestAttackableTarget; 
import net.minecraft.entity.monster.EntityMob; 
import net.minecraft.util.DamageSource; 
import net.minecraftforge.event.entity.EntityJoinWorldEvent; 
import net.minecraftforge.event.entity.living.LivingAttackEvent; 
import net.minecraftforge.event.entity.living.LivingDeathEvent; 
import net.minecraftforge.event.entity.living.LivingEvent; 
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent; 
import net.minecraftforge.fml.common.gameevent.TickEvent; 
 
public class MobEventHandler { 
 
    @SubscribeEvent 
    public void onEntityJoin(EntityJoinWorldEvent event) { 
        if (!event.getWorld().isRemote && event.getEntity() instanceof EntityMob) { 
            EntityMob mob = (EntityMob) event.getEntity(); 
            FactionManager.assignOrJoinFaction(mob); 
            mob.tasks.addTask(1, new EntityAIPickupAndEquip(mob)); 
            mob.tasks.addTask(2, new EntityAIAttackMelee(mob, 1.15D, false)); 
            mob.tasks.addTask(3, new EntityAIWarehouseAndWalls(mob)); 
            mob.tasks.addTask(4, new EntityAIProgressiveCraft(mob)); 
            mob.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityMob>(mob, EntityMob.class, 10, true, false, target -> { 
                if (target == null || target == mob) return false; 
                String myFaction = FactionManager.getFaction(mob); 
                String targetFaction = FactionManager.getFaction(target); 
                return FactionManager.areEnemies(myFaction, targetFaction); 
            })); 
        } 
    } 
 
    @SubscribeEvent 
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) { 
        if (!event.getEntity().world.isRemote && event.getEntity() instanceof EntityMob) { 
            EntityMob mob = (EntityMob) event.getEntity(); 
            String myFaction = FactionManager.getFaction(mob); 
            if (myFaction != null && !myFaction.isEmpty()) { 
                if (mob.isBurning() && mob.world.isDaytime() && mob.world.canSeeSky(mob.getPosition())) mob.extinguish(); 
            } 
            if (mob.ticksExisted % 40 == 0) FactionManager.updateLeader(mob); 
            EntityLivingBase target = mob.getAttackTarget(); 
            if (target instanceof EntityMob) { 
                String f2 = FactionManager.getFaction((EntityLiving) target); 
                if (!FactionManager.areEnemies(myFaction, f2)) mob.setAttackTarget(null); 
            } 
        } 
    } 
 
    @SubscribeEvent 
    public void onLivingAttack(LivingAttackEvent event) { 
        if (!event.getEntity().world.isRemote && event.getEntity() instanceof EntityMob) { 
            EntityMob mob = (EntityMob) event.getEntity(); 
            String faction = FactionManager.getFaction(mob); 
            if (faction != null && !faction.isEmpty() && event.getSource() == DamageSource.ON_FIRE) { 
                if (mob.world.isDaytime() && mob.world.canSeeSky(mob.getPosition())) { 
                    mob.extinguish(); 
                    event.setCanceled(true); 
                } 
            } 
        } 
    } 
 
    @SubscribeEvent 
    public void onWorldTick(TickEvent.WorldTickEvent event) { 
        if (!event.world.isRemote && event.phase == TickEvent.Phase.END) FactionManager.tickDiplomacy(); 
    } 
 
    @SubscribeEvent 
    public void onLivingDeath(LivingDeathEvent event) { 
        if (!event.getEntity().world.isRemote && event.getEntity() instanceof EntityMob) FactionManager.onMobDeath((EntityLiving) event.getEntity(), event.getSource()); 
    } 
} 
