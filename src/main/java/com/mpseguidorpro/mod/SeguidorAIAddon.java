package com.mpseguidorpro.mod;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SeguidorAIAddon {

    private static final Map<UUID, EstadoIA> ESTADOS = new HashMap<UUID, EstadoIA>();

    private static class EstadoIA {
        BlockPos ultimaPos = null;
        int ticksAtascado = 0;
        BlockPos bloqueRompiendo = null;
        int progresoRomper = 0;
        BlockPos ultimaPuertaAbierta = null;
        int ticksPuerta = 0;
        int cooldownPuente = 0;
    }

    public static void actualizarSeguidor(EntitySeguidor seg) {
        if (seg == null || seg.world.isRemote || !seg.isEntityAlive()) return;

        NBTTagCompound tag = new NBTTagCompound();
        seg.writeToNBT(tag);
        if (!tag.getBoolean("Contratado")) return;

        // 1. Evitar que se quede quieto/abatido mientras regenera vida
        if (tag.getBoolean("Abatido") || tag.getBoolean("Durmiendo")) {
            desbloquearMovimientoRegeneracion(seg, tag);
        }

        EstadoIA estado = ESTADOS.get(seg.getUniqueID());
        if (estado == null) {
            estado = new EstadoIA();
            ESTADOS.put(seg.getUniqueID(), estado);
            configurarEvitarPeligros(seg);
        }

        if (estado.cooldownPuente > 0) estado.cooldownPuente--;
        evitarBordePeligroso(seg);

        int modo = tag.getInteger("Modo");

        if (seg.getNavigator() instanceof PathNavigateGround) {
            ((PathNavigateGround) seg.getNavigator()).setEnterDoors(true);
            ((PathNavigateGround) seg.getNavigator()).setBreakDoors(true);
        }
        gestionarPuertasCercanas(seg, estado);

        if (modo == 3) {
            procesarAnimacionMineria(seg, estado);
            return;
        }

        if (modo == 0) {
            EntityPlayer dueno = obtenerDueno(seg, tag);
            if (dueno != null && dueno.dimension == seg.dimension) {
                procesarNavegacionSeguraYEscape(seg, dueno, estado);
            }
        } else {
            limpiarProgresoBloque(seg, estado);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void desbloquearMovimientoRegeneracion(EntitySeguidor seg, NBTTagCompound tag) {
        try {
            tag.setBoolean("Abatido", false);
            tag.setBoolean("Durmiendo", false);
            seg.readFromNBT(tag);
        } catch (Exception ignored) {}

        try {
            for (Field f : seg.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                String n = f.getName().toUpperCase();
                Object val = f.get(seg);
                if (val instanceof DataParameter && (n.contains("ABATIDO") || n.contains("DURMIENDO"))) {
                    seg.getDataManager().set((DataParameter) val, Boolean.FALSE);
                }
            }
        } catch (Exception ignored) {}
    }

    private static void configurarEvitarPeligros(EntitySeguidor seg) {
        seg.setPathPriority(PathNodeType.LAVA, -1.0F);
        seg.setPathPriority(PathNodeType.DANGER_FIRE, -1.0F);
        seg.setPathPriority(PathNodeType.DAMAGE_FIRE, -1.0F);
        seg.setPathPriority(PathNodeType.DANGER_CACTUS, -1.0F);
        seg.setPathPriority(PathNodeType.DAMAGE_CACTUS, -1.0F);
        seg.setPathPriority(PathNodeType.DANGER_OTHER, 16.0F);
    }

    private static void evitarBordePeligroso(EntitySeguidor seg) {
        World world = seg.world;
        BlockPos delante = new BlockPos(seg.posX + seg.motionX * 3.0D, seg.posY - 1.0D, seg.posZ + seg.motionZ * 3.0D);
        if (esBloquePeligroso(world, delante) || esBloquePeligroso(world, delante.up())) {
            seg.motionX = 0.0D;
            seg.motionZ = 0.0D;
            seg.getNavigator().clearPath();
        }
    }

    public static boolean esBloquePeligroso(World world, BlockPos pos) {
        if (world == null || pos == null) return false;
        IBlockState st = world.getBlockState(pos);
        Block b = st.getBlock();
        Material mat = st.getMaterial();
        if (mat == Material.LAVA || mat == Material.FIRE) return true;
        return b == Blocks.LAVA || b == Blocks.FLOWING_LAVA || b == Blocks.FIRE || b == Blocks.MAGMA || b == Blocks.CACTUS;
    }

    private static boolean hayPeligroDebajo(World world, BlockPos posSuelo) {
        for (int dy = 0; dy <= 5; dy++) {
            BlockPos p = posSuelo.down(dy);
            if (esBloquePeligroso(world, p)) return true;
            if (world.getBlockState(p).getMaterial().blocksMovement()) return false;
        }
        return true;
    }

    private static EntityPlayer obtenerDueno(EntitySeguidor seg, NBTTagCompound tag) {
        String uuidStr = tag.getString("DuenoUUID");
        if (!uuidStr.isEmpty()) {
            try {
                EntityPlayer p = seg.world.getPlayerEntityByUUID(UUID.fromString(uuidStr));
                if (p != null) return p;
            } catch (Exception ignored) {}
        }
        String nom = tag.getString("DuenoNombre");
        return !nom.isEmpty() ? seg.world.getPlayerEntityByName(nom) : null;
    }

    private static void gestionarPuertasCercanas(EntitySeguidor seg, EstadoIA estado) {
        World world = seg.world;
        BlockPos base = seg.getPosition();

        if (estado.ultimaPuertaAbierta != null) {
            estado.ticksPuerta++;
            if (estado.ticksPuerta >= 15 && seg.getDistanceSq(estado.ultimaPuertaAbierta) > 5.0D) {
                IBlockState st = world.getBlockState(estado.ultimaPuertaAbierta);
                if (st.getBlock() instanceof BlockDoor && st.getMaterial() != Material.IRON) {
                    if (st.getValue(BlockDoor.OPEN)) {
                        ((BlockDoor) st.getBlock()).toggleDoor(world, estado.ultimaPuertaAbierta, false);
                        seg.swingArm(EnumHand.MAIN_HAND);
                    }
                } else if (st.getBlock() instanceof BlockFenceGate && st.getValue(BlockFenceGate.OPEN)) {
                    world.setBlockState(estado.ultimaPuertaAbierta, st.withProperty(BlockFenceGate.OPEN, Boolean.FALSE), 10);
                }
                estado.ultimaPuertaAbierta = null;
                estado.ticksPuerta = 0;
            }
        }

        Vec3d look = seg.getLookVec();
        BlockPos[] candidatos = {
            base.add(Math.round(look.x), 0, Math.round(look.z)),
            base.add(Math.round(look.x), 1, Math.round(look.z)),
            base
        };

        for (BlockPos pos : candidatos) {
            IBlockState st = world.getBlockState(pos);
            if (st.getBlock() instanceof BlockDoor && st.getMaterial() != Material.IRON) {
                BlockPos abajo = (st.getValue(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.UPPER) ? pos.down() : pos;
                IBlockState stAbajo = world.getBlockState(abajo);
                if (stAbajo.getBlock() instanceof BlockDoor && !stAbajo.getValue(BlockDoor.OPEN)) {
                    ((BlockDoor) stAbajo.getBlock()).toggleDoor(world, abajo, true);
                    seg.swingArm(EnumHand.MAIN_HAND);
                    estado.ultimaPuertaAbierta = abajo;
                    estado.ticksPuerta = 0;
                    break;
                }
            } else if (st.getBlock() instanceof BlockFenceGate && !st.getValue(BlockFenceGate.OPEN)) {
                world.setBlockState(pos, st.withProperty(BlockFenceGate.OPEN, Boolean.TRUE), 10);
                seg.swingArm(EnumHand.MAIN_HAND);
                estado.ultimaPuertaAbierta = pos;
                estado.ticksPuerta = 0;
                break;
            }
        }
    }
    private static void procesarAnimacionMineria(EntitySeguidor seg, EstadoIA estado) {
        BlockPos mineral = buscarMineralSeguroCercano(seg.world, seg.getPosition(), 10);
        if (mineral == null) {
            limpiarProgresoBloque(seg, estado);
            return;
        }

        double distSq = seg.getDistanceSq(mineral);
        if (distSq > 12.25D) {
            limpiarProgresoBloque(seg, estado);
            seg.getNavigator().tryMoveToXYZ(mineral.getX() + 0.5D, mineral.getY(), mineral.getZ() + 0.5D, 1.1D);
            return;
        }

        seg.getNavigator().clearPath();
        if (!mineral.equals(estado.bloqueRompiendo)) {
            limpiarProgresoBloque(seg, estado);
            estado.bloqueRompiendo = mineral;
            estado.progresoRomper = 0;
        }

        equiparMejorHerramientaPara(seg, seg.world.getBlockState(mineral));
        seg.getLookHelper().setLookPosition(mineral.getX() + 0.5D, mineral.getY() + 0.5D, mineral.getZ() + 0.5D, 30.0F, 30.0F);

        if (estado.progresoRomper % 5 == 0) {
            seg.swingArm(EnumHand.MAIN_HAND);
        }

        int ticksNecesarios = calcularTicksJugador(seg, seg.world, mineral);
        estado.progresoRomper++;

        int etapaGrieta = Math.min(9, (estado.progresoRomper * 10) / Math.max(1, ticksNecesarios));
        seg.world.sendBlockBreakProgress(seg.getEntityId(), mineral, etapaGrieta);

        if (estado.progresoRomper >= ticksNecesarios) {
            IBlockState st = seg.world.getBlockState(mineral);
            List<ItemStack> drops = st.getBlock().getDrops(seg.world, mineral, st, 0);
            for (ItemStack drop : drops) {
                ItemStack sobra = seg.guardarEnMochila(drop);
                if (!sobra.isEmpty()) seg.entityDropItem(sobra, 0.2F);
            }
            seg.world.destroyBlock(mineral, false);
            limpiarProgresoBloque(seg, estado);
        }
    }

    private static void procesarNavegacionSeguraYEscape(EntitySeguidor seg, EntityPlayer dueno, EstadoIA estado) {
        double distSq = seg.getDistanceSq(dueno);
        if (distSq <= 10.0D || distSq > 900.0D) {
            estado.ticksAtascado = 0;
            limpiarProgresoBloque(seg, estado);
            return;
        }

        double dx = dueno.posX - seg.posX;
        double dz = dueno.posZ - seg.posZ;
        int stepX = (Math.abs(dx) >= Math.abs(dz)) ? (dx > 0 ? 1 : -1) : 0;
        int stepZ = (Math.abs(dz) > Math.abs(dx)) ? (dz > 0 ? 1 : -1) : 0;

        BlockPos pies = seg.getPosition();
        BlockPos sueloDelante = pies.add(stepX, -1, stepZ);
        BlockPos cuerpoDelante = pies.add(stepX, 0, stepZ);

        // A. Hay lava o abismo peligroso delante
        if (hayPeligroDebajo(seg.world, sueloDelante) || esBloquePeligroso(seg.world, cuerpoDelante)) {
            if (estado.cooldownPuente == 0 && intentarColocarPuente(seg, sueloDelante)) {
                estado.cooldownPuente = 6;
                estado.ticksAtascado = 0;
                seg.getNavigator().tryMoveToXYZ(sueloDelante.getX() + 0.5D, sueloDelante.getY() + 1.0D, sueloDelante.getZ() + 0.5D, 1.1D);
                return;
            }

            // Buscar un rodeo seguro que realmente acerque al dueno sin irse sin control
            BlockPos rodeo = buscarRodeoSeguroHaciaDueno(seg.world, pies, dueno);
            if (rodeo != null) {
                seg.getNavigator().tryMoveToXYZ(rodeo.getX() + 0.5D, rodeo.getY(), rodeo.getZ() + 0.5D, 1.15D);
            } else {
                // No hay camino seguro ni bloques: se detiene en el borde seguro mirando al dueno
                seg.getNavigator().clearPath();
                seg.getLookHelper().setLookPositionWithEntity(dueno, 30.0F, 30.0F);
            }
            return;
        }

        // B. Si lleva atascado contra pared o encerrado, rompe el bloque con la herramienta adecuada
        if (estado.ultimaPos != null && estado.ultimaPos.distanceSq(pies) < 1.5D) {
            estado.ticksAtascado++;
        } else {
            estado.ultimaPos = pies;
            estado.ticksAtascado = 0;
            limpiarProgresoBloque(seg, estado);
            return;
        }

        if (estado.ticksAtascado < 40) return;

        BlockPos obstaculo = buscarBloqueObstaculoSeguro(seg, stepX, stepZ);
        if (obstaculo == null) return;

        if (seg.getDistanceSq(obstaculo) > 9.0D) {
            limpiarProgresoBloque(seg, estado);
            seg.getNavigator().tryMoveToXYZ(obstaculo.getX() + 0.5D, obstaculo.getY(), obstaculo.getZ() + 0.5D, 1.1D);
            return;
        }

        seg.getNavigator().clearPath();
        if (!obstaculo.equals(estado.bloqueRompiendo)) {
            limpiarProgresoBloque(seg, estado);
            estado.bloqueRompiendo = obstaculo;
            estado.progresoRomper = 0;
        }

        IBlockState st = seg.world.getBlockState(obstaculo);
        equiparMejorHerramientaPara(seg, st);
        seg.getLookHelper().setLookPosition(obstaculo.getX() + 0.5D, obstaculo.getY() + 0.5D, obstaculo.getZ() + 0.5D, 30.0F, 30.0F);

        if (estado.progresoRomper % 5 == 0) {
            seg.swingArm(EnumHand.MAIN_HAND);
        }

        int ticksNecesarios = calcularTicksJugador(seg, seg.world, obstaculo);
        estado.progresoRomper++;

        int etapaGrieta = Math.min(9, (estado.progresoRomper * 10) / Math.max(1, ticksNecesarios));
        seg.world.sendBlockBreakProgress(seg.getEntityId(), obstaculo, etapaGrieta);

        if (estado.progresoRomper >= ticksNecesarios) {
            List<ItemStack> drops = st.getBlock().getDrops(seg.world, obstaculo, st, 0);
            for (ItemStack drop : drops) {
                ItemStack sobra = seg.guardarEnMochila(drop);
                if (!sobra.isEmpty()) seg.entityDropItem(sobra, 0.2F);
            }
            seg.world.destroyBlock(obstaculo, false);
            limpiarProgresoBloque(seg, estado);
            estado.ticksAtascado = 20;
        }
    }

    private static boolean intentarColocarPuente(EntitySeguidor seg, BlockPos posSuelo) {
        World world = seg.world;
        IBlockState actual = world.getBlockState(posSuelo);
        if (!actual.getBlock().isReplaceable(world, posSuelo) && !world.isAirBlock(posSuelo)) return false;

        for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
            ItemStack st = seg.mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemBlock) {
                Block b = ((ItemBlock) st.getItem()).getBlock();
                if (b instanceof BlockFalling || b == Blocks.TNT || b == Blocks.CACTUS || b == Blocks.MAGMA) continue;
                IBlockState estadoPoner = b.getDefaultState();
                if (estadoPoner.getMaterial().isSolid()) {
                    world.setBlockState(posSuelo, estadoPoner, 3);
                    st.shrink(1);
                    if (st.isEmpty()) seg.mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                    seg.swingArm(EnumHand.MAIN_HAND);
                    world.playSound(null, posSuelo, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 0.8F, 1.0F);
                    return true;
                }
            }
        }
        return false;
    }

    // Busca un paso seguro alrededor de la lava que realmente acerque al dueno
    private static BlockPos buscarRodeoSeguroHaciaDueno(World world, BlockPos pies, EntityPlayer dueno) {
        BlockPos posDueno = dueno.getPosition();
        double distActual = pies.distanceSq(posDueno);
        BlockPos mejorPaso = null;
        double mejorDist = distActual + 2.0D;

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (dx == 0 && dz == 0) continue;
                BlockPos cand = pies.add(dx, 0, dz);
                if (world.isAirBlock(cand) && world.isAirBlock(cand.up()) && !hayPeligroDebajo(world, cand.down())) {
                    double d = cand.distanceSq(posDueno);
                    if (d < mejorDist) {
                        mejorDist = d;
                        mejorPaso = cand;
                    }
                }
            }
        }
        return mejorPaso;
    }

    private static BlockPos buscarBloqueObstaculoSeguro(EntitySeguidor seg, int stepX, int stepZ) {
        BlockPos base = seg.getPosition();
        BlockPos[] candidatos = {
            base.add(stepX, 1, stepZ),
            base.add(stepX, 0, stepZ),
            base.add(-stepZ, 1, stepX),
            base.add(-stepZ, 0, stepX),
            base.add(stepZ, 1, -stepX),
            base.add(stepZ, 0, -stepX),
            base.up(2)
        };
        for (BlockPos p : candidatos) {
            if (esBloqueRompibleSeguro(seg.world, p)) return p;
        }
        return null;
    }

    private static boolean esBloqueRompibleSeguro(World world, BlockPos pos) {
        if (world.isAirBlock(pos)) return false;
        IBlockState st = world.getBlockState(pos);
        Block b = st.getBlock();
        if (b == Blocks.BEDROCK || b == Blocks.OBSIDIAN || b == Blocks.CHEST || b == Blocks.ENDER_CHEST || b == Blocks.MOB_SPAWNER) {
            return false;
        }
        if (b instanceof BlockDoor && st.getMaterial() != Material.IRON) return false;
        if (esBloquePeligroso(world, pos)) return false;

        BlockPos[] vecinos = { pos.up(), pos.north(), pos.south(), pos.east(), pos.west() };
        for (BlockPos v : vecinos) {
            if (esBloquePeligroso(world, v)) return false;
        }

        float dureza = st.getBlockHardness(world, pos);
        return dureza >= 0.0F && dureza <= 15.0F;
    }

    private static BlockPos buscarMineralSeguroCercano(World world, BlockPos centro, int radio) {
        BlockPos mejor = null;
        double mejorDist = Double.MAX_VALUE;
        for (int dx = -radio; dx <= radio; dx++) {
            for (int dy = -4; dy <= 5; dy++) {
for (int dz = -radio; dz <= radio; dz++) {
BlockPos p = centro.add(dx, dy, dz);
IBlockState st = world.getBlockState(p);
if (st.getBlock().getRegistryName() != null) {
String path = st.getBlock().getRegistryName().getResourcePath().toLowerCase();
if ((path.contains("ore") || path.contains("mena")) && !hayPeligroDebajo(world, p.down())) {
double d = centro.distanceSq(p);
if (d < mejorDist) {
mejorDist = d;
mejor = p;
}
}
}
}
}
}
return mejor;
}
// Calcula la velocidad exacta de rotura segun la herramienta equipada (hacha, pico o pala) y Eficiencia
public static int calcularTicksJugador(EntitySeguidor seg, World world, BlockPos pos) {
IBlockState state = world.getBlockState(pos);
float hardness = state.getBlockHardness(world, pos);
if (hardness < 0.0F) return 999999;
if (hardness == 0.0F) return 1;
ItemStack tool = seg.getHeldItemMainhand();
float speed = (!tool.isEmpty()) ? tool.getDestroySpeed(state) : 1.0F;
if (speed > 1.0F) {
int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, tool);
if (eff > 0) speed += (eff * eff + 1);
}
String reqTool = state.getBlock().getHarvestTool(state);
boolean canHarvest = (reqTool == null);
if (!canHarvest && !tool.isEmpty()) {
int toolLvl = tool.getItem().getHarvestLevel(tool, reqTool, null, state);
if (toolLvl >= state.getBlock().getHarvestLevel(state)) {
canHarvest = true;
}
}
float divisor = canHarvest ? 30.0F : 100.0F;
float damagePerTick = speed / hardness / divisor;
if (damagePerTick >= 1.0F) return 1;
return Math.max(2, (int) Math.ceil(1.0F / damagePerTick));
}
// Equipa automaticamente hacha para madera, pico para piedra/minerales o pala para tierra/arena
private static void equiparMejorHerramientaPara(EntitySeguidor seg, IBlockState state) {
ItemStack actual = seg.getHeldItemMainhand();
float mejorVel = (!actual.isEmpty()) ? getVelocidadRealConEficiencia(actual, state) : 1.0F;
int mejorSlot = -1;
for (int i = 0; i < seg.mochila.getSizeInventory(); i++) {
ItemStack st = seg.mochila.getStackInSlot(i);
if (!st.isEmpty() && (st.getItem() instanceof ItemPickaxe || st.getItem() instanceof ItemAxe || st.getItem() instanceof ItemSpade)) {
float vel = getVelocidadRealConEficiencia(st, state);
if (vel > mejorVel) {
mejorVel = vel;
mejorSlot = i;
}
}
}
if (mejorSlot != -1) {
ItemStack elegida = seg.mochila.removeStackFromSlot(mejorSlot);
if (!actual.isEmpty()) seg.guardarEnMochila(actual);
seg.setHeldItem(EnumHand.MAIN_HAND, elegida);
}
}
private static float getVelocidadRealConEficiencia(ItemStack tool, IBlockState state) {
float speed = tool.getDestroySpeed(state);
if (speed > 1.0F) {
int eff = EnchantmentHelper.getEnchantmentLevel(Enchantments.EFFICIENCY, tool);
if (eff > 0) speed += (eff * eff + 1);
}
return speed;
}
private static void limpiarProgresoBloque(EntitySeguidor seg, EstadoIA estado) {
if (estado.bloqueRompiendo != null) {
seg.world.sendBlockBreakProgress(seg.getEntityId(), estado.bloqueRompiendo, -1);
estado.bloqueRompiendo = null;
estado.progresoRomper = 0;
}
}
}
