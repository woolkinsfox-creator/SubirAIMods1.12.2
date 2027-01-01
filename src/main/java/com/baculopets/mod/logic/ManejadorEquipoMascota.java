package com.baculopets.mod.logic;

import com.baculopets.mod.BaculoMod;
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
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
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

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void alInteractuarConMascota(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != EnumHand.MAIN_HAND) return;

        EntityPlayer player = event.getEntityPlayer();
        if (event.getTarget() instanceof EntityLiving) {
            EntityLiving mob = (EntityLiving) event.getTarget();
            if (!GestorSeguidores.esSeguidorDe(mob, player)) return;

            ItemStack mano = player.getHeldItemMainhand();
            // Abre el inventario si NO tiene el báculo ni el caramelo en la mano
            if (mano.getItem() != BaculoMod.BACULO && mano.getItem() != BaculoMod.CARAMELO) {
                if (admiteEquipoCompleto(mob) || admiteSoloArma(mob)) {
                    if (!event.getWorld().isRemote) {
                        player.openGui(BaculoMod.instance, GuiHandler.GUI_EQUIPO_ID, event.getWorld(), mob.getEntityId(), 0, 0);
                    }
                    event.setCancellationResult(EnumActionResult.SUCCESS);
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
            if (GestorSeguidores.tieneDueno(entity) && entity.isBurning()) {
                entity.extinguish();
            }
        }
    }

    @SubscribeEvent
    public void cancelarDanoPorSol(LivingAttackEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity.world.isRemote) return;

        if ((entity instanceof EntityZombie || entity instanceof EntitySkeleton) && GestorSeguidores.tieneDueno(entity)) {
            if (event.getSource().isFireDamage() && entity.world.isDaytime()) {
                entity.extinguish();
                event.setCanceled(true);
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
