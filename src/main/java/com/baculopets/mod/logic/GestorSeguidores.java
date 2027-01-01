package com.baculopets.mod.logic;

import com.baculopets.mod.entity.EntityGhastMascota;
import com.baculopets.mod.item.ItemBaculoOrdenes.Orden;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber
public class GestorSeguidores {
    private static final String TAG_OWNER = "BaculoOwner";
    private static final String TAG_ORDEN = "BaculoOrden";
    private static final UUID ARMOR_MOD_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");

    public static void domarMob(EntityLiving mob, EntityPlayer owner) {
        if (mob instanceof EntityGhast && !(mob instanceof EntityGhastMascota)) {
            EntityGhastMascota ghastMascota = new EntityGhastMascota(mob.world);
            ghastMascota.setLocationAndAngles(mob.posX, mob.posY, mob.posZ, mob.rotationYaw, mob.rotationPitch);
            mob.world.spawnEntity(ghastMascota);
            mob.setDead();
            mob = ghastMascota;
        }
        if (mob instanceof EntityTameable) {
            ((EntityTameable) mob).setTamedBy(owner);
            ((EntityTameable) mob).setSitting(false);
        }
        NBTTagCompound data = mob.getEntityData();
        data.setUniqueId(TAG_OWNER, owner.getUniqueID());
        data.setInteger(TAG_ORDEN, Orden.SIGUEME.ordinal());
        mob.enablePersistence();
        mob.setAttackTarget(null);
        mob.setRevengeTarget(null);
    }

    public static void liberarMob(EntityLiving mob) {
        NBTTagCompound data = mob.getEntityData();
        data.removeTag(TAG_OWNER + "Most");
        data.removeTag(TAG_OWNER + "Least");
        data.removeTag(TAG_ORDEN);
        quitarBonusDefensa(mob);
        if (mob instanceof EntityTameable) {
            ((EntityTameable) mob).setTamed(false);
            ((EntityTameable) mob).setOwnerId(null);
            ((EntityTameable) mob).setSitting(false);
        }
    }

    public static boolean esSeguidorDe(Entity e, EntityPlayer pl) {
        if (!(e instanceof EntityLiving)) return false;
        if (e instanceof EntityTameable && ((EntityTameable) e).isOwner(pl)) return true;
        NBTTagCompound data = e.getEntityData();
        return data.hasUniqueId(TAG_OWNER) && pl.getUniqueID().equals(data.getUniqueId(TAG_OWNER));
    }

    public static boolean tieneDueno(Entity e) {
        if (e instanceof EntityTameable && ((EntityTameable) e).isTamed()) return true;
        return e.getEntityData().hasUniqueId(TAG_OWNER);
    }

    public static UUID getDuenoUUID(Entity e) {
        if (e instanceof EntityTameable && ((EntityTameable) e).getOwnerId() != null) return ((EntityTameable) e).getOwnerId();
        NBTTagCompound data = e.getEntityData();
        return data.hasUniqueId(TAG_OWNER) ? data.getUniqueId(TAG_OWNER) : null;
    }

    public static int aplicarOrdenATodos(EntityPlayer pl, Orden orden) {
        List<EntityLiving> list = pl.world.getEntitiesWithinAABB(EntityLiving.class, pl.getEntityBoundingBox().grow(48.0D), m -> esSeguidorDe(m, pl));
        for (EntityLiving mob : list) {
            if (orden == Orden.LIBRE) {
                liberarMob(mob);
                continue;
            }
            mob.getEntityData().setInteger(TAG_ORDEN, orden.ordinal());
            if (mob instanceof EntityTameable) {
                ((EntityTameable) mob).setSitting(orden == Orden.QUIETO);
            }
            if (orden == Orden.QUIETO) {
                mob.getNavigator().clearPath();
                mob.setAttackTarget(null);
            }
            if (orden == Orden.DEFENSIVO) aplicarBonusDefensa(mob);
            else quitarBonusDefensa(mob);
        }
        return list.size();
    }

    public static int ordenarAtacar(EntityPlayer pl, EntityLivingBase objetivo) {
        List<EntityLiving> list = pl.world.getEntitiesWithinAABB(EntityLiving.class, pl.getEntityBoundingBox().grow(48.0D), m -> esSeguidorDe(m, pl));
        int atacando = 0;
        for (EntityLiving mob : list) {
            int ord = mob.getEntityData().getInteger(TAG_ORDEN);
            if (ord == Orden.SIGUEME.ordinal() || ord == Orden.ATACA.ordinal()) {
                if (mob instanceof EntityTameable) ((EntityTameable) mob).setSitting(false);
                mob.setAttackTarget(objetivo);
                atacando++;
            }
        }
        return atacando;
    }
    private static void aplicarBonusDefensa(EntityLiving mob) {
        IAttributeInstance arm = mob.getEntityAttribute(SharedMonsterAttributes.ARMOR);
        if (arm != null && arm.getModifier(ARMOR_MOD_UUID) == null) {
            arm.applyModifier(new AttributeModifier(ARMOR_MOD_UUID, "BaculoDefensa", 10.0D, 0));
        }
    }

    private static void quitarBonusDefensa(EntityLiving mob) {
        IAttributeInstance arm = mob.getEntityAttribute(SharedMonsterAttributes.ARMOR);
        if (arm != null && arm.getModifier(ARMOR_MOD_UUID) != null) {
            arm.removeModifier(ARMOR_MOD_UUID);
        }
    }

