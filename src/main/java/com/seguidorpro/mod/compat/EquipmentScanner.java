package com.seguidorpro.mod.compat;

import com.google.common.collect.Multimap;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArrow;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import java.util.Collection;
import java.util.Map;

public class EquipmentScanner {

    public static void equiparMejorArmadura(EntitySeguidor seg) {
        EntityEquipmentSlot[] armorSlots = new EntityEquipmentSlot[] {
            EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
        };

        for (int idx = 0; idx < 4; idx++) {
            EntityEquipmentSlot slotTipo = armorSlots[idx];
            ItemStack actual = seg.equipo.getStackInSlot(idx);

            if (!actual.isEmpty() && EnchantmentHelper.hasBindingCurse(actual)) {
                continue;
            }

            double mejorPuntaje = obtenerPuntajeArmadura(actual, slotTipo);
            int mejorSlotMochila = -1;

            for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
                ItemStack st = seg.mochila.getStackInSlot(i);
                if (!st.isEmpty() && esArmaduraParaSlot(st, slotTipo) && !EnchantmentHelper.hasBindingCurse(st)) {
                    double p = obtenerPuntajeArmadura(st, slotTipo);
                    if (p > mejorPuntaje) {
                        mejorPuntaje = p;
                        mejorSlotMochila = i;
                    }
                }
            }

            if (mejorSlotMochila >= 0) {
                ItemStack nueva = seg.mochila.getStackInSlot(mejorSlotMochila);
                seg.equipo.setInventorySlotContents(idx, nueva);
                seg.mochila.setInventorySlotContents(mejorSlotMochila, actual);
                seg.sincronizarEquipoVisible();
            }
        }
    }

    private static boolean esArmaduraParaSlot(ItemStack st, EntityEquipmentSlot slotTipo) {
        if (st.getItem() instanceof ItemArmor) {
            return ((ItemArmor) st.getItem()).armorType == slotTipo;
        }
        return st.getItem().isValidArmor(st, slotTipo, null);
    }

    private static double obtenerPuntajeArmadura(ItemStack st, EntityEquipmentSlot slotTipo) {
        if (st.isEmpty() || !esArmaduraParaSlot(st, slotTipo)) return -1.0D;
        double puntaje = 0.0D;
        if (st.getItem() instanceof ItemArmor) {
            ItemArmor armor = (ItemArmor) st.getItem();
            puntaje += armor.damageReduceAmount * 4.0D;
            puntaje += armor.toughness * 2.0D;
        }
        Multimap<String, AttributeModifier> map = st.getAttributeModifiers(slotTipo);
        Collection<AttributeModifier> mods = map.get(SharedMonsterAttributes.ARMOR.getName());
        if (mods != null) {
            for (AttributeModifier m : mods) {
                if (m.getOperation() == 0) puntaje += m.getAmount() * 4.0D;
            }
        }
        Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(st);
        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            Enchantment ench = entry.getKey();
            int lvl = entry.getValue();
            if (ench == Enchantments.BINDING_CURSE || ench == Enchantments.VANISHING_CURSE) continue;
            if (ench == Enchantments.PROTECTION) puntaje += lvl * 3.5D;
            else if (ench == Enchantments.PROJECTILE_PROTECTION || ench == Enchantments.FIRE_PROTECTION || ench == Enchantments.BLAST_PROTECTION) puntaje += lvl * 2.0D;
            else if (ench == Enchantments.UNBREAKING || ench == Enchantments.MENDING) puntaje += lvl * 2.5D;
            else puntaje += lvl * 1.5D;
        }
        return puntaje;
    }

    public static boolean tieneFlechas(EntitySeguidor seg) {
        if (seg.equipo.getStackInSlot(5).getItem() instanceof ItemArrow) return true;
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemArrow) return true;
        }
        return false;
    }

    public static ItemStack consumirFlecha(EntitySeguidor seg) {
        ItemStack off = seg.equipo.getStackInSlot(5);
        if (!off.isEmpty() && off.getItem() instanceof ItemArrow) {
            ItemStack f = off.splitStack(1);
            if (off.isEmpty()) seg.equipo.setInventorySlotContents(5, ItemStack.EMPTY);
            return f;
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemArrow) {
                ItemStack f = st.splitStack(1);
                if (st.isEmpty()) seg.mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                return f;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean equiparMejorArco(EntitySeguidor seg) {
        if (!tieneFlechas(seg)) return false;

        ItemStack actual = seg.equipo.getStackInSlot(4);
        double mejorPuntaje = (actual.getItem() instanceof ItemBow) ? obtenerPuntajeArco(actual) : -1.0D;
        int mejorSlot = -1;

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemBow) {
                double p = obtenerPuntajeArco(st);
                if (p > mejorPuntaje) {
                    mejorPuntaje = p;
                    mejorSlot = i;
                }
            }
        }

        if (mejorSlot >= 0) {
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorSlot));
            seg.mochila.setInventorySlotContents(mejorSlot, actual);
            seg.sincronizarEquipoVisible();
            return true;
        }
        return mejorPuntaje > 0.0D;
    }

    private static double obtenerPuntajeArco(ItemStack arco) {
        double puntaje = 10.0D;
        Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(arco);
        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            Enchantment ench = entry.getKey();
            int lvl = entry.getValue();
            if (ench == Enchantments.POWER) puntaje += lvl * 5.0D;
            else if (ench == Enchantments.FLAME) puntaje += 4.0D;
            else if (ench == Enchantments.PUNCH) puntaje += lvl * 2.0D;
            else if (ench == Enchantments.INFINITY) puntaje += 6.0D;
            else puntaje += lvl * 1.5D;
        }
        return puntaje;
    }

    public static void equiparMejorCombate(EntitySeguidor seg) {
        int mejorSlotArma = -1;
        ItemStack manoActual = seg.equipo.getStackInSlot(4);
        double mejorDano = (manoActual.getItem() instanceof ItemBow) ? 0.0D : obtenerDanoArma(manoActual);

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && !(st.getItem() instanceof ItemShield) && !(st.getItem() instanceof ItemBow)) {
                double d = obtenerDanoArma(st);
                if (d > mejorDano) {
                    mejorDano = d;
                    mejorSlotArma = i;
                }
            }
        }
        if (mejorSlotArma >= 0) {
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorSlotArma));
            seg.mochila.setInventorySlotContents(mejorSlotArma, manoActual);
        }

        ItemStack offHand = seg.equipo.getStackInSlot(5);
        if (offHand.isEmpty() || !(offHand.getItem() instanceof ItemShield)) {
            int mejorSlotEscudo = -1;
            int mejorDurabilidad = -1;
            for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
                ItemStack st = seg.mochila.getStackInSlot(i);
                if (!st.isEmpty() && st.getItem() instanceof ItemShield) {
                    int dur = st.getMaxDamage() - st.getItemDamage();
                    if (dur > mejorDurabilidad) {
                        mejorDurabilidad = dur;
                        mejorSlotEscudo = i;
                    }
                }
            }
            if (mejorSlotEscudo >= 0) {
                seg.equipo.setInventorySlotContents(5, seg.mochila.getStackInSlot(mejorSlotEscudo));
                seg.mochila.setInventorySlotContents(mejorSlotEscudo, offHand);
            }
        }
        seg.sincronizarEquipoVisible();
    }

    public static boolean equiparMejorPico(EntitySeguidor seg) {
        return equiparMejorHerramienta(seg, true);
    }

    public static boolean equiparMejorHacha(EntitySeguidor seg) {
        return equiparMejorHerramienta(seg, false);
    }

    private static boolean equiparMejorHerramienta(EntitySeguidor seg, boolean esPico) {
        ItemStack manoActual = seg.equipo.getStackInSlot(4);
        float mejorPuntaje = esHerramientaValida(manoActual, esPico) ? obtenerVelocidadHerramienta(manoActual, esPico) : -1.0F;
        int mejorSlot = -1;

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (esHerramientaValida(st, esPico)) {
                float p = obtenerVelocidadHerramienta(st, esPico);
                if (p > mejorPuntaje) {
                    mejorPuntaje = p;
                    mejorSlot = i;
                }
            }
        }

        if (mejorSlot >= 0) {
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorSlot));
            seg.mochila.setInventorySlotContents(mejorSlot, manoActual);
            seg.sincronizarEquipoVisible();
            return true;
        }
        return mejorPuntaje > 0.0F;
    }

    private static boolean esHerramientaValida(ItemStack st, boolean esPico) {
        if (st.isEmpty()) return false;
        Item it = st.getItem();
        if (esPico) return it instanceof ItemPickaxe || it.getToolClasses(st).contains("pickaxe");
        return it instanceof ItemAxe || it.getToolClasses(st).contains("axe");
    }

    private static float obtenerVelocidadHerramienta(ItemStack st, boolean esPico) {
        if (st.isEmpty()) return 0.0F;
        float vel = st.getDestroySpeed(esPico ? Blocks.STONE.getDefaultState() : Blocks.LOG.getDefaultState());
        int harvest = st.getItem().getHarvestLevel(st, esPico ? "pickaxe" : "axe", null, null);
        int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, st);
        return vel + (harvest * 5.0F) + (eff * 3.0F);
    }

    private static double obtenerDanoArma(ItemStack st) {
        if (st.isEmpty()) return 0.0D;
        Item it = st.getItem();
        double base = 0.0D;
        if (it instanceof ItemSword) base = ((ItemSword) it).getAttackDamage() + 4.0D;
        else if (it instanceof ItemTool) base = 2.0D;

        Multimap<String, AttributeModifier> map = st.getAttributeModifiers(EntityEquipmentSlot.MAINHAND);
        Collection<AttributeModifier> mods = map.get(SharedMonsterAttributes.ATTACK_DAMAGE.getName());
        if (mods != null) {
            double attrSum = 0.0D;
            for (AttributeModifier mod : mods) {
                if (mod.getOperation() == 0) attrSum += mod.getAmount();
            }
            if (attrSum > 0.0D) base = attrSum + 1.0D;
        }
        int sharp = EnchantmentHelper.getEnchantmentLevel(Enchantments.SHARPNESS, st);
        int smite = EnchantmentHelper.getEnchantmentLevel(Enchantments.SMITE, st);
        return base + (sharp * 1.5D) + (smite * 1.0D);
    }
}
