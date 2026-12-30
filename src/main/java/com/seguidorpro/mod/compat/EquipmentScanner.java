package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Collection;

public class EquipmentScanner {

    public static boolean tienePicoEnInventario(EntitySeguidor seg) {
        if (seg.equipo.getStackInSlot(4).getItem() instanceof ItemPickaxe) return true;
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            if (seg.mochila.getStackInSlot(i).getItem() instanceof ItemPickaxe) return true;
        }
        return false;
    }

    public static boolean equiparMejorPicoParaBloque(EntitySeguidor seg, IBlockState state) {
        UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(seg);
        ItemStack actual = seg.equipo.getStackInSlot(4);
        double mejorScore = (actual.getItem() instanceof ItemPickaxe) ? evaluarHerramienta(actual, state) : -1.0D;
        int mejorSlot = -1;

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemPickaxe) {
                double sc = evaluarHerramienta(st, state);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorSlot = i;
                }
            }
        }

        if (mejorSlot != -1) {
            ItemStack elegido = seg.mochila.getStackInSlot(mejorSlot);
            seg.mochila.setInventorySlotContents(mejorSlot, actual);
            seg.equipo.setInventorySlotContents(4, elegido);
            seg.sincronizarEquipoVisible();
            return true;
        }
        return seg.equipo.getStackInSlot(4).getItem() instanceof ItemPickaxe;
    }

    public static boolean equiparMejorHacha(EntitySeguidor seg) {
        UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(seg);
        ItemStack actual = seg.equipo.getStackInSlot(4);
        double mejorScore = (actual.getItem() instanceof ItemAxe) ? evaluarHerramienta(actual, null) : -1.0D;
        int mejorSlot = -1;

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemAxe) {
                double sc = evaluarHerramienta(st, null);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorSlot = i;
                }
            }
        }

        if (mejorSlot != -1) {
            ItemStack elegido = seg.mochila.getStackInSlot(mejorSlot);
            seg.mochila.setInventorySlotContents(mejorSlot, actual);
            seg.equipo.setInventorySlotContents(4, elegido);
            seg.sincronizarEquipoVisible();
            return true;
        }
        return seg.equipo.getStackInSlot(4).getItem() instanceof ItemAxe;
    }

    private static double evaluarHerramienta(ItemStack stack, IBlockState state) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemTool)) return -1.0D;
        ItemTool tool = (ItemTool) stack.getItem();
        double sc = 10.0D;
        if (state != null) {
            int req = state.getBlock().getHarvestLevel(state);
            int nivel = tool.getHarvestLevel(stack, "pickaxe", null, state);
            if (nivel < req) sc -= 50.0D;
            sc += stack.getDestroySpeed(state);
        }
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, stack) * 3.0D;
        return sc;
    }

    public static int obtenerTicksPicado(EntitySeguidor seg, World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        float dureza = state.getBlockHardness(world, pos);
        if (dureza < 0) return 40;
        ItemStack pico = seg.equipo.getStackInSlot(4);
        float vel = pico.isEmpty() ? 1.0F : pico.getDestroySpeed(state);
        int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, pico);
        if (eff > 0 && vel > 1.0F) vel += (eff * eff + 1);
        float progresoPorTick = vel / dureza / 30.0F;
        if (progresoPorTick <= 0) return 40;
        int ticks = (int) Math.ceil(1.0F / progresoPorTick);
        return Math.max(4, Math.min(120, ticks));
    }

    private static double evaluarArma(ItemStack stack) {
        if (stack.isEmpty()) return -1.0D;
        double base = 1.0D;
        if (stack.getItem() instanceof ItemSword) {
            base = 4.0D + ((ItemSword) stack.getItem()).getAttackDamage();
        } else {
            Collection<AttributeModifier> mods = stack.getAttributeModifiers(EntityEquipmentSlot.MAINHAND)
                    .get(SharedMonsterAttributes.ATTACK_DAMAGE.getName());
            for (AttributeModifier mod : mods) base += mod.getAmount();
        }
        base += EnchantmentHelper.getEnchantmentLevel(Enchantments.SHARPNESS, stack) * 1.5D;
        base += EnchantmentHelper.getEnchantmentLevel(Enchantments.FIRE_ASPECT, stack) * 1.0D;
        return base;
    }

    public static void equiparMejorArmaYEscudo(EntitySeguidor seg) {
        UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(seg);
        ItemStack mano = seg.equipo.getStackInSlot(4);
        double mejorArma = (mano.getItem() instanceof ItemBow) ? -1.0D : evaluarArma(mano);
        int mejorSlotArma = -1;

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && !(st.getItem() instanceof ItemBow) && !(st.getItem() instanceof ItemShield)) {
                double d = evaluarArma(st);
                if (d > mejorArma) {
                    mejorArma = d;
                    mejorSlotArma = i;
                }
            }
        }
        if (mejorSlotArma != -1) {
            ItemStack elegida = seg.mochila.getStackInSlot(mejorSlotArma);
            seg.mochila.setInventorySlotContents(mejorSlotArma, mano);
            seg.equipo.setInventorySlotContents(4, elegida);
        }

        ItemStack offhand = seg.equipo.getStackInSlot(5);
        if (!(offhand.getItem() instanceof ItemShield)) {
            for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
                ItemStack st = seg.mochila.getStackInSlot(i);
                if (!st.isEmpty() && st.getItem() instanceof ItemShield) {
                    seg.mochila.setInventorySlotContents(i, offhand);
                    seg.equipo.setInventorySlotContents(5, st);
                    break;
                }
            }
        }
        seg.sincronizarEquipoVisible();
    }

    public static void equiparMejorArmadura(EntitySeguidor seg) {
        EntityEquipmentSlot[] slots = {
                EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST,
                EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
        };
        for (int idx = 0; idx < 4; idx++) {
            ItemStack actual = seg.equipo.getStackInSlot(idx);
            if (!actual.isEmpty() && EnchantmentHelper.hasBindingCurse(actual)) continue;

            double mejorScore = evaluarArmadura(actual);
            int mejorMochilaSlot = -1;

            for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
                ItemStack st = seg.mochila.getStackInSlot(i);
                if (st.isEmpty() || !(st.getItem() instanceof ItemArmor)) continue;
                if (EnchantmentHelper.hasBindingCurse(st)) continue;
                ItemArmor arm = (ItemArmor) st.getItem();
                if (arm.armorType == slots[idx]) {
                    double sc = evaluarArmadura(st);
                    if (sc > mejorScore) {
                        mejorScore = sc;
                        mejorMochilaSlot = i;
                    }
                }
            }
            if (mejorMochilaSlot != -1) {
                seg.equipo.setInventorySlotContents(idx, seg.mochila.getStackInSlot(mejorMochilaSlot));
                seg.mochila.setInventorySlotContents(mejorMochilaSlot, actual);
            }
        }
        seg.sincronizarEquipoVisible();
    }

    private static double evaluarArmadura(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemArmor)) return -1.0D;
        ItemArmor arm = (ItemArmor) stack.getItem();
        double score = arm.damageReduceAmount * 2.0D + arm.toughness;
        score += EnchantmentHelper.getEnchantmentLevel(Enchantments.PROTECTION, stack) * 1.5D;
        score += EnchantmentHelper.getEnchantmentLevel(Enchantments.PROJECTILE_PROTECTION, stack) * 0.8D;
        score += EnchantmentHelper.getEnchantmentLevel(Enchantments.BLAST_PROTECTION, stack) * 0.8D;
        return score;
    }

    public static boolean equiparMejorArco(EntitySeguidor seg) {
        UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(seg);
        ItemStack actual = seg.equipo.getStackInSlot(4);
        double mejorScore = (actual.getItem() instanceof ItemBow) ? evaluarArco(actual) : -1.0D;
        int mejorSlot = -1;

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemBow) {
                double sc = evaluarArco(st);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorSlot = i;
                }
            }
        }
        if (mejorSlot != -1) {
            ItemStack prev = seg.equipo.getStackInSlot(4);
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorSlot));
            seg.mochila.setInventorySlotContents(mejorSlot, prev);
            seg.sincronizarEquipoVisible();
            return true;
        }
        return seg.equipo.getStackInSlot(4).getItem() instanceof ItemBow;
    }

    private static double evaluarArco(ItemStack st) {
        double sc = 10.0D;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, st) * 3.0D;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, st) * 10.0D;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, st) * 2.0D;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, st) * 1.5D;
        return sc;
    }

    public static boolean tieneFlechasDisponibles(EntitySeguidor seg) {
        ItemStack arco = seg.equipo.getStackInSlot(4);
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, arco) > 0) return true;
        if (seg.equipo.getStackInSlot(5).getItem() instanceof ItemArrow) return true;
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            if (seg.mochila.getStackInSlot(i).getItem() instanceof ItemArrow) return true;
        }
        return false;
    }

    public static boolean consumirUnaFlecha(EntitySeguidor seg, ItemStack arco) {
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, arco) > 0) return true;
        ItemStack off = seg.equipo.getStackInSlot(5);
        if (!off.isEmpty() && off.getItem() instanceof ItemArrow) {
            off.shrink(1);
            if (off.isEmpty()) seg.equipo.setInventorySlotContents(5, ItemStack.EMPTY);
            return true;
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemArrow) {
                st.shrink(1);
                if (st.isEmpty()) seg.mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                return true;
            }
        }
        return false;
    }

    public static EntityArrow crearFlechaEncantada(World world, EntityLivingBase tirador, ItemStack arco) {
        EntityTippedArrow arrow = new EntityTippedArrow(world, tirador);
        int power = EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, arco);
        if (power > 0) arrow.setDamage(arrow.getDamage() + (double) power * 0.5D + 0.5D);
        int punch = EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, arco);
        if (punch > 0) arrow.setKnockbackStrength(punch);
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, arco) > 0) arrow.setFire(100);
        return arrow;
    }

    public static int prioridadOrden(ItemStack st) {
        if (st.isEmpty()) return 99;
        Item it = st.getItem();
        if (UsefulBackpacksScanner.esMochilaUseful(st)) return 1;
        if (it instanceof ItemSword || it instanceof ItemBow || it instanceof ItemShield) return 2;
        if (it instanceof ItemPickaxe || it instanceof ItemAxe || it instanceof ItemSpade) return 3;
        if (it instanceof ItemArmor) return 4;
        if (it instanceof ItemFood) return 5;
        return 6;
    }
}
