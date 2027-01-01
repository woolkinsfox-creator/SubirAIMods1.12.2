package com.baculopets.mod.logic;

import com.baculopets.mod.network.GuiHandler;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityVindicator;
import net.minecraft.entity.monster.EntityWitherSkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ManejadorEquipoMascota {

    public static boolean admiteEquipoCompleto(EntityLivingBase entity) {
        return entity instanceof EntitySkeleton ||
               entity instanceof EntityZombie ||
               entity instanceof EntityWitherSkeleton ||
               entity instanceof EntityPigZombie;
    }

    public static boolean admiteSoloArma(EntityLivingBase entity) {
        return entity instanceof EntityVindicator;
    }

    @SubscribeEvent
    public void alInteractuarConMascota(PlayerInteractEvent.EntityInteract event) {
        if (event.getWorld().isRemote || event.getHand() != EnumHand.MAIN_HAND) return;

        EntityPlayer player = event.getEntityPlayer();
        if (player.isSneaking() && event.getTarget() instanceof EntityLiving) {
            EntityLiving mob = (EntityLiving) event.getTarget();
            ItemStack mano = player.getHeldItemMainhand();
            if (!mano.isEmpty() && mano.getItem().getRegistryName() != null &&
                mano.getItem().getRegistryName().toString().contains("baculo_ordenes")) {
                if (admiteEquipoCompleto(mob) || admiteSoloArma(mob)) {
                    player.openGui("baculopets", GuiHandler.GUI_EQUIPO_ID, event.getWorld(), mob.getEntityId(), 0, 0);
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public void evitarQuemaduraSolar(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity.world.isRemote) return;

        if (entity instanceof EntityZombie || entity instanceof EntitySkeleton) {
            boolean esMascota = entity.getEntityData().getBoolean("EsMascota") || entity.hasCustomName();
            if (esMascota && entity.isBurning() && entity.world.isDaytime() && entity.world.canSeeSky(entity.getPosition())) {
                entity.extinguish();
            }
        }
    }

    public static boolean esObjetoValidoParaSlot(EntityLiving entity, EntityEquipmentSlot slot, ItemStack stack) {
        if (stack.isEmpty()) return true;

        if (admiteEquipoCompleto(entity)) {
            if (slot.getSlotType() == EntityEquipmentSlot.Type.ARMOR) {
                return stack.getItem() instanceof ItemArmor && ((ItemArmor) stack.getItem()).armorType == slot;
            }
            return slot == EntityEquipmentSlot.MAINHAND || slot == EntityEquipmentSlot.OFFHAND;
        }

        if (admiteSoloArma(entity)) {
            return slot == EntityEquipmentSlot.MAINHAND;
        }

        return false;
    }
}
