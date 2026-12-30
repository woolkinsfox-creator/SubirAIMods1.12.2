package com.seguidorpro.mod.entity;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.compat.EquipmentScanner;
import com.seguidorpro.mod.compat.LangHelper;
import com.seguidorpro.mod.compat.MascotaScanner;
import com.seguidorpro.mod.compat.ModBlockScanner;
import com.seguidorpro.mod.compat.UsefulBackpacksScanner;
import com.seguidorpro.mod.compat.WolfCompanionScanner;
import com.seguidorpro.mod.network.PacketSkinSync;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

public class EntitySeguidor extends EntityCreature implements IRangedAttackMob {

    private static final DataParameter<Boolean> CONTRATADO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<String> DUENO_UUID = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.STRING);
    private static final DataParameter<String> DUENO_NOMBRE = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.STRING);
    private static final DataParameter<Integer> MODO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.INT);
    private static final DataParameter<Boolean> SLIM = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> DURMIENDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> BLOQUEANDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> APUNTANDO_ARCO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> ABATIDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);

    public final InventoryBasic equipo = new InventoryBasic("equipo_seguidor", false, 6);
    public final InventoryBasic mochila = new InventoryBasic("mochila_seguidor", false, 36);
    public final InventoryBasic baublesInv = new InventoryBasic("baubles_seguidor", false, 7);

    private BlockPos hogarPos = null;
    private BlockPos objetivoMineria = null;
    private BlockPos objetivoTala = null;
    private int ticksPicado = 0;
    private int ticksNecesariosPicado = 20;
    private int ticksRegenAbatido = 0;
    private int cooldownComida = 0;
    private int cooldownScan = 0;
    private byte[] skinBytes = new byte[0];

    public EntitySeguidor(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.8F);
        this.enablePersistence();
        this.setCanPickUpLoot(false);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(CONTRATADO, Boolean.FALSE);
        this.dataManager.register(DUENO_UUID, "");
        this.dataManager.register(DUENO_NOMBRE, "");
        this.dataManager.register(MODO, 0);
        this.dataManager.register(SLIM, Boolean.FALSE);
        this.dataManager.register(DURMIENDO, Boolean.FALSE);
        this.dataManager.register(BLOQUEANDO, Boolean.FALSE);
        this.dataManager.register(APUNTANDO_ARCO, Boolean.FALSE);
        this.dataManager.register(ABATIDO, Boolean.FALSE);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.32D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48.0D);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0D);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIAttackRanged(this, 1.05D, 25, 24.0F) {
            @Override
            public boolean shouldExecute() {
                if (estaAbatido() || estaDurmiendo()) return false;
                EntityLivingBase t = getAttackTarget();
                if (t == null || !t.isEntityAlive()) return false;
                double distSq = getDistanceSq(t);
                boolean lejosOVolando = distSq > 36.0D || (t.posY - posY) > 2.5D;
                if (lejosOVolando && EquipmentScanner.equiparMejorArco(EntitySeguidor.this)) {
                    setApuntandoArco(true);
                    return super.shouldExecute();
                }
                setApuntandoArco(false);
                return false;
            }

            @Override
            public void resetTask() {
                super.resetTask();
                setApuntandoArco(false);
            }
        });
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.2D, true) {
            @Override
            public boolean shouldExecute() {
                if (estaAbatido() || estaDurmiendo()) return false;
                EntityLivingBase t = getAttackTarget();
                if (t == null || !t.isEntityAlive()) return false;
                EquipmentScanner.equiparMejorCombate(EntitySeguidor.this);
                return super.shouldExecute();
            }
        });
        this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(4, new EntityAILookIdle(this));

        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityLivingBase>(this, EntityLivingBase.class, 10, true, false, target -> {
            if (target == null || !target.isEntityAlive() || target == EntitySeguidor.this) return false;
            if (target instanceof EntityPlayer && esDueno((EntityPlayer) target)) return false;
            if (target instanceof EntitySeguidor && ((EntitySeguidor) target).estaContratado()) return false;
            if (target instanceof EntityTameable && ((EntityTameable) target).isTamed()) return false;
            return target instanceof IMob;
        }));
    }

    public boolean estaContratado() { return this.dataManager.get(CONTRATADO); }
    public void setContratado(boolean v) { this.dataManager.set(CONTRATADO, v); }
    public int getModo() { return this.dataManager.get(MODO); }
    public void setModo(int m) { this.dataManager.set(MODO, m); }
    public boolean isSlim() { return this.dataManager.get(SLIM); }
    public void setSlim(boolean s) { this.dataManager.set(SLIM, s); }
    public boolean estaDurmiendo() { return this.dataManager.get(DURMIENDO); }
    public void setDurmiendo(boolean d) { this.dataManager.set(DURMIENDO, d); }
    public boolean estaBloqueando() { return this.dataManager.get(BLOQUEANDO); }
    public void setBloqueando(boolean b) { this.dataManager.set(BLOQUEANDO, b); }
    public boolean estaApuntandoArco() { return this.dataManager.get(APUNTANDO_ARCO); }
    public void setApuntandoArco(boolean a) { this.dataManager.set(APUNTANDO_ARCO, a); }
    public boolean estaAbatido() { return this.dataManager.get(ABATIDO); }
    public void setAbatido(boolean a) { this.dataManager.set(ABATIDO, a); }

    public byte[] getSkinBytes() { return this.skinBytes; }
    public void setSkinBytes(byte[] b) { this.skinBytes = (b != null) ? b : new byte[0]; }

    public void contratarPor(EntityPlayer player) {
        if (player == null) return;
        this.setContratado(true);
        this.dataManager.set(DUENO_UUID, player.getUniqueID().toString());
        this.dataManager.set(DUENO_NOMBRE, player.getName());
        this.setModo(0);
    }

    public boolean esDueno(EntityPlayer player) {
        if (player == null || !this.estaContratado()) return false;
        String uuidStr = this.dataManager.get(DUENO_UUID);
        String nomStr = this.dataManager.get(DUENO_NOMBRE);
        if (!uuidStr.isEmpty() && uuidStr.equals(player.getUniqueID().toString())) return true;
        return !nomStr.isEmpty() && nomStr.equalsIgnoreCase(player.getName());
    }

    public EntityPlayer obtenerDueno() {
        if (!this.estaContratado()) return null;
        String uuidStr = this.dataManager.get(DUENO_UUID);
        if (!uuidStr.isEmpty()) {
            try {
                EntityPlayer p = this.world.getPlayerEntityByUUID(UUID.fromString(uuidStr));
                if (p != null) return p;
            } catch (Exception ignored) {}
        }
        String nomStr = this.dataManager.get(DUENO_NOMBRE);
if (!nomStr.isEmpty()) {
return this.world.getPlayerEntityByName(nomStr);
}
return null;
}
    public void sincronizarEquipoVisible() {
        this.setItemStackToSlot(EntityEquipmentSlot.HEAD, this.equipo.getStackInSlot(0));
        this.setItemStackToSlot(EntityEquipmentSlot.CHEST, this.equipo.getStackInSlot(1));
        this.setItemStackToSlot(EntityEquipmentSlot.LEGS, this.equipo.getStackInSlot(2));
        this.setItemStackToSlot(EntityEquipmentSlot.FEET, this.equipo.getStackInSlot(3));
        this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, this.equipo.getStackInSlot(4));
        this.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, this.equipo.getStackInSlot(5));
    }

    public ItemStack guardarEnMochila(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();
        for (int i = 0; i < this.mochila.getSizeInventory(); i++) {
            ItemStack slot = this.mochila.getStackInSlot(i);
            if (!slot.isEmpty() && ItemStack.areItemsEqual(slot, restante) && ItemStack.areItemStackTagsEqual(slot, restante)) {
                int max = Math.min(slot.getMaxStackSize(), this.mochila.getInventoryStackLimit());
                int caben = max - slot.getCount();
                if (caben > 0) {
                    int mover = Math.min(caben, restante.getCount());
                    slot.grow(mover);
                    restante.shrink(mover);
                    if (restante.isEmpty()) return ItemStack.EMPTY;
                }
            }
        }
        for (int i = 0; i < this.mochila.getSizeInventory(); i++) {
            if (this.mochila.getStackInSlot(i).isEmpty()) {
                this.mochila.setInventorySlotContents(i, restante.copy());
                return ItemStack.EMPTY;
            }
        }
        return restante;
    }

    public void enviarMensajeDueno(String texto) {
        EntityPlayer d = this.obtenerDueno();
        if (d != null && !this.world.isRemote) {
            d.sendMessage(new TextComponentString(texto));
        }
    }

    @Override
    protected boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (hand != EnumHand.MAIN_HAND) return false;
        if (!this.world.isRemote) {
            if (!this.estaContratado()) {
                player.openGui(SeguidorMod.instance, 1, this.world, this.getEntityId(), 0, 0);
                return true;
            }
            if (!this.esDueno(player)) {
                player.sendMessage(new TextComponentString("\u00a7cEste seguidor pertenece a otro jugador."));
                return true;
            }
            if (player.isSneaking()) {
                int siguiente = (this.getModo() + 1) % 3;
                this.setModo(siguiente);
                this.objetivoMineria = null;
                this.objetivoTala = null;
                String[] nombres = { "Seguirte", "Quieto", "Patrullar" };
                player.sendMessage(new TextComponentString("\u00a7a[Seguidor] Modo cambiado a: \u00a7e" + nombres[siguiente]));
            } else {
                player.openGui(SeguidorMod.instance, 0, this.world, this.getEntityId(), 0, 0);
            }
        }
        return true;
    }

    public void ejecutarOrdenMenu(EntityPlayer player, int accion) {
        if (player == null || !this.esDueno(player)) return;
        if (accion == 1) {
            player.openGui(SeguidorMod.instance, 2, this.world, this.getEntityId(), 0, 0);
        } else if (accion == 2) {
            this.setModo(3);
            this.objetivoMineria = null;
            this.ticksPicado = 0;
            this.enviarMensajeDueno("\u00a7b[Seguidor] Buscando minerales cercanos...");
        } else if (accion == 3) {
            BlockPos cama = HogarScanner.buscarCamaCercana(this.world, this.getPosition(), 12);
            if (cama != null) {
                this.hogarPos = cama;
                this.enviarMensajeDueno("\u00a7a[Seguidor] Hogar fijado en la cama (" + cama.getX() + ", " + cama.getY() + ", " + cama.getZ() + ").");
            } else {
                this.enviarMensajeDueno("\u00a7c[Seguidor] No encuentro ninguna cama cerca.");
            }
        } else if (accion == 4) {
            this.setModo(4);
            this.objetivoTala = null;
            this.ticksPicado = 0;
            this.enviarMensajeDueno("\u00a72[Seguidor] Buscando arboles cercanos...");
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote) return;

        if (this.estaAbatido()) {
            this.getNavigator().clearPath();
            this.ticksRegenAbatido++;
            if (this.ticksRegenAbatido >= 40) {
                this.ticksRegenAbatido = 0;
                this.heal(1.0F);
                if (this.getHealth() >= 6.0F) {
                    this.setAbatido(false);
                }
            }
            return;
        }

        if (!this.estaContratado()) return;

        EntityPlayer dueno = this.obtenerDueno();

        // Asistencia grupal cuando golpean al dueno (radio 24 bloques = 576 sq)
        if (dueno != null && dueno.getRevengeTarget() != null && dueno.getRevengeTarget().isEntityAlive()
                && dueno.getRevengeTarget() != this && dueno.getDistanceSq(this) <= 576.0D) {
            this.setAttackTarget(dueno.getRevengeTarget());
        }

        // Bloqueo con escudo si tiene enemigo cerca
        EntityLivingBase objetivo = this.getAttackTarget();
        boolean tieneEscudo = this.getHeldItemOffhand().getItem() instanceof ItemShield;
        this.setBloqueando(tieneEscudo && objetivo != null && objetivo.isEntityAlive() && this.getDistanceSq(objetivo) <= 16.0D);

        // Curacion con comida de la mochila
        if (this.cooldownComida > 0) this.cooldownComida--;
        if (this.getHealth() < this.getMaxHealth() - 2.0F && this.cooldownComida == 0) {
            intentarComer();
        }

        // Recoger items cercanos (10x10)
        List<EntityItem> items = this.world.getEntitiesWithinAABB(EntityItem.class, this.getEntityBoundingBox().grow(5.0D, 3.0D, 5.0D));
        for (EntityItem ei : items) {
            if (!ei.isDead && !ei.cannotPickup()) {
                ItemStack st = ei.getItem();
                ItemStack sobra = this.guardarEnMochila(st);
                if (sobra.isEmpty()) {
                    ei.setDead();
                } else if (sobra.getCount() != st.getCount()) {
                    ei.setItem(sobra);
                }
            }
        }

        if (this.cooldownScan > 0) this.cooldownScan--;
        if (this.cooldownScan == 0) {
            this.cooldownScan = 25;
            EquipmentScanner.equiparMejorArmadura(this);
            MascotaScanner.revisarMascotasCercanas(this);
            WolfCompanionScanner.actualizarLobos(this);
        }

        // Dormir de noche si tiene hogar fijado y no esta en combate
        if (this.hogarPos != null && !this.world.isDaytime() && (objetivo == null || !objetivo.isEntityAlive())) {
            double distCama = this.getDistanceSq(this.hogarPos);
            if (distCama > 4.0D) {
                this.setDurmiendo(false);
                this.getNavigator().tryMoveToXYZ(this.hogarPos.getX() + 0.5D, this.hogarPos.getY(), this.hogarPos.getZ() + 0.5D, 1.0D);
            } else {
                this.getNavigator().clearPath();
                this.setDurmiendo(true);
            }
            return;
        } else if (this.estaDurmiendo()) {
            this.setDurmiendo(false);
        }

        if (objetivo != null && objetivo.isEntityAlive()) return;

        int modo = this.getModo();
        if (modo == 0 && dueno != null) {
            double d = this.getDistanceSq(dueno);
            if (d > 400.0D) {
                this.setPositionAndUpdate(dueno.posX, dueno.posY, dueno.posZ);
            } else if (d > 9.0D) {
                this.getNavigator().tryMoveToEntityLiving(dueno, 1.15D);
            } else {
                this.getNavigator().clearPath();
            }
        } else if (modo == 1) {
            this.getNavigator().clearPath();
        } else if (modo == 2) {
            if (this.getNavigator().noPath() && this.rand.nextInt(40) == 0) {
                double rx = this.posX + (this.rand.nextDouble() - 0.5D) * 16.0D;
                double rz = this.posZ + (this.rand.nextDouble() - 0.5D) * 16.0D;
                this.getNavigator().tryMoveToXYZ(rx, this.posY, rz, 0.9D);
            }
        } else if (modo == 3) {
            procesarMineria();
        } else if (modo == 4) {
            procesarTala();
        }
    }

    private void procesarMineria() {
        if (this.objetivoMineria == null || this.world.isAirBlock(this.objetivoMineria) || !ModBlockScanner.esMineral(this.world, this.objetivoMineria)) {
            this.objetivoMineria = buscarBloqueCercano(true);
            this.ticksPicado = 0;
            if (this.objetivoMineria == null) {
                this.enviarMensajeDueno("\u00a7e[Seguidor] No quedan minerales cerca.");
                this.setModo(0);
                return;
            }
        }

        if (!EquipmentScanner.equiparMejorPicoParaBloque(this, this.world, this.objetivoMineria)) {
            this.enviarMensajeDueno("\u00a7c[Seguidor] No tengo un pico adecuado para picar ese mineral.");
            this.setModo(0);
            return;
        }

        double dist = this.getDistanceSq(this.objetivoMineria);
        if (dist > 9.0D) {
            this.getNavigator().tryMoveToXYZ(this.objetivoMineria.getX() + 0.5D, this.objetivoMineria.getY(), this.objetivoMineria.getZ() + 0.5D, 1.1D);
        } else {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPosition(this.objetivoMineria.getX() + 0.5D, this.objetivoMineria.getY() + 0.5D, this.objetivoMineria.getZ() + 0.5D, 30.0F, 30.0F);
            this.ticksNecesariosPicado = EquipmentScanner.calcularTicksMinadoBloque(this, this.world, this.objetivoMineria);
if (this.ticksPicado % 6 == 0) this.swingArm(EnumHand.MAIN_HAND);
this.ticksPicado++;
if (this.ticksPicado >= this.ticksNecesariosPicado) {
IBlockState st = this.world.getBlockState(this.objetivoMineria);
List drops = st.getBlock().getDrops(this.world, this.objetivoMineria, st, 0);
for (ItemStack drop : drops) {
ItemStack sobra = this.guardarEnMochila(drop);
if (!sobra.isEmpty()) this.entityDropItem(sobra, 0.2F);
}
this.world.destroyBlock(this.objetivoMineria, false);
this.objetivoMineria = null;
this.ticksPicado = 0;
}
}
}
private void procesarTala() {
if (this.objetivoTala == null || this.world.isAirBlock(this.objetivoTala) || !ModBlockScanner.esParteDeArbol(this.world, this.objetivoTala)) {
BlockPos tronco = buscarBloqueCercano(false);
this.objetivoTala = (tronco != null) ? ModBlockScanner.obtenerTroncoBase(this.world, tronco) : null;
this.ticksPicado = 0;
if (this.objetivoTala == null) {
this.enviarMensajeDueno("\u00a7e[Seguidor] No quedan arboles cerca.");
this.setModo(0);
return;
}
}
if (!EquipmentScanner.equiparMejorHacha(this)) {
this.enviarMensajeDueno("\u00a7c[Seguidor] No tengo hacha para talar.");
this.setModo(0);
return;
}
double dist = this.getDistanceSq(this.objetivoTala);
if (dist > 12.0D) {
this.getNavigator().tryMoveToXYZ(this.objetivoTala.getX() + 0.5D, this.objetivoTala.getY(), this.objetivoTala.getZ() + 0.5D, 1.1D);
} else {
this.getNavigator().clearPath();
this.getLookHelper().setLookPosition(this.objetivoTala.getX() + 0.5D, this.objetivoTala.getY() + 0.5D, this.objetivoTala.getZ() + 0.5D, 30.0F, 30.0F);
if (this.ticksPicado % 6 == 0) this.swingArm(EnumHand.MAIN_HAND);
this.ticksPicado++;
if (this.ticksPicado >= 15) {
talarArbolCompleto(this.objetivoTala);
this.objetivoTala = null;
this.ticksPicado = 0;
}
}
}
private void talarArbolCompleto(BlockPos base) {
for (int dy = 0; dy <= 18; dy++) {
for (int dx = -4; dx <= 4; dx++) {
for (int dz = -4; dz <= 4; dz++) {
BlockPos p = base.add(dx, dy, dz);
if (ModBlockScanner.esParteDeArbol(this.world, p)) {
IBlockState st = this.world.getBlockState(p);
List drops = st.getBlock().getDrops(this.world, p, st, 0);
for (ItemStack drop : drops) {
ItemStack sobra = this.guardarEnMochila(drop);
if (!sobra.isEmpty()) this.entityDropItem(sobra, 0.2F);
}
this.world.destroyBlock(p, false);
}
}
}
}
}
private BlockPos buscarBloqueCercano(boolean buscarMineral) {
BlockPos centro = this.getPosition();
BlockPos mejor = null;
double mejorDist = Double.MAX_VALUE;
int radioXZ = buscarMineral ? 24 : 20;
int radioY = buscarMineral ? 16 : 10;
for (int dx = -radioXZ; dx <= radioXZ; dx++) {
for (int dy = -radioY; dy <= radioY; dy++) {
for (int dz = -radioXZ; dz <= radioXZ; dz++) {
BlockPos p = centro.add(dx, dy, dz);
boolean coincide = buscarMineral ? ModBlockScanner.esMineral(this.world, p) : ModBlockScanner.esTroncoNatural(this.world, p);
if (coincide) {
double d = centro.distanceSq(p);
if (d < mejorDist) {
mejorDist = d;
mejor = p;
}
}
}
}
}
return mejor;
}
private void intentarComer() {
for (int i = 0; i < this.mochila.getSizeInventory(); i++) {
ItemStack st = this.mochila.getStackInSlot(i);
if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
ItemFood food = (ItemFood) st.getItem();
this.heal((float) food.getHealAmount(st));
st.shrink(1);
if (st.isEmpty()) this.mochila.setInventorySlotContents(i, ItemStack.EMPTY);
this.cooldownComida = 30;
this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.8F, 1.0F);
break;
}
}
}
@Override
public boolean attackEntityFrom(DamageSource source, float amount) {
if (this.estaAbatido()) return false;
if (this.estaBloqueando() && amount > 0.0F) {
amount *= 0.35F;
this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.NEUTRAL, 0.8F, 1.0F);
}
float saludTrasGolpe = this.getHealth() - amount;
if (saludTrasGolpe <= 1.0F && this.estaContratado()) {
this.setHealth(1.0F);
this.setAbatido(true);
this.setAttackTarget(null);
this.enviarMensajeDueno("\u00a7c[Seguidor] He caido abatido y estoy recuperando fuerzas...");
return true;
}
return super.attackEntityFrom(source, amount);
}
@Override
public boolean attackEntityAsMob(Entity entityIn) {
float dano = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
boolean golpe = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dano);
if (golpe) {
this.swingArm(EnumHand.MAIN_HAND);
}
return golpe;
}
@Override
public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
if (!EquipmentScanner.tieneFlechas(this)) return;
ItemStack flecha = EquipmentScanner.consumirFlecha(this);
if (flecha.isEmpty()) return;
EntityArrow arrow = new net.minecraft.entity.projectile.EntityTippedArrow(this.world, this);
double dx = target.posX - this.posX;
double dy = target.getEntityBoundingBox().minY + (double) (target.height / 3.0F) - arrow.posY;
double dz = target.posZ - this.posZ;
double dist = MathHelper.sqrt(dx * dx + dz * dz);
arrow.shoot(dx, dy + dist * 0.20000000298023224D, dz, 1.6F, 6.0F);
this.swingArm(EnumHand.MAIN_HAND);
this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
this.world.spawnEntity(arrow);
}
@Override
public void setSwingingArms(boolean swingingArms) {
this.setApuntandoArco(swingingArms);
}
@Override
public void addTrackingPlayer(EntityPlayerMP player) {
super.addTrackingPlayer(player);
if (this.skinBytes != null && this.skinBytes.length > 0) {
SeguidorMod.network.sendTo(new PacketSkinSync(this.getEntityId(), this.skinBytes), player);
}
}
@Override
public void writeEntityToNBT(NBTTagCompound compound) {
super.writeEntityToNBT(compound);
compound.setBoolean("Contratado", this.estaContratado());
compound.setString("DuenoUUID", this.dataManager.get(DUENO_UUID));
compound.setString("DuenoNombre", this.dataManager.get(DUENO_NOMBRE));
compound.setInteger("Modo", this.getModo());
compound.setBoolean("Slim", this.isSlim());
compound.setBoolean("Abatido", this.estaAbatido());
if (this.skinBytes != null && this.skinBytes.length > 0) {
compound.setByteArray("SkinBytes", this.skinBytes);
}
if (this.hogarPos != null) {
compound.setLong("HogarPos", this.hogarPos.toLong());
}
guardarInvNBT(compound, "EquipoInv", this.equipo);
guardarInvNBT(compound, "MochilaInv", this.mochila);
}
@Override
public void readEntityFromNBT(NBTTagCompound compound) {
super.readEntityFromNBT(compound);
this.setContratado(compound.getBoolean("Contratado"));
this.dataManager.set(DUENO_UUID, compound.getString("DuenoUUID"));
this.dataManager.set(DUENO_NOMBRE, compound.getString("DuenoNombre"));
this.setModo(compound.getInteger("Modo"));
this.setSlim(compound.getBoolean("Slim"));
this.setAbatido(compound.getBoolean("Abatido"));
if (compound.hasKey("SkinBytes")) {
this.skinBytes = compound.getByteArray("SkinBytes");
}
if (compound.hasKey("HogarPos")) {
this.hogarPos = BlockPos.fromLong(compound.getLong("HogarPos"));
}
cargarInvNBT(compound, "EquipoInv", this.equipo);
cargarInvNBT(compound, "MochilaInv", this.mochila);
this.sincronizarEquipoVisible();
}
private void guardarInvNBT(NBTTagCompound root, String key, InventoryBasic inv) {
NBTTagList list = new NBTTagList();
for (int i = 0; i < inv.getSizeInventory(); i++) {
ItemStack st = inv.getStackInSlot(i);
if (!st.isEmpty()) {
NBTTagCompound tag = new NBTTagCompound();
tag.setByte("Slot", (byte) i);
st.writeToNBT(tag);
list.appendTag(tag);
}
}
root.setTag(key, list);
}
private void cargarInvNBT(NBTTagCompound root, String key, InventoryBasic inv) {
if (!root.hasKey(key)) return;
NBTTagList list = root.getTagList(key, 10);
for (int i = 0; i < list.tagCount(); i++) {
NBTTagCompound tag = list.getCompoundTagAt(i);
int slot = tag.getByte("Slot") & 255;
if (slot < inv.getSizeInventory()) {
inv.setInventorySlotContents(slot, new ItemStack(tag));
}
}
}
}
