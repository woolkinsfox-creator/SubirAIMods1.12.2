package com.seguidorpro.mod.entity;

import com.google.common.base.Optional;
import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.compat.BaublesScanner;
import com.seguidorpro.mod.compat.EquipmentScanner;
import com.seguidorpro.mod.compat.EscapeMiningHelper;
import com.seguidorpro.mod.compat.HogarScanner;
import com.seguidorpro.mod.compat.MascotaScanner;
import com.seguidorpro.mod.compat.ModBlockScanner;
import com.seguidorpro.mod.compat.UsefulBackpacksScanner;
import com.seguidorpro.mod.compat.WolfCompanionScanner;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.*;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

public class EntitySeguidor extends EntityCreature {
    private static final DataParameter<Boolean> CONTRATADO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> MODO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> MODELO_SLIM = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Optional<UUID>> DUENO_UUID = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.OPTIONAL_UNIQUE_ID);
    private static final DataParameter<String> DUENO_NOMBRE = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.STRING);
    private static final DataParameter<Integer> NIVEL_XP = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> RECUPERANDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> AGACHADO_SYNC = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> DURMIENDO_SYNC = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Float> YAW_CAMA = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> BLOQUEANDO_SYNC = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> APUNTANDO_ARCO_SYNC = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);

    public final InventoryBasic mochila = new InventoryBasic("Mochila", false, 36);
    public final InventoryBasic equipo = new InventoryBasic("Equipo", false, 6);
    public final InventoryBasic baublesInv = new InventoryBasic("Baubles", false, 7);

    private BlockPos puntoBase;
    private BlockPos camaHogar;
    private BlockPos objetivoBloque;
    private int xpAcumulada = 0;
    private int progresoPicado = 0;
    private int tiempoNecesarioBloque = 20;
    private int ticksComiendo = 0;
    private int slotComidaActual = -1;
    private ItemStack armaPreviaComida = ItemStack.EMPTY;
    private int cooldownEscudo = 0;
    private int cooldownArco = 0;
    private int cooldownHambreDueno = 0;
    private boolean avisoMochilaEnviado = false;
    private boolean avisoMochilasLlenasEnviado = false;

    public EntitySeguidor(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.8F);
        this.setPathPriority(PathNodeType.LAVA, -1.0F);
        this.setPathPriority(PathNodeType.DANGER_FIRE, -1.0F);
        this.equipo.setInventorySlotContents(4, new ItemStack(Items.IRON_SWORD));
        sincronizarEquipoVisible();
        this.setCustomNameTag("Seguidor");
        this.setAlwaysRenderNameTag(true);
    }

    public void sincronizarEquipoVisible() {
        this.setItemStackToSlot(EntityEquipmentSlot.HEAD, equipo.getStackInSlot(0));
        this.setItemStackToSlot(EntityEquipmentSlot.CHEST, equipo.getStackInSlot(1));
        this.setItemStackToSlot(EntityEquipmentSlot.LEGS, equipo.getStackInSlot(2));
        this.setItemStackToSlot(EntityEquipmentSlot.FEET, equipo.getStackInSlot(3));
        this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, equipo.getStackInSlot(4));
        this.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, equipo.getStackInSlot(5));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.32D);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(3.0D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(CONTRATADO, false);
        this.dataManager.register(MODO, 0);
        this.dataManager.register(MODELO_SLIM, false);
        this.dataManager.register(DUENO_UUID, Optional.absent());
        this.dataManager.register(DUENO_NOMBRE, "");
        this.dataManager.register(NIVEL_XP, 1);
        this.dataManager.register(RECUPERANDO, false);
        this.dataManager.register(AGACHADO_SYNC, false);
        this.dataManager.register(DURMIENDO_SYNC, false);
        this.dataManager.register(YAW_CAMA, 0.0F);
        this.dataManager.register(BLOQUEANDO_SYNC, false);
        this.dataManager.register(APUNTANDO_ARCO_SYNC, false);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.2D, false));
        this.tasks.addTask(3, new EntityAIWanderAvoidWater(this, 0.8D));
        this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityLiving>(this, EntityLiving.class, true) {
            @Override
            protected boolean isSuitableTarget(EntityLivingBase target, boolean includeInvincibles) {
                if (target == null || isRecuperando() || isDurmiendo() || getModo() == 1) return false;
                if (!(target instanceof IMob)) return false;
                if (target instanceof EntityPlayer || target instanceof EntitySeguidor) return false;
                return super.isSuitableTarget(target, includeInvincibles);
            }
        });
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        if (isRecuperando() || isDurmiendo() || getModo() == 1) return false;
        this.swingArm(EnumHand.MAIN_HAND);
        float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        return entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
    }

    @Override
    public void setAttackTarget(EntityLivingBase entitylivingbaseIn) {
        if (isRecuperando() || isDurmiendo() || getModo() == 1 || entitylivingbaseIn instanceof EntityPlayer || entitylivingbaseIn instanceof EntitySeguidor) {
            super.setAttackTarget(null);
            return;
        }
        super.setAttackTarget(entitylivingbaseIn);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isRecuperando()) return false;
        if (source.getTrueSource() instanceof EntityPlayer && esDueno((EntityPlayer) source.getTrueSource())) {
            return false;
        }

        if (isDurmiendo()) {
            despertar();
        }

        if (EquipmentScanner.tieneEscudo(this) && cooldownEscudo <= 0 && !source.isUnblockable()) {
            Entity atacante = source.getTrueSource();
            Entity inmediato = source.getImmediateSource();
            boolean esProyectil = inmediato instanceof EntityArrow || source.isProjectile();

            if (esProyectil || atacante != null) {
                this.dataManager.set(BLOQUEANDO_SYNC, true);
                this.cooldownEscudo = 18;
                this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.NEUTRAL, 1.0F, 0.9F + this.rand.nextFloat() * 0.2F);
                EquipmentScanner.danarEscudo(this, 1);

                if (inmediato instanceof EntityArrow) {
                    inmediato.setDead();
                }

                if (atacante instanceof EntityLivingBase && !(atacante instanceof EntityPlayer) && !(atacante instanceof EntitySeguidor)) {
                    EntityLivingBase mobAtacante = (EntityLivingBase) atacante;
                    double dx = mobAtacante.posX - this.posX;
                    double dz = mobAtacante.posZ - this.posZ;
                    double dist = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
                    mobAtacante.motionX += (dx / dist) * 0.45D;
                    mobAtacante.motionY += 0.2D;
                    mobAtacante.motionZ += (dz / dist) * 0.45D;
                    mobAtacante.velocityChanged = true;

                    double lado = this.rand.nextBoolean() ? 1.0D : -1.0D;
                    this.motionX += (-dz / dist) * 0.35D * lado;
                    this.motionZ += (dx / dist) * 0.35D * lado;
                    this.velocityChanged = true;
                    this.setAttackTarget(mobAtacante);
                }
                return false;
            }
        }

        if (this.getHealth() - amount <= 1.0F && isContratado()) {
            this.setHealth(1.0F);
            this.dataManager.set(RECUPERANDO, true);
            this.dataManager.set(BLOQUEANDO_SYNC, false);
            this.dataManager.set(APUNTANDO_ARCO_SYNC, false);
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            EntityPlayer dueno = getDueno();
            if (dueno != null && !world.isRemote) {
                dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "recovering", this.getCustomNameTag())));
            }
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote) return;

        if (cooldownEscudo > 0) {
            cooldownEscudo--;
            if (cooldownEscudo == 0) this.dataManager.set(BLOQUEANDO_SYNC, false);
        }
        if (cooldownArco > 0) cooldownArco--;
        if (cooldownHambreDueno > 0) cooldownHambreDueno--;

        sincronizarEquipoVisible();
        BaublesScanner.actualizarEfectosBaubles(this);

        if (isRecuperando()) {
            this.motionX = 0;
            this.motionZ = 0;
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            if (this.ticksExisted % 20 == 0) {
                this.heal(1.5F);
                if (this.getHealth() >= this.getMaxHealth()) {
                    this.setHealth(this.getMaxHealth());
                    this.dataManager.set(RECUPERANDO, false);
                    EntityPlayer dueno = getDueno();
                    if (dueno != null) {
                        dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "recovered", this.getCustomNameTag())));
                    }
                }
            }
            return;
        }

        if (ticksComiendo > 0) {
            procesarComida();
            return;
        }

        if (this.ticksExisted % 40 == 0) {
            EquipmentScanner.equiparMejorArmadura(this);
            organizarInventario();
        }

        EntityPlayer dueno = getDueno();
        this.dataManager.set(AGACHADO_SYNC, dueno != null && dueno.isSneaking() && !isDurmiendo());

        if (dueno != null && dueno.isPlayerSleeping()) {
            gestionarSuenoConDueno(dueno);
            return;
        } else if (isDurmiendo()) {
            if (this.getHealth() >= this.getMaxHealth()) {
                despertar();
            } else {
                this.motionX = 0;
                this.motionZ = 0;
                if (this.ticksExisted % 20 == 0) {
                    this.heal(2.0F);
                }
                return;
            }
        }

        if (this.getHealth() < this.getMaxHealth() - 2.0F) {
            if (!iniciarComerParaCurar()) {
                intentarDormirParaCurar(dueno);
            }
        }

        if (dueno != null && dueno.getFoodStats().getFoodLevel() <= 14 && cooldownHambreDueno <= 0) {
            darComidaADueno(dueno);
        }

        recogerItemsYOrbes(dueno);

        if (isContratado()) {
            if (this.ticksExisted % 20 == 0) {
                MascotaScanner.revisarMascotas(this);
                WolfCompanionScanner.actualizarLobos(this);
            }

            EntityLivingBase objetivo = this.getAttackTarget();
            if (objetivo != null && !objetivo.isDead) {
                gestionarCombateInteligente(objetivo);
            } else {
                this.dataManager.set(APUNTANDO_ARCO_SYNC, false);
            }

            int modo = getModo();
            if (modo == 1) {
                this.setAttackTarget(null);
                this.getNavigator().clearPath();
                this.motionX = 0;
                this.motionZ = 0;
                WolfCompanionScanner.sentarLobos(this, true);
                return;
            } else {
                WolfCompanionScanner.sentarLobos(this, false);
            }

            if (modo == 0 && dueno != null) {
                EscapeMiningHelper.seguirConEscape(this, dueno);
            } else if (modo == 2 && puntoBase != null && this.getAttackTarget() == null) {
                if (this.getDistanceSq(puntoBase) > 144.0D) {
                    this.getNavigator().tryMoveToXYZ(puntoBase.getX(), puntoBase.getY(), puntoBase.getZ(), 1.0D);
                }
            } else if (modo == 3 && camaHogar != null && this.getAttackTarget() == null) {
                if (this.getDistanceSq(camaHogar) > 4.0D) {
                    this.getNavigator().tryMoveToXYZ(camaHogar.getX() + 0.5D, camaHogar.getY(), camaHogar.getZ() + 0.5D, 1.0D);
                }
            } else if (modo == 4) {
                ejecutarMineria();
            } else if (modo == 5) {
                ejecutarTala();
            }
        }
    }

    private void gestionarCombateInteligente(EntityLivingBase objetivo) {
        double distSq = this.getDistanceSq(objetivo);
        boolean lejosOVolando = distSq > 49.0D || (objetivo.posY - this.posY > 2.5D && !objetivo.onGround);

        if (lejosOVolando && EquipmentScanner.tieneFlechas(this) && EquipmentScanner.equiparMejorArco(this)) {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPositionWithEntity(objetivo, 30.0F, 30.0F);
            this.dataManager.set(APUNTANDO_ARCO_SYNC, true);
            if (cooldownArco <= 0) {
                dispararFlechaA(objetivo);
                cooldownArco = 24;
            }
        } else {
            this.dataManager.set(APUNTANDO_ARCO_SYNC, false);
            EquipmentScanner.equiparMejorArmaYEscudo(this);
        }
    }

    private void dispararFlechaA(EntityLivingBase objetivo) {
        ItemStack arco = equipo.getStackInSlot(4);
        if (!EquipmentScanner.consumirFlecha(this, arco)) return;

        EntityArrow flecha = EquipmentScanner.crearFlecha(this, arco, 1.0F);
        double dx = objetivo.posX - this.posX;
        double dy = objetivo.getEntityBoundingBox().minY + (double)(objetivo.height / 3.0F) - flecha.posY;
        double dz = objetivo.posZ - this.posZ;
        double horiz = MathHelper.sqrt(dx * dx + dz * dz);
        flecha.shoot(dx, dy + horiz * 0.20000000298023224D, dz, 1.6F, 4.0F);
        this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.NEUTRAL, 1.0F, 1.0F / (this.rand.nextFloat() * 0.4F + 1.2F) + 0.5F);
        this.world.spawnEntity(flecha);
        this.swingArm(EnumHand.MAIN_HAND);
    }

    private void darComidaADueno(EntityPlayer dueno) {
        ItemStack comida = ItemStack.EMPTY;
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                comida = st.splitStack(1);
                if (st.isEmpty()) mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                break;
            }
        }
        if (comida.isEmpty()) {
            comida = UsefulBackpacksScanner.extraerComidaDeMochilas(this);
        }
        if (!comida.isEmpty()) {
            this.swingArm(EnumHand.MAIN_HAND);
            EntityItem drop = new EntityItem(world, this.posX, this.posY + 1.3D, this.posZ, comida);
            double dx = dueno.posX - this.posX;
            double dy = (dueno.posY + 1.0D) - (this.posY + 1.3D);
            double dz = dueno.posZ - this.posZ;
            double dist = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
            drop.motionX = (dx / dist) * 0.35D;
            drop.motionY = Math.max(0.15D, (dy / dist) * 0.35D);
            drop.motionZ = (dz / dist) * 0.35D;
            drop.setPickupDelay(10);
            world.spawnEntity(drop);
            dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "gave_food", this.getCustomNameTag())));
            cooldownHambreDueno = 120;
        }
    }

    private void recogerItemsYOrbes(EntityPlayer dueno) {
        AxisAlignedBB pickBox = this.getEntityBoundingBox().grow(2.5D);
        List<EntityXPOrb> orbes = this.world.getEntitiesWithinAABB(EntityXPOrb.class, pickBox);
        for (EntityXPOrb orb : orbes) {
            if (!orb.isDead) {
                ganarXP(orb.getXpValue());
                orb.setDead();
            }
        }

        List<EntityItem> itemsCerca = this.world.getEntitiesWithinAABB(EntityItem.class, pickBox);
        for (EntityItem it : itemsCerca) {
            if (!it.isDead && !it.cannotPickup()) {
                ItemStack st = it.getItem();
                ItemStack sobrante = guardarEnMochila(st.copy());
                if (sobrante.isEmpty()) it.setDead();
                else it.setItem(sobrante);
            }
        }

        if (this.getAttackTarget() == null && getModo() != 1 && !isDurmiendo()) {
            AxisAlignedBB rango10 = new AxisAlignedBB(this.posX - 5, this.posY - 3, this.posZ - 5, this.posX + 5, this.posY + 3, this.posZ + 5);
            List<EntityItem> sueltos = new LinkedList<EntityItem>(this.world.getEntitiesWithinAABB(EntityItem.class, rango10));
            if (dueno != null) {
                AxisAlignedBB rangoDueno10 = new AxisAlignedBB(dueno.posX - 5, dueno.posY - 3, dueno.posZ - 5, dueno.posX + 5, dueno.posY + 3, dueno.posZ + 5);
                sueltos.addAll(this.world.getEntitiesWithinAABB(EntityItem.class, rangoDueno10));
            }
            EntityItem masCercano = null;
            double mejorDist = Double.MAX_VALUE;
            for (EntityItem it : sueltos) {
                if (!it.isDead && !it.cannotPickup() && tieneEspacioPara(it.getItem())) {
                    double d = this.getDistanceSq(it);
                    if (d < mejorDist) {
                        mejorDist = d;
                        masCercano = it;
                    }
                }
            }
            if (masCercano != null && mejorDist > 2.5D) {
                this.getNavigator().tryMoveToEntityLiving(masCercano, 1.15D);
            }
        }
    }

    private boolean tieneEspacioPara(ItemStack stack) {
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack slot = mochila.getStackInSlot(i);
            if (slot.isEmpty()) return true;
            if (slot.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(slot, stack) && slot.getCount() < slot.getMaxStackSize()) return true;
        }
        return UsefulBackpacksScanner.tieneMochilas(this);
    }

    private void organizarInventario() {
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack a = mochila.getStackInSlot(i);
            if (a.isEmpty() || a.getCount() >= a.getMaxStackSize()) continue;
            for (int j = i + 1; j < mochila.getSizeInventory(); j++) {
                ItemStack b = mochila.getStackInSlot(j);
                if (!b.isEmpty() && a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b)) {
                    int mover = Math.min(a.getMaxStackSize() - a.getCount(), b.getCount());
                    a.grow(mover);
                    b.shrink(mover);
                    if (b.isEmpty()) mochila.setInventorySlotContents(j, ItemStack.EMPTY);
                    if (a.getCount() >= a.getMaxStackSize()) break;
                }
            }
        }
    }

    private void gestionarSuenoConDueno(EntityPlayer dueno) {
        BlockPos camaDestino = camaHogar != null ? camaHogar : HogarScanner.buscarCamaLibreCercana(world, dueno.getPosition(), 12);
        if (camaDestino != null) {
            if (!isDurmiendo()) {
                if (this.getDistanceSq(camaDestino) > 4.0D) {
                    this.getNavigator().tryMoveToXYZ(camaDestino.getX() + 0.5D, camaDestino.getY(), camaDestino.getZ() + 0.5D, 1.15D);
                } else {
                    acostarEnCama(camaDestino);
                }
            } else {
                this.motionX = 0;
                this.motionZ = 0;
            }
        }
    }

    private void intentarDormirParaCurar(EntityPlayer dueno) {
        if (isDurmiendo()) return;
        BlockPos camaDestino = camaHogar != null ? camaHogar : HogarScanner.buscarCamaLibreCercana(world, this.getPosition(), 15);
        if (camaDestino != null) {
            if (this.getDistanceSq(camaDestino) > 4.0D) {
                this.getNavigator().tryMoveToXYZ(camaDestino.getX() + 0.5D, camaDestino.getY(), camaDestino.getZ() + 0.5D, 1.15D);
            } else {
                acostarEnCama(camaDestino);
                if (dueno != null) {
                    dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "no_food_sleep", this.getCustomNameTag())));
                }
            }
        }
    }

    private void acostarEnCama(BlockPos posCama) {
        IBlockState state = world.getBlockState(posCama);
        float yaw = 0.0F;
        if (state.getPropertyKeys().contains(BlockHorizontal.FACING)) {
            EnumFacing facing = state.getValue(BlockHorizontal.FACING);
            yaw = facing.getHorizontalAngle();
        }
        this.dataManager.set(YAW_CAMA, yaw);
        this.dataManager.set(DURMIENDO_SYNC, true);
        this.getNavigator().clearPath();
        this.setAttackTarget(null);
        this.setPositionAndUpdate(posCama.getX() + 0.5D, posCama.getY() + 0.68D, posCama.getZ() + 0.5D);
    }

    public void despertar() {
        if (isDurmiendo()) {
            this.dataManager.set(DURMIENDO_SYNC, false);
            this.setPositionAndUpdate(this.posX, this.posY + 0.5D, this.posZ);
        }
    }

    private boolean iniciarComerParaCurar() {
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                this.slotComidaActual = i;
                this.armaPreviaComida = equipo.getStackInSlot(4).copy();
                equipo.setInventorySlotContents(4, st.copy());
                sincronizarEquipoVisible();
                this.ticksComiendo = 32;
                return true;
            }
        }
        ItemStack extraida = UsefulBackpacksScanner.extraerComidaDeMochilas(this);
        if (!extraida.isEmpty()) {
            guardarEnMochila(extraida);
            return iniciarComerParaCurar();
        }
        return false;
    }

    private void procesarComida() {
        this.ticksComiendo--;
        if (this.ticksComiendo % 4 == 0) {
            this.swingArm(EnumHand.MAIN_HAND);
            this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.8F, 1.0F);
            if (this.world instanceof WorldServer) {
                ItemStack comida = equipo.getStackInSlot(4);
                if (!comida.isEmpty()) {
                    ((WorldServer) this.world).spawnParticle(EnumParticleTypes.ITEM_CRACK, this.posX, this.posY + 1.4D, this.posZ, 3, 0.1D, 0.1D, 0.1D, 0.05D, net.minecraft.item.Item.getIdFromItem(comida.getItem()), comida.getMetadata());
                }
            }
        }
        if (this.ticksComiendo <= 0) {
            ItemStack comida = equipo.getStackInSlot(4);
            if (!comida.isEmpty() && comida.getItem() instanceof ItemFood) {
                ItemFood foodItem = (ItemFood) comida.getItem();
                this.heal(Math.max(2.0F, foodItem.getHealAmount(comida)));
                this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.NEUTRAL, 0.7F, 1.0F);
                if (slotComidaActual >= 0 && slotComidaActual < mochila.getSizeInventory()) {
                    ItemStack enMochila = mochila.getStackInSlot(slotComidaActual);
                    if (!enMochila.isEmpty()) {
                        enMochila.shrink(1);
                        if (enMochila.isEmpty()) mochila.setInventorySlotContents(slotComidaActual, ItemStack.EMPTY);
                    }
                }
            }
            equipo.setInventorySlotContents(4, armaPreviaComida);
            sincronizarEquipoVisible();
            this.slotComidaActual = -1;
            this.armaPreviaComida = ItemStack.EMPTY;
        }
    }

    public void iniciarMineria(EntityPlayer player) {
        if (!EquipmentScanner.equiparMejorPicoPara(this, Blocks.STONE.getDefaultState())) {
            player.sendMessage(new TextComponentString(LangHelper.msg(player, "no_pickaxe", this.getCustomNameTag())));
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.progresoPicado = 0;
        setModo(4);
        player.sendMessage(new TextComponentString(LangHelper.msg(player, "mining_start", this.getCustomNameTag())));
    }

    public void iniciarTala(EntityPlayer player) {
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            player.sendMessage(new TextComponentString(LangHelper.msg(player, "no_axe", this.getCustomNameTag())));
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.progresoPicado = 0;
        setModo(5);
        player.sendMessage(new TextComponentString(LangHelper.msg(player, "chopping_start", this.getCustomNameTag())));
    }

    private void ejecutarMineria() {
        if (objetivoBloque == null || !ModBlockScanner.esMineral(world, objetivoBloque)) {
            objetivoBloque = buscarMineralCercanoPrimero();
            progresoPicado = 0;
            if (objetivoBloque == null) {
                EntityPlayer dueno = getDueno();
                if (dueno != null) dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "no_more_ores", this.getCustomNameTag())));
                setModo(0);
                return;
            }
        }

        IBlockState estadoObjetivo = world.getBlockState(objetivoBloque);
        if (!EquipmentScanner.equiparMejorPicoPara(this, estadoObjetivo)) {
            EntityPlayer dueno = getDueno();
            if (dueno != null) dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "no_pickaxe", this.getCustomNameTag())));
            objetivoBloque = null;
            setModo(0);
            return;
        }

        if (this.getDistanceSq(objetivoBloque) > 12.25D) {
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
            progresoPicado = 0;
        } else {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            if (progresoPicado == 0) {
                tiempoNecesarioBloque = EquipmentScanner.calcularTicksPicado(world, objetivoBloque, equipo.getStackInSlot(4));
            }
            animarMinado(objetivoBloque);
            progresoPicado++;
            if (progresoPicado >= tiempoNecesarioBloque) {
                world.destroyBlock(objetivoBloque, true);
                equipo.getStackInSlot(4).damageItem(1, this);
                objetivoBloque = null;
                progresoPicado = 0;
            }
        }
    }

    private void ejecutarTala() {
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            EntityPlayer dueno = getDueno();
            if (dueno != null) dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "no_axe", this.getCustomNameTag())));
            setModo(0);
            return;
        }

        if (objetivoBloque == null || !ModBlockScanner.esTroncoNatural(world, objetivoBloque)) {
            BlockPos encontrado = buscarTroncoCercanoPrimero();
            objetivoBloque = encontrado != null ? ModBlockScanner.obtenerTroncoBase(world, encontrado) : null;
            progresoPicado = 0;
            if (objetivoBloque == null) {
                EntityPlayer dueno = getDueno();
                if (dueno != null) dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "no_more_trees", this.getCustomNameTag())));
                setModo(0);
                return;
            }
        }

        if (this.getDistanceSq(objetivoBloque) > 12.25D) {
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
            progresoPicado = 0;
        } else {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            animarMinado(objetivoBloque);
            progresoPicado++;
            if (progresoPicado >= 14) {
                talarArbolCompletoDesdeBase(objetivoBloque);
                objetivoBloque = null;
                progresoPicado = 0;
            }
        }
    }

    private void animarMinado(BlockPos pos) {
        if (progresoPicado % 4 == 0) {
            this.swingArm(EnumHand.MAIN_HAND);
            IBlockState state = world.getBlockState(pos);
            this.world.playSound(null, pos, state.getBlock().getSoundType(state, world, pos, this).getHitSound(), SoundCategory.BLOCKS, 0.5F, 1.0F);
            if (this.world instanceof WorldServer) {
                ((WorldServer) this.world).spawnParticle(EnumParticleTypes.BLOCK_CRACK, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 4, 0.25D, 0.25D, 0.25D, 0.05D, net.minecraft.block.Block.getStateId(state));
            }
        }
    }

    private void talarArbolCompletoDesdeBase(BlockPos base) {
        Queue<BlockPos> cola = new LinkedList<BlockPos>();
        Set<BlockPos> visitados = new HashSet<BlockPos>();
        cola.add(base);
        visitados.add(base);
        int bloquesRotos = 0;

        while (!cola.isEmpty() && bloquesRotos < 250) {
            BlockPos actual = cola.poll();
            boolean esTronco = ModBlockScanner.esTroncoNatural(world, actual);
            boolean esHoja = ModBlockScanner.esHojaNatural(world, actual);

            if (esTronco || esHoja) {
                world.destroyBlock(actual, true);
                if (esTronco) {
                    equipo.getStackInSlot(4).damageItem(1, this);
                }
                bloquesRotos++;

                int radio = esTronco ? 2 : 1;
                for (int dx = -radio; dx <= radio; dx++) {
                    for (int dy = -1; dy <= 2; dy++) {
                        for (int dz = -radio; dz <= radio; dz++) {
                            BlockPos vecino = actual.add(dx, dy, dz);
                            if (!visitados.contains(vecino) && vecino.getY() >= base.getY()) {
                                if (ModBlockScanner.esTroncoNatural(world, vecino) || ModBlockScanner.esHojaNatural(world, vecino)) {
                                    visitados.add(vecino);
                                    cola.add(vecino);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private BlockPos buscarMineralCercanoPrimero() {
        BlockPos posActual = this.getPosition();
        BlockPos mejorCercano = null;
        double distCercano = Double.MAX_VALUE;
        for (int x = -6; x <= 6; x++) {
            for (int y = -4; y <= 6; y++) {
                for (int z = -6; z <= 6; z++) {
                    BlockPos p = posActual.add(x, y, z);
                    if (ModBlockScanner.esMineral(world, p)) {
                        double d = this.getDistanceSq(p);
                        if (d < distCercano) {
                            distCercano = d;
                            mejorCercano = p;
                        }
                    }
                }
            }
        }
        if (mejorCercano != null) return mejorCercano;
        return buscarBloqueCercano(true, 50);
    }

    private BlockPos buscarTroncoCercanoPrimero() {
        BlockPos posActual = this.getPosition();
        BlockPos mejorCercano = null;
        double distCercano = Double.MAX_VALUE;
        for (int x = -12; x <= 12; x++) {
            for (int y = -4; y <= 14; y++) {
                for (int z = -12; z <= 12; z++) {
                    BlockPos p = posActual.add(x, y, z);
                    if (ModBlockScanner.esTroncoNatural(world, p)) {
                        double d = this.getDistanceSq(p);
                        if (d < distCercano) {
                            distCercano = d;
                            mejorCercano = p;
                        }
                    }
                }
            }
        }
        if (mejorCercano != null) return mejorCercano;
        return buscarBloqueCercano(false, 35);
    }

    private BlockPos buscarBloqueCercano(boolean buscarMineral, int radioHorizontal) {
        BlockPos origen = puntoBase != null ? puntoBase : this.getPosition();
        BlockPos mejor = null;
        double mejorDist = Double.MAX_VALUE;
        int minY = buscarMineral ? Math.max(1, origen.getY() - 35) : Math.max(1, origen.getY() - 5);
        int maxY = buscarMineral ? Math.min(255, origen.getY() + 20) : Math.min(255, origen.getY() + 25);

        for (int x = -radioHorizontal; x <= radioHorizontal; x += 2) {
            for (int z = -radioHorizontal; z <= radioHorizontal; z += 2) {
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(origen.getX() + x, y, origen.getZ() + z);
                    boolean coincide = buscarMineral ? ModBlockScanner.esMineral(world, pos) : ModBlockScanner.esTroncoNatural(world, pos);
                    if (coincide) {
                        double d = this.getDistanceSq(pos);
                        if (d < mejorDist) {
                            mejorDist = d;
                            mejor = pos;
                        }
                    }
                }
            }
        }
        return mejor;
    }

    public ItemStack guardarEnMochila(ItemStack stack) {
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack slot = mochila.getStackInSlot(i);
            if (!slot.isEmpty() && slot.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(slot, stack)) {
                int espacio = slot.getMaxStackSize() - slot.getCount();
                if (espacio > 0) {
                    int mover = Math.min(espacio, stack.getCount());
                    slot.grow(mover);
                    stack.shrink(mover);
                    if (stack.isEmpty()) return ItemStack.EMPTY;
                }
            }
        }
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            if (mochila.getStackInSlot(i).isEmpty()) {
                mochila.setInventorySlotContents(i, stack.copy());
                avisoMochilaEnviado = false;
                avisoMochilasLlenasEnviado = false;
                return ItemStack.EMPTY;
            }
        }

        if (UsefulBackpacksScanner.tieneMochilas(this)) {
            EntityPlayer dueno = getDueno();
            if (dueno != null && !avisoMochilaEnviado) {
                dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "using_backpack", this.getCustomNameTag())));
                avisoMochilaEnviado = true;
            }
            ItemStack sobrante = UsefulBackpacksScanner.guardarEnMochilas(this, stack);
            if (!sobrante.isEmpty() && dueno != null && !avisoMochilasLlenasEnviado) {
                dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "all_backpacks_full", this.getCustomNameTag())));
                avisoMochilasLlenasEnviado = true;
            }
            return sobrante;
        }
        return stack;
    }

    public void asignarHogar(EntityPlayer player) {
        BlockPos encontrada = HogarScanner.buscarCamaEnHogar(this.world, this.getPosition(), 20);
        if (encontrada != null) {
            this.camaHogar = encontrada;
            this.puntoBase = encontrada;
            setModo(3);
            player.sendMessage(new TextComponentString(LangHelper.msg(player, "home_set", this.getCustomNameTag(), String.valueOf(encontrada.getX()), String.valueOf(encontrada.getY()), String.valueOf(encontrada.getZ()))));
        } else {
            player.sendMessage(new TextComponentString(LangHelper.msg(player, "home_not_found", this.getCustomNameTag())));
        }
    }

    public void ganarXP(int cantidad) {
        this.xpAcumulada += cantidad;
        int nivelActual = getNivelXP();
        int necesario = nivelActual * 20;
        if (this.xpAcumulada >= necesario) {
            this.xpAcumulada -= necesario;
            int nuevoNivel = nivelActual + 1;
            this.dataManager.set(NIVEL_XP, nuevoNivel);
            this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D + (nuevoNivel - 1) * 2.0D);
            this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(3.0D + (nuevoNivel - 1) * 0.5D);
            this.setHealth(this.getMaxHealth());
            EntityPlayer dueno = getDueno();
            if (dueno != null && !world.isRemote) {
                dueno.sendMessage(new TextComponentString(LangHelper.msg(dueno, "level_up", this.getCustomNameTag(), String.valueOf(nuevoNivel))));
            }
        }
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (hand == EnumHand.MAIN_HAND) {
            if (isRecuperando()) return true;
            if (isDurmiendo()) {
                despertar();
                return true;
            }
            if (!isContratado()) {
                player.openGui(SeguidorMod.instance, 0, world, this.getEntityId(), 0, 0);
                return true;
            }
            if (!esDueno(player)) {
                if (!world.isRemote) {
                    player.sendMessage(new TextComponentString(LangHelper.msg(player, "not_yours")));
                }
                return true;
            }
            if (player.isSneaking()) {
                if (!world.isRemote) {
                    int siguienteModo = (getModo() + 1) % 3;
                    setModo(siguienteModo);
                    String clave = siguienteModo == 0 ? "mode_follow" : (siguienteModo == 1 ? "mode_stay" : "mode_patrol");
                    player.sendMessage(new TextComponentString(LangHelper.msg(player, clave, this.getCustomNameTag())));
                }
                return true;
            }
            player.openGui(SeguidorMod.instance, 1, world, this.getEntityId(), 0, 0);
            return true;
        }
        return super.processInteract(player, hand);
    }

    public boolean isRecuperando() { return this.dataManager.get(RECUPERANDO); }
    public boolean isAgachadoSync() { return this.dataManager.get(AGACHADO_SYNC); }
    public boolean isDurmiendo() { return this.dataManager.get(DURMIENDO_SYNC); }
    public boolean isBloqueandoSync() { return this.dataManager.get(BLOQUEANDO_SYNC); }
    public boolean isApuntandoArcoSync() { return this.dataManager.get(APUNTANDO_ARCO_SYNC); }
    public float getYawCama() { return this.dataManager.get(YAW_CAMA); }
    public int getNivelXP() { return this.dataManager.get(NIVEL_XP); }
    public boolean isContratado() { return this.dataManager.get(CONTRATADO); }
    public boolean isSlim() { return this.dataManager.get(MODELO_SLIM); }
    public void setSlim(boolean slim) { this.dataManager.set(MODELO_SLIM, slim); }
    public UUID getDuenoUUID() { return this.dataManager.get(DUENO_UUID).orNull(); }
    public String getDuenoNombre() { return this.dataManager.get(DUENO_NOMBRE); }

    public EntityPlayer getDueno() {
        UUID id = getDuenoUUID();
        if (id != null) {
            EntityPlayer p = this.world.getPlayerEntityByUUID(id);
            if (p != null) return p;
        }
        String nombre = getDuenoNombre();
        if (nombre != null && !nombre.isEmpty()) {
            return this.world.getPlayerEntityByName(nombre);
        }
        return null;
    }

    public boolean esDueno(EntityPlayer player) {
        if (player == null) return false;
        UUID id = getDuenoUUID();
        if (id != null && id.equals(player.getUniqueID())) return true;
        String nombre = getDuenoNombre();
        if (nombre != null && !nombre.isEmpty() && nombre.equalsIgnoreCase(player.getName())) {
            this.dataManager.set(DUENO_UUID, Optional.of(player.getUniqueID()));
            return true;
        }
        return false;
    }

    public void setContratado(boolean val, EntityPlayer player) {
        if (isContratado() && !esDueno(player)) return;
        this.dataManager.set(CONTRATADO, val);
        if (val && player != null) {
            this.dataManager.set(DUENO_UUID, Optional.of(player.getUniqueID()));
            this.dataManager.set(DUENO_NOMBRE, player.getName());
            this.puntoBase = this.getPosition();
        }
    }

    public int getModo() { return this.dataManager.get(MODO); }
    public void setModo(int modo) {
        this.dataManager.set(MODO, modo);
        if (modo == 1 || modo == 2) {
            this.puntoBase = this.getPosition();
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setBoolean("Contratado", isContratado());
        compound.setBoolean("ModeloSlim", isSlim());
        compound.setInteger("Modo", getModo());
        compound.setInteger("NivelXP", getNivelXP());
        compound.setInteger("XPAcum", xpAcumulada);
        compound.setBoolean("Recuperando", isRecuperando());
        UUID id = getDuenoUUID();
        if (id != null) compound.setUniqueId("Dueno", id);
        String nom = getDuenoNombre();
        if (nom != null && !nom.isEmpty()) compound.setString("DuenoNombre", nom);
        if (camaHogar != null) compound.setLong("CamaHogar", camaHogar.toLong());

        guardarInvNBT(compound, "Mochila", mochila);
        guardarInvNBT(compound, "Equipo", equipo);
        guardarInvNBT(compound, "Baubles", baublesInv);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.dataManager.set(CONTRATADO, compound.getBoolean("Contratado"));
        this.dataManager.set(MODELO_SLIM, compound.getBoolean("ModeloSlim"));
        this.dataManager.set(MODO, compound.getInteger("Modo"));
        this.dataManager.set(NIVEL_XP, Math.max(1, compound.getInteger("NivelXP")));
        this.xpAcumulada = compound.getInteger("XPAcum");
        this.dataManager.set(RECUPERANDO, compound.getBoolean("Recuperando"));
        if (compound.hasUniqueId("Dueno")) {
            this.dataManager.set(DUENO_UUID, Optional.of(compound.getUniqueId("Dueno")));
        }
        if (compound.hasKey("DuenoNombre")) {
            this.dataManager.set(DUENO_NOMBRE, compound.getString("DuenoNombre"));
        }
        if (compound.hasKey("CamaHogar")) {
            this.camaHogar = BlockPos.fromLong(compound.getLong("CamaHogar"));
        }
        leerInvNBT(compound, "Mochila", mochila);
        leerInvNBT(compound, "Equipo", equipo);
        leerInvNBT(compound, "Baubles", baublesInv);
        sincronizarEquipoVisible();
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

    private void leerInvNBT(NBTTagCompound root, String key, InventoryBasic inv) {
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
