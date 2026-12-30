package com.seguidorpro.mod.compat;

import com.google.common.collect.Multimap;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.UUID;

public class BaublesScanner {

    private static final UUID BAUBLE_HP_UUID = UUID.fromString("a1b2c3d4-1111-2222-3333-444455556601");
    private static final UUID BAUBLE_DMG_UUID = UUID.fromString("a1b2c3d4-1111-2222-3333-444455556602");
    private static final UUID BAUBLE_ARMOR_UUID = UUID.fromString("a1b2c3d4-1111-2222-3333-444455556603");
    private static final UUID BAUBLE_SPEED_UUID = UUID.fromString("a1b2c3d4-1111-2222-3333-444455556604");

    public static boolean isBaublesLoaded() {
        return Loader.isModLoaded("baubles");
    }

    public static void actualizarEfectosBaubles(EntitySeguidor seguidor) {
        if (!isBaublesLoaded()) return;

        double bonusVida = 0.0D;
        double bonusDano = 0.0D;
        double bonusArmadura = 0.0D;
        double bonusVelocidad = 0.0D;

        for (int i = 0; i < seguidor.baublesInv.getSizeInventory(); i++) {
            ItemStack stack = seguidor.baublesInv.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            try {
                for (Class<?> iface : stack.getItem().getClass().getInterfaces()) {
                    if (iface.getName().equals("baubles.api.IBauble")) {
                        Method onWornTick = iface.getMethod("onWornTick", ItemStack.class, net.minecraft.entity.EntityLivingBase.class);
                        onWornTick.invoke(stack.getItem(), stack, seguidor);
                    }
                }
            } catch (Exception ignored) {}

            for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
                Multimap<String, AttributeModifier> map = stack.getAttributeModifiers(slot);
                bonusVida += sumarAtributo(map, SharedMonsterAttributes.MAX_HEALTH.getName());
                bonusDano += sumarAtributo(map, SharedMonsterAttributes.ATTACK_DAMAGE.getName());
                bonusArmadura += sumarAtributo(map, SharedMonsterAttributes.ARMOR.getName());
                bonusVelocidad += sumarAtributo(map, SharedMonsterAttributes.MOVEMENT_SPEED.getName());
            }

            ResourceLocation reg = stack.getItem().getRegistryName();
            String idName = reg != null ? reg.getResourcePath().toLowerCase() : "";
            NBTTagCompound tag = stack.getTagCompound();
            String nbtStr = tag != null ? tag.toString().toLowerCase() : "";

            if (idName.contains("ring_speed") || idName.contains("speed") || idName.contains("agility") || idName.contains("cloud") || nbtStr.contains("speed")) {
                seguidor.addPotionEffect(new PotionEffect(MobEffects.SPEED, 40, 0, true, false));
            }
            if (idName.contains("strength") || idName.contains("power") || idName.contains("wrath") || idName.contains("titan") || nbtStr.contains("strength")) {
                seguidor.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 40, 0, true, false));
            }
            if (idName.contains("regen") || idName.contains("heart") || idName.contains("vitality") || idName.contains("life") || nbtStr.contains("regeneration")) {
                seguidor.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 40, 0, true, false));
            }
            if (idName.contains("shield") || idName.contains("obsidian") || idName.contains("ankh") || idName.contains("resistance") || idName.contains("cobalt")) {
                seguidor.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 40, 0, true, false));
            }
            if (idName.contains("fire") || idName.contains("magma") || idName.contains("lava") || idName.contains("dragon")) {
                seguidor.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
            }
            if (idName.contains("jump") || idName.contains("balloon") || idName.contains("feather")) {
                seguidor.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 40, 1, true, false));
            }
            if (idName.contains("night") || idName.contains("sunglasses") || idName.contains("goggles")) {
                seguidor.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 220, 0, true, false));
            }
            if (idName.contains("water") || idName.contains("neptune") || idName.contains("gill")) {
                seguidor.addPotionEffect(new PotionEffect(MobEffects.WATER_BREATHING, 40, 0, true, false));
            }
            if (idName.contains("haste") || idName.contains("miner") || idName.contains("dig")) {
                seguidor.addPotionEffect(new PotionEffect(MobEffects.HASTE, 40, 1, true, false));
            }
            if (idName.contains("health") || idName.contains("heart") || idName.contains("vitality")) {
                bonusVida += 4.0D;
            }
            if (idName.contains("shield") || idName.contains("ankh") || idName.contains("cobalt")) {
                bonusArmadura += 4.0D;
            }
        }

        aplicarModificador(seguidor.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH), BAUBLE_HP_UUID, "BaubleHP", bonusVida);
        aplicarModificador(seguidor.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE), BAUBLE_DMG_UUID, "BaubleDmg", bonusDano);
        aplicarModificador(seguidor.getEntityAttribute(SharedMonsterAttributes.ARMOR), BAUBLE_ARMOR_UUID, "BaubleArmor", bonusArmadura);
        aplicarModificador(seguidor.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED), BAUBLE_SPEED_UUID, "BaubleSpeed", bonusVelocidad);
    }

    private static double sumarAtributo(Multimap<String, AttributeModifier> map, String attrName) {
        double total = 0.0D;
        Collection<AttributeModifier> mods = map.get(attrName);
        if (mods != null) {
            for (AttributeModifier mod : mods) {
                if (mod.getOperation() == 0) {
                    total += mod.getAmount();
                }
            }
        }
        return total;
    }

    private static void aplicarModificador(IAttributeInstance attr, UUID uuid, String name, double amount) {
        if (attr == null) return;
        AttributeModifier existing = attr.getModifier(uuid);
        if (existing != null) {
            if (existing.getAmount() == amount) return;
            attr.removeModifier(uuid);
        }
        if (amount > 0.0D) {
            attr.applyModifier(new AttributeModifier(uuid, name, amount, 0));
        }
    }
}
