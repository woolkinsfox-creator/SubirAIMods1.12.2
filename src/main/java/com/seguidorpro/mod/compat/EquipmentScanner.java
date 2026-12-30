package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EquipmentScanner {

    public static void equiparMejorEquipoCombate(EntitySeguidor s) {
        int mejorIdxArma = -1;
        double mejorPuntajeArma = puntajeArma(s.equipo.getStackInSlot(4));

        for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
            ItemStack st = s.mochila.getStackInSlot(i);
            double p = puntajeArma(st);
            if (p > mejorPuntajeArma) {
                mejorPuntajeArma = p;
                mejorIdxArma = i;
            }
        }
        if (mejorIdxArma != -1) {
            ItemStack vieja = s.equipo.getStackInSlot(4);
            s.equipo.setInventorySlotContents(4, s.mochila.getStackInSlot(mejorIdxArma));
            s.mochila.setInventorySlotContents(mejorIdxArma, vieja);
        }

        if (!(s.equipo.getStackInSlot(5).getItem() instanceof ItemShield)) {
            int idxEscudo = -1;
            int mejorDur = -1;
            for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
                ItemStack st = s.mochila.getStackInSlot(i);
                if (!st.isEmpty() && st.getItem() instanceof ItemShield) {
                    int dur = st.getMaxDamage() - st.getItemDamage();
                    if (dur > mejorDur) {
                        mejorDur = dur;
                        idxEscudo = i;
                    }
                }
            }
            if (idxEscudo != -1) {
                ItemStack viejoOff = s.equipo.getStackInSlot(5);
                s.equipo.setInventorySlotContents(5, s.mochila.getStackInSlot(idxEscudo));
                s.mochila.setInventorySlotContents(idxEscudo, viejoOff);
            }
        }
        s.sincronizarEquipoVisible();
    }

    public static boolean equiparMejorArco(EntitySeguidor s) {
        if (s.equipo.getStackInSlot(4).getItem() instanceof ItemBow) return true;
        int mejorIdx = -1;
        double mejorScore = -1;
        for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
            ItemStack st = s.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemBow) {
                double sc = 10 + EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, st) * 5
                          + EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, st) * 3
                          + EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, st) * 8;
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorIdx = i;
                }
            }
        }
        if (mejorIdx != -1) {
            ItemStack vieja = s.equipo.getStackInSlot(4);
            s.equipo.setInventorySlotContents(4, s.mochila.getStackInSlot(mejorIdx));
            s.mochila.setInventorySlotContents(mejorIdx, vieja);
            s.sincronizarEquipoVisible();
            return true;
        }
        return false;
    }

    public static ItemStack encontrarFlecha(EntitySeguidor s) {
        ItemStack mano = s.equipo.getStackInSlot(4);
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, mano) > 0) {
            return new ItemStack(net.minecraft.init.Items.ARROW);
        }
        if (s.equipo.getStackInSlot(5).getItem() instanceof ItemArrow) return s.equipo.getStackInSlot(5);
        for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
            ItemStack st = s.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemArrow) return st;
        }
        return ItemStack.EMPTY;
    }

    public static void consumirFlecha(EntitySeguidor s, ItemStack arco) {
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, arco) > 0) return;
        ItemStack off = s.equipo.getStackInSlot(5);
        if (!off.isEmpty() && off.getItem() instanceof ItemArrow) {
            off.shrink(1);
            return;
        }
        for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
            ItemStack st = s.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemArrow) {
                st.shrink(1);
                return;
            }
        }
    }

    public static boolean equiparMejorPicoParaBloque(EntitySeguidor s, World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        int reqLevel = state.getBlock().getHarvestLevel(state);

        ItemStack actual = s.equipo.getStackInSlot(4);
        double mejorScore = (actual.getItem() instanceof ItemPickaxe && actual.getItem().getHarvestLevel(actual, "pickaxe", null, state) >= reqLevel)
                ? puntajeHerramienta(actual, state) : -1;
        int mejorIdx = -1;

        for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
            ItemStack st = s.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemPickaxe) {
                int lvl = st.getItem().getHarvestLevel(st, "pickaxe", null, state);
                if (lvl >= reqLevel) {
                    double sc = puntajeHerramienta(st, state);
                    if (sc > mejorScore) {
                        mejorScore = sc;
                        mejorIdx = i;
                    }
                }
            }
        }
        if (mejorIdx != -1) {
            s.equipo.setInventorySlotContents(4, s.mochila.getStackInSlot(mejorIdx));
            s.mochila.setInventorySlotContents(mejorIdx, actual);
            s.sincronizarEquipoVisible();
            return true;
        }
        return mejorScore >= 0;
    }

    public static boolean equiparMejorHacha(EntitySeguidor s) {
        ItemStack actual = s.equipo.getStackInSlot(4);
        double mejorScore = (actual.getItem() instanceof ItemAxe) ? puntajeHerramienta(actual, null) : -1;
        int mejorIdx = -1;

        for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
            ItemStack st = s.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemAxe) {
                double sc = puntajeHerramienta(st, null);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorIdx = i;
                }
            }
        }
        if (mejorIdx != -1) {
            s.equipo.setInventorySlotContents(4, s.mochila.getStackInSlot(mejorIdx));
            s.mochila.setInventorySlotContents(mejorIdx, actual);
            s.sincronizarEquipoVisible();
            return true;
        }
        return mejorScore >= 0;
    }

    public static int calcularTicksPicado(EntitySeguidor s, World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        float hardness = state.getBlockHardness(world, pos);
        if (hardness < 0) return 999999;
        if (hardness == 0) return 1;
        ItemStack tool = s.equipo.getStackInSlot(4);
        float speed = tool.isEmpty() ? 1.0F : tool.getDestroySpeed(state);
        if (speed > 1.0F) {
            int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, tool);
            if (eff > 0) speed += (eff * eff + 1);
        }
        float damage = speed / hardness / 30.0F;
        return Math.max(4, (int) Math.ceil(1.0F / damage));
    }

    public static void equiparMejorArmadura(EntitySeguidor s) {
        EntityEquipmentSlot[] slots = {EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET};
        for (int slotIdx = 0; slotIdx < 4; slotIdx++) {
            EntityEquipmentSlot slot = slots[slotIdx];
            ItemStack puesta = s.equipo.getStackInSlot(slotIdx);
            if (EnchantmentHelper.hasBindingCurse(puesta)) continue;
            double mejorScore = puntajeArmadura(puesta);
            int mejorMochila = -1;

            for (int i = 0; i < s.mochila.getSizeInventory(); i++) {
                ItemStack st = s.mochila.getStackInSlot(i);
                if (!st.isEmpty() && st.getItem() instanceof ItemArmor && !EnchantmentHelper.hasBindingCurse(st)) {
                    ItemArmor armor = (ItemArmor) st.getItem();
                    if (armor.armorType == slot) {
                        double sc = puntajeArmadura(st);
                        if (sc > mejorScore) {
                            mejorScore = sc;
                            mejorMochila = i;
                        }
                    }
                }
            }
            if (mejorMochila != -1) {
                s.equipo.setInventorySlotContents(slotIdx, s.mochila.getStackInSlot(mejorMochila));
                s.mochila.setInventorySlotContents(mejorMochila, puesta);
            }
        }
        s.sincronizarEquipoVisible();
    }

    private static double puntajeArma(ItemStack st) {
        if (st.isEmpty()) return 0;
        double base = 1.0;
        if (st.getItem() instanceof ItemSword) base = 4.0 + ((ItemSword) st.getItem()).getAttackDamage();
        else if (st.getItem() instanceof ItemAxe) base = 6.0;
        else return 0;
        base += EnchantmentHelper.getEnchantmentLevel(Enchantments.SHARPNESS, st) * 1.25;
        base += EnchantmentHelper.getEnchantmentLevel(Enchantments.FIRE_ASPECT, st) * 1.5;
        return base;
    }

    private static double puntajeHerramienta(ItemStack st, IBlockState state) {
        if (st.isEmpty()) return 0;
        float speed = state != null ? st.getDestroySpeed(state) : 6.0F;
        return speed + EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, st) * 4.0;
    }

    private static double puntajeArmadura(ItemStack st) {
        if (st.isEmpty() || !(st.getItem() instanceof ItemArmor)) return 0;
        ItemArmor a = (ItemArmor) st.getItem();
        return a.damageReduceAmount * 3.0 + a.toughness * 2.0
             + EnchantmentHelper.getEnchantmentLevel(Enchantments.PROTECTION, st) * 2.0;
    }
}