    @SubscribeEvent
    public static void onSetTarget(LivingSetAttackTargetEvent event) {
        if (!(event.getEntityLiving() instanceof EntityLiving)) return;
        EntityLiving mob = (EntityLiving) event.getEntityLiving();
        if (!tieneDueno(mob) || event.getTarget() == null) return;

        UUID ownerId = getDuenoUUID(mob);
        EntityLivingBase target = event.getTarget();
        if (ownerId != null && (ownerId.equals(target.getUniqueID()) || ownerId.equals(getDuenoUUID(target)))) {
            mob.setAttackTarget(null);
        }
    }

    @SubscribeEvent
    public static void onAttacked(LivingAttackEvent event) {
        if (!(event.getEntityLiving() instanceof EntityLiving)) return;
        EntityLiving mob = (EntityLiving) event.getEntityLiving();
        if (!tieneDueno(mob)) return;

        int ord = mob.getEntityData().getInteger(TAG_ORDEN);
        if (ord == Orden.DEFENSIVO.ordinal()) {
            if (mob.world.rand.nextInt(100) < 45) {
                event.setCanceled(true);
                double lado = mob.world.rand.nextBoolean() ? 0.65D : -0.65D;
                Vec3d look = mob.getLookVec();
                mob.motionX = -look.z * lado;
                mob.motionY = 0.32D;
                mob.motionZ = look.x * lado;
                mob.velocityChanged = true;
                return;
            }
            if (event.getSource().getTrueSource() instanceof EntityLivingBase) {
                EntityLivingBase atacante = (EntityLivingBase) event.getSource().getTrueSource();
                if (!atacante.getUniqueID().equals(getDuenoUUID(mob))) {
                    mob.setAttackTarget(atacante);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntityLiving().world.isRemote || !(event.getEntityLiving() instanceof EntityLiving)) return;
        EntityLiving mob = (EntityLiving) event.getEntityLiving();
        if (!tieneDueno(mob)) return;

        int ord = mob.getEntityData().getInteger(TAG_ORDEN);
        UUID ownerId = getDuenoUUID(mob);
        World w = mob.world;
        EntityPlayer owner = ownerId != null ? w.getPlayerEntityByUUID(ownerId) : null;

        if (ord == Orden.QUIETO.ordinal()) {
            mob.getNavigator().clearPath();
            mob.motionX = 0;
            mob.motionZ = 0;
            mob.setAttackTarget(null);
            return;
        }

        if (ord == Orden.DEFENSIVO.ordinal()) {
            if (mob.ticksExisted % 40 == 0) mob.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 60, 1, true, false));
            List<EntityArrow> flechas = w.getEntitiesWithinAABB(EntityArrow.class, mob.getEntityBoundingBox().grow(3.5D));
            for (EntityArrow ar : flechas) {
                boolean flechaEnElAire = (ar.motionX * ar.motionX + ar.motionY * ar.motionY + ar.motionZ * ar.motionZ) > 0.01D;
                if (flechaEnElAire && mob.onGround) {
                    double lado = mob.world.rand.nextBoolean() ? 0.6D : -0.6D;
                    mob.motionX = -ar.motionZ * lado;
                    mob.motionY = 0.35D;
                    mob.motionZ = ar.motionX * lado;
                    mob.velocityChanged = true;
                    break;
                }
            }
        }

        if (ord == Orden.SIGUEME.ordinal() && owner != null) {
            double distSq = mob.getDistanceSq(owner);
            if (distSq > 400.0D) {
                mob.setPositionAndUpdate(owner.posX + w.rand.nextDouble() * 2 - 1, owner.posY, owner.posZ + w.rand.nextDouble() * 2 - 1);
            } else if (distSq > 12.0D && mob.getAttackTarget() == null) {
                mob.getNavigator().tryMoveToEntityLiving(owner, 1.25D);
            }
            if (mob.getAttackTarget() == null && owner.getRevengeTarget() != null && !esSeguidorDe(owner.getRevengeTarget(), owner)) {
                mob.setAttackTarget(owner.getRevengeTarget());
            }
        }

        if (ord == Orden.PATRULLA.ordinal()) {
            BlockPos spawn = owner != null && owner.getBedLocation(w.provider.getDimension()) != null
                ? owner.getBedLocation(w.provider.getDimension())
                : w.getSpawnPoint();
            if (mob.getAttackTarget() == null) {
                List<EntityLivingBase> enemigos = w.getEntitiesWithinAABB(EntityLivingBase.class, mob.getEntityBoundingBox().grow(16.0D), e -> e instanceof IMob && !tieneDueno(e));
                if (!enemigos.isEmpty()) {
                    mob.setAttackTarget(enemigos.get(0));
                } else if (mob.ticksExisted % 60 == 0) {
                    mob.getNavigator().tryMoveToXYZ(spawn.getX() + w.rand.nextInt(17) - 8, spawn.getY(), spawn.getZ() + w.rand.nextInt(17) - 8, 1.0D);
                }
            }
        }

        if (mob.getAttackTarget() != null && mob.getAttackTarget().isEntityAlive()) {
            EntityLivingBase t = mob.getAttackTarget();
            mob.getNavigator().tryMoveToEntityLiving(t, 1.25D);
            if (mob.getDistanceSq(t) <= 4.5D && mob.ticksExisted % 20 == 0) {
                mob.swingArm(EnumHand.MAIN_HAND);
                mob.attackEntityAsMob(t);
            }
        }
    }
}
