package com.seguidorpro.mod.compat;

import com.google.common.collect.Multimap;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import java.util.Collection;

public class EquipmentScanner {

    public static void equiparMejorCombate(EntitySeguidor seg) {
        int mejorSlotArma = -1;
        double mejorDano = obtenerDanoArma(seg.equipo.getStackInSlot(4));

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && !(st.getItem() instanceof ItemShield)) {
                double d = obtenerDanoArma(st);
                if (d > mejorDano) {
                    mejorDano = d;
                    mejorSlotArma = i;
                }
            }
        }
        if (mejorSlotArma >= 0) {
            ItemStack actual = seg.equipo.getStackInSlot(4);
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorSlotArma));
            seg.mochila.setInventorySlotContents(mejorSlotArma, actual);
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
        if (esPico) {
            return it instanceof ItemPickaxe || it.getToolClasses(st).contains("pickaxe");
        } else {
            return it instanceof ItemAxe || it.getToolClasses(st).contains("axe");
        }
    }

    private static float obtenerVelocidadHerramienta(ItemStack st, boolean esPico) {
        if (st.isEmpty()) return 0.0F;
        float vel = st.getDestroySpeed(esPico ? Blocks.STONE.getDefaultState() : Blocks.LOG.getDefaultState());
        int harvest = st.getItem().getHarvestLevel(st, esPico ? "pickaxe" : "axe", null, null);
        return vel + (harvest * 5.0F);
    }

    private static double obtenerDanoArma(ItemStack st) {
        if (st.isEmpty()) return 0.0D;
        Item it = st.getItem();
        double base = 0.0D;
        if (it instanceof ItemSword) {
            base = ((ItemSword) it).getAttackDamage() + 4.0D;
        } else if (it instanceof ItemTool) {
            base = 2.0D;
        }
        Multimap<String, AttributeModifier> map = st.getAttributeModifiers(EntityEquipmentSlot.MAINHAND);
        Collection<AttributeModifier> mods = map.get(SharedMonsterAttributes.ATTACK_DAMAGE.getName());
        if (mods != null) {
            double attrSum = 0.0D;
            for (AttributeModifier mod : mods) {
                if (mod.getOperation() == 0) {
                    attrSum += mod.getAmount();
                }
            }
            if (attrSum > 0.0D) return attrSum + 1.0D;
        }
        return base;
    }
}
