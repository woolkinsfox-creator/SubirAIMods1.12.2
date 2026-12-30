package com.seguidorpro.mod.compat;

import com.google.common.collect.Multimap;
import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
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
        return UsefulBackpacksScanner.tieneItemEnMochilas(seg, ItemArrow.class);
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
        return UsefulBackpacksScanner.extraerUnItemPorClase(seg, ItemArrow.class);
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

        if (mejorSlot < 0) {
            ItemStack deBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer() {
                @Override
                public double score(ItemStack st) {
                    return (st.getItem() instanceof ItemBow) ? obtenerPuntajeArco(st) : -1.0D;
                }
            }, mejorPuntaje);
            if (!deBp.isEmpty()) {
                seg.equipo.setInventorySlotContents(4, deBp);
                if (!actual.isEmpty()) seg.guardarEnMochila(actual);
                seg.sincronizarEquipoVisible();
                return true;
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

        final double minDanoBp = mejorDano;
        ItemStack armaBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer() {
            @Override
            public double score(ItemStack st) {
                if (st.getItem() instanceof ItemShield || st.getItem() instanceof ItemBow) return -1.0D;
                return obtenerDanoArma(st);
            }
        }, minDanoBp);

        if (!armaBp.isEmpty()) {
            seg.equipo.setInventorySlotContents(4, armaBp);
            if (!manoActual.isEmpty()) seg.guardarEnMochila(manoActual);
        } else if (mejorSlotArma >= 0) {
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
            } else {
                ItemStack escudoBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer() {
                    @Override
                    public double score(ItemStack st) {
                        return (st.getItem() instanceof ItemShield) ? (st.getMaxDamage() - st.getItemDamage() + 1) : -1.0D;
                    }
                }, 0.0D);
                if (!escudoBp.isEmpty()) {
                    seg.equipo.setInventorySlotContents(5, escudoBp);
                    if (!offHand.isEmpty()) seg.guardarEnMochila(offHand);
                }
            }
        }
        seg.sincronizarEquipoVisible();
    }

    public static boolean equiparMejorPicoParaBloque(EntitySeguidor seg, World world, BlockPos pos) {
        IBlockState state = (world != null && pos != null) ? world.getBlockState(pos) : Blocks.STONE.getDefaultState();
        int nivelRequerido = state.getBlock().getHarvestLevel(state);

        ItemStack manoActual = seg.equipo.getStackInSlot(4);
        double mejorPuntaje = esPicoAdecuado(manoActual, state, nivelRequerido) ? obtenerPuntajePicoBloque(manoActual, state) : -1.0D;
        int mejorSlot = -1;

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (esPicoAdecuado(st, state, nivelRequerido)) {
                double p = obtenerPuntajePicoBloque(st, state);
                if (p > mejorPuntaje) {
                    mejorPuntaje = p;
                    mejorSlot = i;
                }
            }
        }

        final IBlockState stFinal = state;
        final int nivFinal = nivelRequerido;
        ItemStack picoBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer() {
            @Override
            public double score(ItemStack st) {
                return esPicoAdecuado(st, stFinal, nivFinal) ? obtenerPuntajePicoBloque(st, stFinal) : -1.0D;
            }
        }, mejorPuntaje);

        if (!picoBp.isEmpty()) {
            seg.equipo.setInventorySlotContents(4, picoBp);
            if (!manoActual.isEmpty()) seg.guardarEnMochila(manoActual);
            seg.sincronizarEquipoVisible();
            return true;
        }

        if (mejorSlot >= 0) {
            seg.equipo.setInventorySlotContents(4, seg.mochila.getStackInSlot(mejorSlot));
            seg.mochila.setInventorySlotContents(mejorSlot, manoActual);
            seg.sincronizarEquipoVisible();
            return true;
        }
        return mejorPuntaje > 0.0D;
    }

    public static boolean esPicoAdecuado(ItemStack st, IBlockState state, int nivelRequerido) {
        if (st.isEmpty()) return false;
        Item it = st.getItem();
        boolean esPico = it instanceof ItemPickaxe || it.getToolClasses(st).contains("pickaxe");
        if (!esPico) return false;
        int nivelPico = it.getHarvestLevel(st, "pickaxe", null, state);
        return nivelPico >= nivelRequerido;
    }

    private static double obtenerPuntajePicoBloque(ItemStack st, IBlockState state) {
        float vel = st.getDestroySpeed(state);
        int harvest = st.getItem().getHarvestLevel(st, "pickaxe", null, state);
        int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, st);
        return vel + (harvest * 5.0D) + (eff * 3.0D);
    }

    public static int calcularTicksMinadoBloque(EntitySeguidor seg, World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        float dureza = state.getBlockHardness(world, pos);
        if (dureza < 0.0F) return 999999;
        if (dureza == 0.0F) return 2;

        ItemStack mano = seg.equipo.getStackInSlot(4);
        float vel = mano.isEmpty() ? 1.0F : mano.getDestroySpeed(state);
        if (vel > 1.0F) {
            int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, mano);
            if (eff > 0) vel += (float)(eff * eff + 1);
        }

        String toolRequerida = state.getBlock().getHarvestTool(state);
        boolean puedeCosechar = (toolRequerida == null);
        if (!puedeCosechar && !mano.isEmpty()) {
            int nivel = mano.getItem().getHarvestLevel(mano, toolRequerida, null, state);
            if (nivel >= state.getBlock().getHarvestLevel(state)) {
                puedeCosechar = true;
            }
        }

        float factor = puedeCosechar ? 30.0F : 100.0F;
        float progresoPorTick = vel / (dureza * factor);
        if (progresoPorTick <= 0.0001F) return 200;
        int ticks = (int) Math.ceil(1.0F / progresoPorTick);
        return Math.max(4, Math.min(200, ticks));
    }

    public static boolean equiparMejorPico(EntitySeguidor seg) {
        return equiparMejorPicoParaBloque(seg, null, null);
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

        final boolean esPicoFinal = esPico;
        ItemStack herBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer() {
            @Override
            public double score(ItemStack st) {
                return esHerramientaValida(st, esPicoFinal) ? obtenerVelocidadHerramienta(st, esPicoFinal) : -1.0D;
            }
        }, mejorPuntaje);

        if (!herBp.isEmpty()) {
            seg.equipo.setInventorySlotContents(4, herBp);
            if (!manoActual.isEmpty()) seg.guardarEnMochila(manoActual);
            seg.sincronizarEquipoVisible();
            return true;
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
