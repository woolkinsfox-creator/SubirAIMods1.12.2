package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EquipmentScanner {

    public static boolean tienePicoEnInventario(EntitySeguidor seg) {
        if (seg.equipo.getStackInSlot(4).getItem() instanceof ItemPickaxe) return true;
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            if (seg.mochila.getStackInSlot(i).getItem() instanceof ItemPickaxe) return true;
        }
        return false;
    }

    public static boolean equiparMejorPicoParaBloque(EntitySeguidor seg, IBlockState state) {
        int mejorIdx = -1;
        float mejorVel = -1.0F;
        ItemStack actual = seg.equipo.getStackInSlot(4);
        if (actual.getItem() instanceof ItemPickaxe) {
            mejorVel = getVelocidadPico(actual, state);
        }
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (st.getItem() instanceof ItemPickaxe) {
                float vel = getVelocidadPico(st, state);
                if (vel > mejorVel) {
                    mejorVel = vel;
                    mejorIdx = i;
                }
            }
        }
        if (mejorIdx != -1) {
            ItemStack elegido = seg.mochila.getStackInSlot(mejorIdx);
            seg.mochila.setInventorySlotContents(mejorIdx, actual);
            seg.equipo.setInventorySlotContents(4, elegido);
            seg.sincronizarEquipoVisible();
            return true;
        }
        return seg.equipo.getStackInSlot(4).getItem() instanceof ItemPickaxe;
    }

    private static float getVelocidadPico(ItemStack stack, IBlockState state) {
        float vel = stack.getDestroySpeed(state);
        int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, stack);
        if (eff > 0) vel += (eff * eff + 1);
        return vel;
    }

    public static int obtenerTicksPicado(EntitySeguidor seg, World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        float hardness = state.getBlockHardness(world, pos);
        if (hardness < 0) return 40;
        ItemStack pico = seg.equipo.getStackInSlot(4);
        float speed = pico.isEmpty() ? 1.0F : getVelocidadPico(pico, state);
        int ticks = (int) Math.ceil((hardness * 30.0F) / Math.max(1.0F, speed));
        return Math.max(4, Math.min(80, ticks));
    }

    public static void equiparMejorArmaYEscudo(EntitySeguidor seg) {
        int mejorIdx = -1;
        double mejorDano = getDanoArma(seg.equipo.getStackInSlot(4));
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && (st.getItem() instanceof ItemSword || st.getItem() instanceof ItemAxe)) {
                double d = getDanoArma(st);
                if (d > mejorDano) {
                    mejorDano = d;
                    mejorIdx = i;
                }
            }
        }
        if (mejorIdx != -1) {
            ItemStack prev = seg.equipo.getStackInSlot(4);
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorIdx));
            seg.mochila.setInventorySlotContents(mejorIdx, prev);
        }
        ItemStack off = seg.equipo.getStackInSlot(5);
        if (!(off.getItem() instanceof ItemShield)) {
            for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
                ItemStack st = seg.mochila.getStackInSlot(i);
                if (st.getItem() instanceof ItemShield) {
                    seg.equipo.setInventorySlotContents(5, st);
                    seg.mochila.setInventorySlotContents(i, off);
                    break;
                }
            }
        }
        seg.sincronizarEquipoVisible();
    }

    private static double getDanoArma(ItemStack st) {
        if (st.isEmpty()) return 0.0D;
        double base = 1.0D;
        if (st.getItem() instanceof ItemSword) {
            base = 4.0D + ((ItemSword) st.getItem()).getAttackDamage();
        } else if (st.getItem() instanceof ItemAxe) {
            base = 3.0D + ((ItemTool) st.getItem()).getAttackDamage();
        }
        int sharp = EnchantmentHelper.getEnchantmentLevel(Enchantments.SHARPNESS, st);
        return base + sharp * 1.25D;
    }

    public static boolean equiparMejorArco(EntitySeguidor seg) {
        int mejorIdx = -1;
        int mejorScore = seg.equipo.getStackInSlot(4).getItem() instanceof ItemBow ? getScoreArco(seg.equipo.getStackInSlot(4)) : -1;
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (st.getItem() instanceof ItemBow) {
                int sc = getScoreArco(st);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorIdx = i;
                }
            }
        }
        if (mejorIdx != -1) {
            ItemStack prev = seg.equipo.getStackInSlot(4);
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorIdx));
            seg.mochila.setInventorySlotContents(mejorIdx, prev);
            seg.sincronizarEquipoVisible();
        }
        if (!(seg.equipo.getStackInSlot(4).getItem() instanceof ItemBow)) return false;
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, seg.equipo.getStackInSlot(4)) > 0) return true;
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            if (seg.mochila.getStackInSlot(i).getItem() instanceof ItemArrow) return true;
        }
        return false;
    }

    private static int getScoreArco(ItemStack st) {
        return 10 + EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, st) * 5
                  + EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, st) * 20;
    }

    public static boolean consumirFlecha(EntitySeguidor seg, ItemStack arco) {
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, arco) > 0) return true;
        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (st.getItem() instanceof ItemArrow) {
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
        if (power > 0) arrow.setDamage(arrow.getDamage() + power * 0.5D + 0.5D);
        int punch = EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, arco);
        if (punch > 0) arrow.setKnockbackStrength(punch);
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, arco) > 0) arrow.setFire(100);
        return arrow;
    }

    public static void equiparMejorArmadura(EntitySeguidor seg) {
        EntityEquipmentSlot[] slots = new EntityEquipmentSlot[] {
            EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
        };
        for (int s = 0; s < 4; s++) {
            ItemStack eq = seg.equipo.getStackInSlot(s);
            if (EnchantmentHelper.hasBindingCurse(eq)) continue;
            int mejorIdx = -1;
            int mejorVal = getValorArmadura(eq);
            for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
                ItemStack st = seg.mochila.getStackInSlot(i);
                if (st.getItem() instanceof ItemArmor && ((ItemArmor) st.getItem()).armorType == slots[s]) {
                    if (EnchantmentHelper.hasBindingCurse(st)) continue;
                    int val = getValorArmadura(st);
                    if (val > mejorVal) {
                        mejorVal = val;
                        mejorIdx = i;
                    }
                }
            }
            if (mejorIdx != -1) {
                seg.equipo.setInventorySlotContents(s, seg.mochila.getStackInSlot(mejorIdx));
                seg.mochila.setInventorySlotContents(mejorIdx, eq);
            }
        }
        seg.sincronizarEquipoVisible();
    }

    private static int getValorArmadura(ItemStack st) {
        if (!(st.getItem() instanceof ItemArmor)) return 0;
        ItemArmor arm = (ItemArmor) st.getItem();
        return arm.damageReduceAmount * 10 + arm.toughness * 5
               + EnchantmentHelper.getEnchantmentLevel(Enchantments.PROTECTION, st) * 4;
    }

    public static int prioridadOrden(ItemStack st) {
        if (st.isEmpty()) return 99;
        Item it = st.getItem();
        if (it instanceof ItemSword || it instanceof ItemBow || it instanceof ItemShield) return 1;
        if (it instanceof ItemPickaxe || it instanceof ItemAxe || it instanceof ItemSpade) return 2;
        if (it instanceof ItemArmor) return 3;
        if (it instanceof ItemFood) return 4;
        return 5;
    }
}
