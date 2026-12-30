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

    public static void equiparMejorArmaYEscudo(EntitySeguidor seguidor) {
        if (seguidor == null) return;
        UsefulBackpacksScanner.extraerHerramientaDeMochilas(seguidor, ItemSword.class);
        UsefulBackpacksScanner.extraerHerramientaDeMochilas(seguidor, ItemShield.class);

        int mejorSlotArma = -1;
        double mejorScoreArma = evaluarArma(seguidor.equipo.getStackInSlot(4));

        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            double score = evaluarArma(st);
            if (score > mejorScoreArma) {
                mejorScoreArma = score;
                mejorSlotArma = i;
            }
        }

        if (mejorSlotArma != -1) {
            ItemStack actual = seguidor.equipo.getStackInSlot(4);
            seguidor.equipo.setInventorySlotContents(4, seguidor.mochila.getStackInSlot(mejorSlotArma));
            seguidor.mochila.setInventorySlotContents(mejorSlotArma, actual);
            seguidor.sincronizarEquipoVisible();
        }

        int mejorSlotEscudo = -1;
        int mejorDurabilidad = evaluarEscudo(seguidor.equipo.getStackInSlot(5));
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            int dur = evaluarEscudo(st);
            if (dur > mejorDurabilidad) {
                mejorDurabilidad = dur;
                mejorSlotEscudo = i;
            }
        }
        if (mejorSlotEscudo != -1) {
            ItemStack actualOff = seguidor.equipo.getStackInSlot(5);
            seguidor.equipo.setInventorySlotContents(5, seguidor.mochila.getStackInSlot(mejorSlotEscudo));
            seguidor.mochila.setInventorySlotContents(mejorSlotEscudo, actualOff);
            seguidor.sincronizarEquipoVisible();
        }
    }

    public static void equiparMejorArmadura(EntitySeguidor seguidor) {
        if (seguidor == null) return;
        EntityEquipmentSlot[] slots = new EntityEquipmentSlot[]{
                EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST,
                EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
        };
        for (int idx = 0; idx < slots.length; idx++) {
            EntityEquipmentSlot slot = slots[idx];
            ItemStack equipada = seguidor.equipo.getStackInSlot(idx);
            if (!equipada.isEmpty() && EnchantmentHelper.hasBindingCurse(equipada)) continue;

            double mejorScore = evaluarArmadura(equipada, slot);
            int mejorSlot = -1;

            for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
                ItemStack cand = seguidor.mochila.getStackInSlot(i);
                if (cand.isEmpty() || EnchantmentHelper.hasBindingCurse(cand)) continue;
                double sc = evaluarArmadura(cand, slot);
                if (sc > mejorScore) {
                    mejorScore = sc;
                    mejorSlot = i;
                }
            }

            if (mejorSlot != -1) {
                seguidor.equipo.setInventorySlotContents(idx, seguidor.mochila.getStackInSlot(mejorSlot));
                seguidor.mochila.setInventorySlotContents(mejorSlot, equipada);
                seguidor.sincronizarEquipoVisible();
            }
        }
    }

    public static boolean equiparMejorArco(EntitySeguidor seguidor) {
        if (seguidor == null) return false;
        UsefulBackpacksScanner.extraerHerramientaDeMochilas(seguidor, ItemBow.class);

        int mejorSlot = -1;
        double mejorScore = evaluarArco(seguidor.equipo.getStackInSlot(4));

        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            double sc = evaluarArco(st);
            if (sc > mejorScore) {
                mejorScore = sc;
                mejorSlot = i;
            }
        }

        if (mejorSlot != -1) {
            ItemStack actual = seguidor.equipo.getStackInSlot(4);
            seguidor.equipo.setInventorySlotContents(4, seguidor.mochila.getStackInSlot(mejorSlot));
            seguidor.mochila.setInventorySlotContents(mejorSlot, actual);
            seguidor.sincronizarEquipoVisible();
        }
        return seguidor.equipo.getStackInSlot(4).getItem() instanceof ItemBow;
    }

    public static boolean tieneFlechas(EntitySeguidor seguidor, ItemStack arco) {
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, arco) > 0) return true;
        if (seguidor.equipo.getStackInSlot(5).getItem() instanceof ItemArrow) return true;
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            if (seguidor.mochila.getStackInSlot(i).getItem() instanceof ItemArrow) return true;
        }
        return false;
    }

    public static ItemStack crearFlechaEncantada(World world, EntitySeguidor seguidor, ItemStack arco) {
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, arco) > 0) {
            return new ItemStack(Items.ARROW);
        }
        ItemStack off = seguidor.equipo.getStackInSlot(5);
        if (off.getItem() instanceof ItemArrow) {
            ItemStack res = off.splitStack(1);
            if (off.isEmpty()) seguidor.equipo.setInventorySlotContents(5, ItemStack.EMPTY);
            return res;
        }
        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            if (st.getItem() instanceof ItemArrow) {
                ItemStack res = st.splitStack(1);
                if (st.isEmpty()) seguidor.mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                return res;
            }
        }
        return new ItemStack(Items.ARROW);
    }

    public static void consumirFlecha(EntitySeguidor seguidor, ItemStack arco) {
        crearFlechaEncantada(seguidor.world, seguidor, arco);
    }

    public static boolean equiparMejorPicoParaBloque(EntitySeguidor seguidor, IBlockState state) {
        if (seguidor == null) return false;
        UsefulBackpacksScanner.extraerHerramientaDeMochilas(seguidor, ItemPickaxe.class);

        int reqLevel = state != null ? state.getBlock().getHarvestLevel(state) : 0;
        int mejorSlot = -1;
        double mejorScore = evaluarHerramientaMineria(seguidor.equipo.getStackInSlot(4), ItemPickaxe.class, reqLevel, state);

        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            double sc = evaluarHerramientaMineria(st, ItemPickaxe.class, reqLevel, state);
            if (sc > mejorScore) {
                mejorScore = sc;
                mejorSlot = i;
            }
        }

        if (mejorSlot != -1) {
            ItemStack actual = seguidor.equipo.getStackInSlot(4);
            seguidor.equipo.setInventorySlotContents(4, seguidor.mochila.getStackInSlot(mejorSlot));
            seguidor.mochila.setInventorySlotContents(mejorSlot, actual);
            seguidor.sincronizarEquipoVisible();
        }

        ItemStack mano = seguidor.equipo.getStackInSlot(4);
        return !mano.isEmpty() && mano.getItem() instanceof ItemPickaxe;
    }

    public static boolean equiparMejorHacha(EntitySeguidor seguidor) {
        if (seguidor == null) return false;
        UsefulBackpacksScanner.extraerHerramientaDeMochilas(seguidor, ItemAxe.class);

        int mejorSlot = -1;
        double mejorScore = evaluarHerramientaMineria(seguidor.equipo.getStackInSlot(4), ItemAxe.class, 0, null);

        for (int i = 0; i < seguidor.mochila.getSizeInventory(); i++) {
            ItemStack st = seguidor.mochila.getStackInSlot(i);
            double sc = evaluarHerramientaMineria(st, ItemAxe.class, 0, null);
            if (sc > mejorScore) {
                mejorScore = sc;
                mejorSlot = i;
            }
        }

        if (mejorSlot != -1) {
            ItemStack actual = seguidor.equipo.getStackInSlot(4);
            seguidor.equipo.setInventorySlotContents(4, seguidor.mochila.getStackInSlot(mejorSlot));
            seguidor.mochila.setInventorySlotContents(mejorSlot, actual);
            seguidor.sincronizarEquipoVisible();
        }

        ItemStack mano = seguidor.equipo.getStackInSlot(4);
        return !mano.isEmpty() && mano.getItem() instanceof ItemAxe;
    }

    public static int obtenerTicksPicado(EntitySeguidor seguidor, World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        float hardness = state.getBlockHardness(world, pos);
        if (hardness < 0.0F) return 999999;
        if (hardness == 0.0F) return 2;

        ItemStack tool = seguidor.equipo.getStackInSlot(4);
        float speed = 1.0F;
        if (!tool.isEmpty()) {
            speed = tool.getDestroySpeed(state);
            if (speed > 1.0F) {
                int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, tool);
                if (eff > 0) speed += (eff * eff + 1);
            }
        }
        int ticks = (int) Math.ceil((hardness * 30.0F) / Math.max(1.0F, speed));
        return Math.max(4, Math.min(ticks, 120));
    }

    public static int prioridadOrden(ItemStack stack) {
        if (stack.isEmpty()) return 99;
        Item item = stack.getItem();
        if (UsefulBackpacksScanner.esMochila(stack)) return 1;
        if (item instanceof ItemSword || item instanceof ItemBow || item instanceof ItemShield) return 2;
        if (item instanceof ItemPickaxe || item instanceof ItemAxe || item instanceof ItemSpade) return 3;
        if (item instanceof ItemArmor) return 4;
        if (item instanceof ItemFood) return 5;
        return 6;
    }

    private static double evaluarArma(ItemStack st) {
        if (st.isEmpty()) return 0.0D;
        Item item = st.getItem();
        if (!(item instanceof ItemSword) && !(item instanceof ItemAxe)) return 0.0D;
        double dmg = 1.0D;
        Collection<AttributeModifier> mods = st.getAttributeModifiers(EntityEquipmentSlot.MAINHAND)
                .get(SharedMonsterAttributes.ATTACK_DAMAGE.getName());
        for (AttributeModifier m : mods) dmg += m.getAmount();
        if (item instanceof ItemAxe) dmg -= 0.5D;
        dmg += EnchantmentHelper.getEnchantmentLevel(Enchantments.SHARPNESS, st) * 1.25D;
        return dmg;
    }

    private static int evaluarEscudo(ItemStack st) {
        if (st.isEmpty() || !(st.getItem() instanceof ItemShield)) return 0;
        return Math.max(1, st.getMaxDamage() - st.getItemDamage());
    }

    private static double evaluarArmadura(ItemStack st, EntityEquipmentSlot slot) {
        if (st.isEmpty() || !(st.getItem() instanceof ItemArmor)) return 0.0D;
        ItemArmor armor = (ItemArmor) st.getItem();
        if (armor.armorType != slot) return 0.0D;
        double score = armor.damageReduceAmount * 10.0D + armor.toughness * 2.0D;
        score += EnchantmentHelper.getEnchantmentLevel(Enchantments.PROTECTION, st) * 3.0D;
        return score;
    }

    private static double evaluarArco(ItemStack st) {
        if (st.isEmpty() || !(st.getItem() instanceof ItemBow)) return 0.0D;
        double sc = 10.0D;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, st) * 4.0D;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, st) * 3.0D;
        sc += EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, st) * 5.0D;
        return sc;
    }

    private static double evaluarHerramientaMineria(ItemStack st, Class<?> clase, int reqLevel, IBlockState state) {
        if (st.isEmpty() || !clase.isInstance(st.getItem())) return 0.0D;
        ItemTool tool = (ItemTool) st.getItem();
        int level = tool.getHarvestLevel(st, clase == ItemPickaxe.class ? "pickaxe" : "axe", null, state);
        double bonusNivel = (level >= reqLevel) ? 100.0D + level * 10.0D : level * 5.0D;
        double speed = state != null ? st.getDestroySpeed(state) : 5.0D;
        speed += EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, st) * 3.0D;
        return bonusNivel + speed;
    }
}
