package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.Collection;

public class EquipmentScanner {

    public static void equiparMejorArmaYEscudo(EntitySeguidor seg) {
        int mejorSlotArma = -1;
        double mejorDano = evaluarDanoArma(seg.equipo.getStackInSlot(4));

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            double d = evaluarDanoArma(st);
            if (d > mejorDano) {
                mejorDano = d;
                mejorSlotArma = i;
            }
        }
        if (mejorSlotArma != -1) {
            ItemStack vieja = seg.equipo.getStackInSlot(4);
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorSlotArma));
            seg.mochila.setInventorySlotContents(mejorSlotArma, vieja);
        }

        ItemStack offhand = seg.equipo.getStackInSlot(5);
        if (!(offhand.getItem() instanceof ItemShield)) {
            int slotEscudo = -1;
            for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
                if (seg.mochila.getStackInSlot(i).getItem() instanceof ItemShield) {
                    slotEscudo = i;
                    break;
                }
            }
            if (slotEscudo != -1) {
                seg.equipo.setInventorySlotContents(5, seg.mochila.getStackInSlot(slotEscudo));
                seg.mochila.setInventorySlotContents(slotEscudo, offhand);
            } else {
                ItemStack escudoMochila = UsefulBackpacksScanner.extraerEscudoDeMochilas(seg);
                if (!escudoMochila.isEmpty()) {
                    seg.equipo.setInventorySlotContents(5, escudoMochila);
                    if (!offhand.isEmpty()) seg.guardarEnMochila(offhand);
                }
            }
        }
        seg.sincronizarEquipoVisible();
    }

    private static double evaluarDanoArma(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof ItemBow) return -1;
        double base = 1.0;
        Collection<AttributeModifier> mods = stack.getAttributeModifiers(EntityEquipmentSlot.MAINHAND)
                .get(SharedMonsterAttributes.ATTACK_DAMAGE.getName());
        for (AttributeModifier mod : mods) {
            base += mod.getAmount();
        }
        int filo = EnchantmentHelper.getEnchantmentLevel(Enchantments.SHARPNESS, stack);
        if (filo > 0) base += 0.5 * filo + 0.5;
        return base;
    }

    public static void equiparMejorArmadura(EntitySeguidor seg) {
        EntityEquipmentSlot[] slots = {
            EntityEquipmentSlot.HEAD,
            EntityEquipmentSlot.CHEST,
            EntityEquipmentSlot.LEGS,
            EntityEquipmentSlot.FEET
        };
        for (int s = 0; s < 4; s++) {
            EntityEquipmentSlot eqSlot = slots[s];
            ItemStack actual = seg.equipo.getStackInSlot(s);
            if (!actual.isEmpty() && EnchantmentHelper.hasBindingCurse(actual)) continue;

            double mejorScore = evaluarArmadura(actual, eqSlot);
            int mejorIdx = -1;
            for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
                ItemStack st = seg.mochila.getStackInSlot(i);
                if (st.isEmpty() || EnchantmentHelper.hasBindingCurse(st)) continue;
                double sc = evaluarArmadura(st, eqSlot);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorIdx = i;
                }
            }
            if (mejorIdx != -1) {
                seg.equipo.setInventorySlotContents(s, seg.mochila.getStackInSlot(mejorIdx));
                seg.mochila.setInventorySlotContents(mejorIdx, actual);
            }
        }
        seg.sincronizarEquipoVisible();
    }

    private static double evaluarArmadura(ItemStack stack, EntityEquipmentSlot slot) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemArmor)) return -1;
        ItemArmor armor = (ItemArmor) stack.getItem();
        if (armor.armorType != slot) return -1;
        double score = armor.damageReduceAmount * 2.0 + armor.toughness;
        score += EnchantmentHelper.getEnchantmentLevel(Enchantments.PROTECTION, stack) * 1.5;
        return score;
    }

    public static boolean equiparMejorArco(EntitySeguidor seg) {
        if (encontrarFlecha(seg).isEmpty() && EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, seg.equipo.getStackInSlot(4)) <= 0) {
            return false;
        }
        double mejorScore = evaluarArco(seg.equipo.getStackInSlot(4));
        int mejorIdx = -1;
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            double sc = evaluarArco(seg.mochila.getStackInSlot(i));
            if (sc > mejorScore) {
                mejorScore = sc;
                mejorIdx = i;
            }
        }
        if (mejorIdx != -1) {
            ItemStack vieja = seg.equipo.getStackInSlot(4);
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorIdx));
            seg.mochila.setInventorySlotContents(mejorIdx, vieja);
            seg.sincronizarEquipoVisible();
        }
        return seg.equipo.getStackInSlot(4).getItem() instanceof ItemBow;
    }

    private static double evaluarArco(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemBow)) return -1;
        double sc = 10.0;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, stack) * 3.0;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, stack) * 2.0;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, stack) * 4.0;
        return sc;
    }

    public static ItemStack encontrarFlecha(EntitySeguidor seg) {
        if (seg.equipo.getStackInSlot(5).getItem() instanceof ItemArrow) return seg.equipo.getStackInSlot(5);
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (st.getItem() instanceof ItemArrow) return st;
        }
        return UsefulBackpacksScanner.extraerFlechaDeMochilas(seg);
    }

    public static void consumirFlecha(EntitySeguidor seg, ItemStack arco) {
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, arco) > 0) return;
        ItemStack f = encontrarFlecha(seg);
        if (!f.isEmpty()) f.shrink(1);
    }

    public static boolean equiparMejorPicoParaBloque(EntitySeguidor seg, World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        int reqLevel = state.getBlock().getHarvestLevel(state);

        ItemStack actual = seg.equipo.getStackInSlot(4);
        double mejorScore = evaluarPico(actual, state, reqLevel);
        int mejorIdx = -1;

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            double sc = evaluarPico(st, state, reqLevel);
            if (sc > mejorScore) {
                mejorScore = sc;
                mejorIdx = i;
            }
        }

        if (mejorIdx != -1) {
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorIdx));
            seg.mochila.setInventorySlotContents(mejorIdx, actual);
            seg.sincronizarEquipoVisible();
            return true;
        }
        if (mejorScore > 0) return true;

        ItemStack deMochila = UsefulBackpacksScanner.extraerHerramientaDeMochilas(seg, ItemPickaxe.class);
        if (!deMochila.isEmpty() && evaluarPico(deMochila, state, reqLevel) > 0) {
            if (!actual.isEmpty()) seg.guardarEnMochila(actual);
            seg.equipo.setInventorySlotContents(4, deMochila);
            seg.sincronizarEquipoVisible();
            return true;
        }
        return false;
    }

    private static double evaluarPico(ItemStack stack, IBlockState state, int reqLevel) {
        if (stack.isEmpty()) return -1;
        int level = stack.getItem().getHarvestLevel(stack, "pickaxe", null, state);
        if (level < 0 && stack.getItem() instanceof ItemPickaxe) {
            level = ((ItemPickaxe) stack.getItem()).getToolMaterial().getHarvestLevel();
        }
        if (level < reqLevel) return -1;
        float speed = stack.getDestroySpeed(state);
        int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, stack);
        return speed + (eff > 0 ? eff * eff + 1 : 0) + level * 2.0;
    }

    public static int obtenerTiempoPicado(EntitySeguidor seg, World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        float hardness = state.getBlockHardness(world, pos);
        if (hardness < 0) return 9999;
        if (hardness == 0) return 2;
        ItemStack herramienta = seg.equipo.getStackInSlot(4);
        float speed = herramienta.isEmpty() ? 1.0F : herramienta.getDestroySpeed(state);
        if (speed > 1.0F) {
            int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, herramienta);
            if (eff > 0) speed += eff * eff + 1;
        }
        int ticks = Math.round((hardness * 30.0F) / Math.max(1.0F, speed));
        return Math.max(4, Math.min(80, ticks));
    }

    public static boolean equiparMejorHacha(EntitySeguidor seg) {
        ItemStack actual = seg.equipo.getStackInSlot(4);
        double mejorScore = evaluarHacha(actual);
        int mejorIdx = -1;
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            double sc = evaluarHacha(seg.mochila.getStackInSlot(i));
            if (sc > mejorScore) {
                mejorScore = sc;
                mejorIdx = i;
            }
        }
        if (mejorIdx != -1) {
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorIdx));
            seg.mochila.setInventorySlotContents(mejorIdx, actual);
            seg.sincronizarEquipoVisible();
            return true;
        }
        if (mejorScore > 0) return true;

        ItemStack deMochila = UsefulBackpacksScanner.extraerHerramientaDeMochilas(seg, ItemAxe.class);
        if (!deMochila.isEmpty()) {
            if (!actual.isEmpty()) seg.guardarEnMochila(actual);
            seg.equipo.setInventorySlotContents(4, deMochila);
            seg.sincronizarEquipoVisible();
            return true;
        }
        return false;
    }

    private static double evaluarHacha(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemAxe)) return -1;
        int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, stack);
        return 10.0 + eff * 3.0;
    }

    public static int prioridadOrden(ItemStack stack) {
        if (stack.isEmpty()) return 99;
        if (UsefulBackpacksScanner.esMochila(stack)) return 1;
        Item item = stack.getItem();
        if (item instanceof ItemSword || item instanceof ItemBow || item instanceof ItemShield) return 2;
        if (item instanceof ItemTool) return 3;
        if (item instanceof ItemArmor) return 4;
        if (item instanceof ItemFood) return 5;
        if (item == Items.ARROW || item == Items.BONE) return 6;
        return 7;
    }
}
