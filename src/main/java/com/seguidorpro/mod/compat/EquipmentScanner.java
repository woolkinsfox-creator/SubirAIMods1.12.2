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
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Collection;

public class EquipmentScanner {

    public static void equiparMejorArmaYEscudo(EntitySeguidor seguidor) {
        UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(seguidor);
        int mejorSlot = -1;
        double mejorDano = evaluarDanoArma(seguidor.equipo.getStackInSlot(4));

        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            if (st.isEmpty()) continue;
            if (st.getItem() instanceof ItemSword || st.getItem() instanceof ItemAxe) {
                double d = evaluarDanoArma(st);
                if (d > mejorDano) {
                    mejorDano = d;
                    mejorSlot = i;
                }
            }
        }
        if (mejorSlot != -1) {
            ItemStack actual = seguidor.equipo.getStackInSlot(4);
            seguidor.equipo.setInventorySlotContents(4, seguidor.mochila.getStackInSlot(mejorSlot));
            seguidor.mochila.setInventorySlotContents(mejorSlot, actual);
        }

        ItemStack offhand = seguidor.equipo.getStackInSlot(5);
        if (!(offhand.getItem() instanceof ItemShield)) {
            for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
                ItemStack st = seguidor.mochila.getStackInSlot(i);
                if (!st.isEmpty() && st.getItem() instanceof ItemShield) {
                    seguidor.equipo.setInventorySlotContents(5, st);
                    seguidor.mochila.setInventorySlotContents(i, offhand);
                    break;
                }
            }
        }
        seguidor.sincronizarEquipoVisible();
    }

    private static double evaluarDanoArma(ItemStack stack) {
        if (stack.isEmpty()) return 0.0D;
        double base = 1.0D;
        if (stack.getItem() instanceof ItemSword) {
            base += ((ItemSword) stack.getItem()).getAttackDamage();
        } else if (stack.getItem() instanceof ItemTool) {
            Collection<AttributeModifier> mods = stack.getAttributeModifiers(EntityEquipmentSlot.MAINHAND).get(SharedMonsterAttributes.ATTACK_DAMAGE.getName());
            for (AttributeModifier mod : mods) {
                base += mod.getAmount();
            }
        } else {
            return 0.0D;
        }
        base += EnchantmentHelper.getEnchantmentLevel(Enchantments.SHARPNESS, stack) * 1.25D;
        base += EnchantmentHelper.getEnchantmentLevel(Enchantments.FIRE_ASPECT, stack) * 1.5D;
        return base;
    }

    public static void equiparMejorArmadura(EntitySeguidor seguidor) {
        EntityEquipmentSlot[] slots = new EntityEquipmentSlot[]{
                EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
        };
        for (int idx = 0; idx < 4; idx++) {
            ItemStack actual = seguidor.equipo.getStackInSlot(idx);
            if (!actual.isEmpty() && EnchantmentHelper.hasBindingCurse(actual)) continue;

            double mejorScore = evaluarArmadura(actual);
            int mejorMochilaSlot = -1;

            for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
                ItemStack st = seguidor.mochila.getStackInSlot(i);
                if (st.isEmpty() || !(st.getItem() instanceof ItemArmor)) continue;
                if (EnchantmentHelper.hasBindingCurse(st)) continue;
                ItemArmor arm = (ItemArmor) st.getItem();
                if (arm.armorType != slots[idx]) continue;
                double sc = evaluarArmadura(st);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorMochilaSlot = i;
                }
            }

            if (mejorMochilaSlot != -1) {
                seguidor.equipo.setInventorySlotContents(idx, seguidor.mochila.getStackInSlot(mejorMochilaSlot));
                seguidor.mochila.setInventorySlotContents(mejorMochilaSlot, actual);
            }
        }
        seguidor.sincronizarEquipoVisible();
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

    public static boolean equiparMejorArco(EntitySeguidor seguidor) {
        UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(seguidor);
        ItemStack mano = seguidor.equipo.getStackInSlot(4);
        double mejorScore = (mano.getItem() instanceof ItemBow) ? evaluarArco(mano) : -1.0D;
        int mejorSlot = -1;

        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemBow) {
                double sc = evaluarArco(st);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorSlot = i;
                }
            }
        }
        if (mejorSlot != -1) {
            seguidor.equipo.setInventorySlotContents(4, seguidor.mochila.getStackInSlot(mejorSlot));
            seguidor.mochila.setInventorySlotContents(mejorSlot, mano);
            seguidor.sincronizarEquipoVisible();
            return true;
        }
        return seguidor.equipo.getStackInSlot(4).getItem() instanceof ItemBow;
    }

    private static double evaluarArco(ItemStack stack) {
        double sc = 10.0D;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, stack) * 3.0D;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, stack) * 2.0D;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, stack) * 4.0D;
        return sc;
    }

    public static boolean tieneFlechasDisponibles(EntitySeguidor seguidor) {
        ItemStack arco = seguidor.equipo.getStackInSlot(4);
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, arco) > 0) return true;
        if (seguidor.equipo.getStackInSlot(5).getItem() instanceof ItemArrow) return true;
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            if (seguidor.mochila.getStackInSlot(i).getItem() instanceof ItemArrow) return true;
        }
        return false;
    }

    public static boolean consumirFlecha(EntitySeguidor seguidor, ItemStack arco) {
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, arco) > 0) return true;
        ItemStack off = seguidor.equipo.getStackInSlot(5);
        if (off.getItem() instanceof ItemArrow) {
            off.shrink(1);
            return true;
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            if (st.getItem() instanceof ItemArrow) {
                st.shrink(1);
                if (st.isEmpty()) seguidor.mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                return true;
            }
        }
        return false;
    }

    public static EntityArrow crearFlechaEncantada(World world, EntityLivingBase tirador, ItemStack arco) {
        EntityTippedArrow arrow = new EntityTippedArrow(world, tirador);
        int power = EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, arco);
        if (power > 0) {
            arrow.setDamage(arrow.getDamage() + (double) power * 0.5D + 0.5D);
        }
        int punch = EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, arco);
        if (punch > 0) {
            arrow.setKnockbackStrength(punch);
        }
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, arco) > 0) {
            arrow.setFire(100);
        }
        return arrow;
    }

    public static boolean tienePicoEnInventario(EntitySeguidor seguidor) {
        if (seguidor.equipo.getStackInSlot(4).getItem() instanceof ItemPickaxe) return true;
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            if (seguidor.mochila.getStackInSlot(i).getItem() instanceof ItemPickaxe) return true;
        }
        return false;
    }

    public static boolean equiparMejorPicoParaBloque(EntitySeguidor seguidor, IBlockState state) {
        UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(seguidor);
        ItemStack mano = seguidor.equipo.getStackInSlot(4);
        double mejorScore = (mano.getItem() instanceof ItemPickaxe) ? evaluarHerramienta(mano, state) : -1.0D;
        int mejorSlot = -1;

        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemPickaxe) {
                double sc = evaluarHerramienta(st, state);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorSlot = i;
                }
            }
        }
        if (mejorSlot != -1) {
            seguidor.equipo.setInventorySlotContents(4, seguidor.mochila.getStackInSlot(mejorSlot));
            seguidor.mochila.setInventorySlotContents(mejorSlot, mano);
            seguidor.sincronizarEquipoVisible();
            return true;
        }
        return seguidor.equipo.getStackInSlot(4).getItem() instanceof ItemPickaxe;
    }

    public static boolean equiparMejorHacha(EntitySeguidor seguidor) {
        UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(seguidor);
        ItemStack mano = seguidor.equipo.getStackInSlot(4);
        double mejorScore = (mano.getItem() instanceof ItemAxe) ? evaluarHerramienta(mano, null) : -1.0D;
        int mejorSlot = -1;

        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemAxe) {
                double sc = evaluarHerramienta(st, null);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorSlot = i;
                }
            }
        }
        if (mejorSlot != -1) {
            seguidor.equipo.setInventorySlotContents(4, seguidor.mochila.getStackInSlot(mejorSlot));
            seguidor.mochila.setInventorySlotContents(mejorSlot, mano);
            seguidor.sincronizarEquipoVisible();
            return true;
        }
        return seguidor.equipo.getStackInSlot(4).getItem() instanceof ItemAxe;
    }

    private static double evaluarHerramienta(ItemStack stack, IBlockState state) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemTool)) return -1.0D;
        ItemTool tool = (ItemTool) stack.getItem();
        double sc = 10.0D;
        if (state != null) {
            int req = state.getBlock().getHarvestLevel(state);
            int nivel = tool.getHarvestLevel(stack, "pickaxe", null, state);
            if (nivel >= req) sc += 50.0D;
            sc += stack.getDestroySpeed(state) * 2.0D;
        }
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, stack) * 3.0D;
        return sc;
    }

    public static int obtenerTicksPicado(EntitySeguidor seguidor, World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        float dureza = state.getBlockHardness(world, pos);
        if (dureza <= 0.0F) return 5;
        ItemStack herramienta = seguidor.equipo.getStackInSlot(4);
        float velocidad = herramienta.isEmpty() ? 1.0F : herramienta.getDestroySpeed(state);
        int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, herramienta);
        if (eff > 0 && velocidad > 1.0F) {
            velocidad += (eff * eff + 1);
        }
        float progresoPorTick = velocidad / dureza / 30.0F;
        if (progresoPorTick <= 0.005F) return 80;
        int ticks = (int) Math.ceil(1.0F / progresoPorTick);
        return Math.max(6, Math.min(100, ticks));
    }

    public static int prioridadOrden(ItemStack stack) {
        if (stack.isEmpty()) return 99;
        if (UsefulBackpacksScanner.esMochilaUseful(stack)) return 1;
        Item it = stack.getItem();
        if (it instanceof ItemSword || it instanceof ItemBow || it instanceof ItemShield) return 2;
        if (it instanceof ItemTool) return 3;
        if (it instanceof ItemArmor) return 4;
        if (it instanceof ItemFood) return 5;
        if (it == Items.ARROW || it == Items.BONE) return 6;
        return 7;
    }
}
