    public static void domarMob(EntityLiving mob, EntityPlayer owner) {
        if (mob instanceof net.minecraft.entity.monster.EntityGhast && !(mob instanceof com.baculopets.mod.entity.EntityGhastMascota)) {
            com.baculopets.mod.entity.EntityGhastMascota ghastMascota = new com.baculopets.mod.entity.EntityGhastMascota(mob.world);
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
