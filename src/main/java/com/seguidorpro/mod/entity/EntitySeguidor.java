package com.seguidorpro.mod.entity;

import com.google.common.base.Optional;
import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.compat.BaublesScanner;
import com.seguidorpro.mod.compat.EquipmentScanner;
import com.seguidorpro.mod.compat.MascotaScanner;
import com.seguidorpro.mod.compat.ModBlockScanner;
import com.seguidorpro.mod.compat.UsefulBackpacksScanner;
import com.seguidorpro.mod.compat.WolfCompanionScanner;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.*;
import net.minecraft.pathfinding.Path;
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
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

public class EntitySeguidor extends EntityCreature implements IRangedAttackMob {
    private static final DataParameter<Boolean> CONTRATADO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> MODO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> MODELO_SLIM = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Optional<UUID>> DUENO_UUID = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.OPTIONAL_UNIQUE_ID);
    private static final DataParameter<String> DUENO_NOMBRE = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.STRING);
    private static final DataParameter<Integer> NIVEL_XP = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> TICKS_MUERTO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> BLOQUEANDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> DURMIENDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> APUNTANDO_ARCO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);

    public final InventoryBasic mochila = new InventoryBasic("Mochila", false, 36);
    public final InventoryBasic equipo = new InventoryBasic("Equipo", false, 6);
    public final InventoryBasic baublesInv = new InventoryBasic("Baubles", false, 7);

    private BlockPos puntoBase;
    private BlockPos camaHogar;
    private BlockPos objetivoBloque;
    private int xpAcumulada = 0;
    private int ticksPicando = 0;
    private int ticksNecesariosPicado = 20;
    private int ticksComiendo = 0;
    private ItemStack comidaEnUso = ItemStack.EMPTY;
    private int ticksBloqueando = 0;
    private int cooldownArco = 0;
    private int cooldownComidaDueno = 0;
    private int ticksAtascado = 0;
    private boolean avisoMochilaUsada = false;
    private boolean avisoMochilaLlena = false;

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
        this.dataManager.register(TICKS_MUERTO, 0);
        this.dataManager.register(BLOQUEANDO, false);
        this.dataManager.register(DURMIENDO, false);
        this.dataManager.register(APUNTANDO_ARCO, false);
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
                if (target == null || estaMuerto() || getModo() == 1) return false;
                if (!(target instanceof IMob)) return false;
                if (target instanceof EntityPlayer || target instanceof EntitySeguidor) return false;
                return super.isSuitableTarget(target, includeInvincibles);
            }
        });
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        if (estaMuerto() || getModo() == 1) return false;
        this.swingArm(EnumHand.MAIN_HAND);
        float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        boolean hit = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
        if (hit && tieneEscudoEquipado()) {
            double dx = this.posX - entityIn.posX;
            double dz = this.posZ - entityIn.posZ;
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len > 0.01D) {
                double side = (this.rand.nextBoolean() ? 1.0D : -1.0D) * 0.35D;
                this.motionX += (-dz / len) * side;
                this.motionZ += (dx / len) * side;
            }
            activarBloqueo(15);
        }
        return hit;
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        if (estaMuerto() || target == null) return;
        ItemStack arco = equipo.getStackInSlot(4);
        if (arco.isEmpty()) return;
        EntityArrow flecha = EquipmentScanner.crearFlechaEncantada(this.world, this, arco);
        double dx = target.posX - this.posX;
        double dy = target.getEntityBoundingBox().minY + (double) (target.height / 3.0F) - flecha.posY;
        double dz = target.posZ - this.posZ;
        double distH = (double) MathHelper.sqrt(dx * dx + dz * dz);
        flecha.shoot(dx, dy + distH * 0.20000000298023224D, dz, 1.6F, (float) (14 - this.world.getDifficulty().getDifficultyId() * 4));
        this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
        this.world.spawnEntity(flecha);
        EquipmentScanner.consumirUnaFlecha(this, arco);
        arco.damageItem(1, this);
    }

    @Override
    public void setSwingingArms(boolean swingingArms) {
        this.dataManager.set(APUNTANDO_ARCO, swingingArms);
    }

    @Override
    public void setAttackTarget(EntityLivingBase entitylivingbaseIn) {
        if (estaMuerto() || getModo() == 1 || entitylivingbaseIn instanceof EntityPlayer || entitylivingbaseIn instanceof EntitySeguidor) return;
        super.setAttackTarget(entitylivingbaseIn);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (estaMuerto()) return false;
        if (isDurmiendo()) despertar();
        if (source.getTrueSource() instanceof EntityPlayer && esDueno((EntityPlayer) source.getTrueSource())) {
            return false;
        }
        if (tieneEscudoEquipado() && !source.isUnblockable()) {
            activarBloqueo(25);
            this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            if (source.getTrueSource() instanceof EntityLivingBase) {
                EntityLivingBase atacante = (EntityLivingBase) source.getTrueSource();
                atacante.knockBack(this, 0.5F, this.posX - atacante.posX, this.posZ - atacante.posZ);
            }
            return false;
        }
        if (this.getHealth() - amount <= 0.0F && isContratado()) {
            this.setHealth(1.0F);
            this.dataManager.set(TICKS_MUERTO, 200);
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            EntityPlayer dueno = getDueno();
            if (dueno != null && !world.isRemote) {
                enviarMensaje(dueno, "msg.seguidorpro.caido", this.getCustomNameTag());
            }
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote) return;

        sincronizarEquipoVisible();
        BaublesScanner.actualizarEfectosBaubles(this);

        if (ticksBloqueando > 0) {
            ticksBloqueando--;
            if (ticksBloqueando == 0) this.dataManager.set(BLOQUEANDO, false);
        }
        if (cooldownArco > 0) cooldownArco--;
        if (cooldownComidaDueno > 0) cooldownComidaDueno--;

        int muertos = getTicksMuerto();
        if (muertos > 0) {
            this.motionX = 0;
            this.motionZ = 0;
            this.setAttackTarget(null);
            this.dataManager.set(TICKS_MUERTO, muertos - 1);
            if (this.ticksExisted % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(2.0F);
            }
            if (muertos - 1 == 0 || this.getHealth() >= this.getMaxHealth()) {
                this.dataManager.set(TICKS_MUERTO, 0);
                this.setHealth(this.getMaxHealth());
                EntityPlayer dueno = getDueno();
                if (dueno != null) {
                    enviarMensaje(dueno, "msg.seguidorpro.recuperado", this.getCustomNameTag());
                }
            }
            return;
        }

        EntityPlayer dueno = getDueno();
        if (dueno != null) {
            this.setSneaking(dueno.isSneaking());
            if (dueno.isPlayerSleeping() && !isDurmiendo() && getModo() != 1) {
                intentarDormir(dueno);
            } else if (!dueno.isPlayerSleeping() && isDurmiendo() && this.getHealth() >= this.getMaxHealth()) {
                despertar();
            }
        }

        if (isDurmiendo()) {
            this.motionX = 0;
            this.motionZ = 0;
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            if (this.ticksExisted % 20 == 0) {
                if (this.getHealth() < this.getMaxHealth()) {
                    this.heal(2.0F);
                } else if (dueno == null || !dueno.isPlayerSleeping()) {
                    despertar();
                }
            }
            return;
        }

        if (ticksComiendo > 0) {
            ticksComiendo--;
            if (this.ticksExisted % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
                this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.7F, 1.0F);
            }
            if (ticksComiendo == 0 && !comidaEnUso.isEmpty()) {
                if (comidaEnUso.getItem() instanceof ItemFood) {
                    int healAmt = ((ItemFood) comidaEnUso.getItem()).getHealAmount(comidaEnUso);
                    this.heal(Math.max(2.0F, healAmt));
                }
                comidaEnUso = ItemStack.EMPTY;
                sincronizarEquipoVisible();
            }
            return;
        }

        if (this.getHealth() < this.getMaxHealth() * 0.75F && this.getAttackTarget() == null) {
            if (!intentarComer()) {
                intentarDormir(dueno);
            }
        }

        if (this.ticksExisted % 40 == 0) {
            EquipmentScanner.equiparMejorArmadura(this);
            organizarInventario();
        }

        if (this.getAttackTarget() != null && getModo() != 1) {
            EntityLivingBase target = this.getAttackTarget();
            double distSq = this.getDistanceSq(target);
            boolean lejosOVolando = distSq > 36.0D || !target.onGround;
            if (lejosOVolando && EquipmentScanner.tieneFlechasDisponibles(this) && EquipmentScanner.equiparMejorArco(this)) {
                this.setSwingingArms(true);
                this.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
                this.getNavigator().clearPath();
                if (cooldownArco == 0) {
                    attackEntityWithRangedAttack(target, 1.0F);
                    cooldownArco = 25;
                }
            } else {
                this.setSwingingArms(false);
                EquipmentScanner.equiparMejorArmaYEscudo(this);
            }
        } else {
            this.setSwingingArms(false);
        }

        recogerObjetosCercanos(dueno);

        if (isContratado() && dueno != null) {
            if (this.ticksExisted % 20 == 0) {
                MascotaScanner.revisarMascotas(this);
                WolfCompanionScanner.actualizarLobos(this, dueno);
                if (dueno.getFoodStats().getFoodLevel() <= 14 && cooldownComidaDueno == 0) {
                    darComidaADueno(dueno);
                }
            }

            int modo = getModo();
            if (modo == 1) {
                this.setAttackTarget(null);
                this.getNavigator().clearPath();
                this.motionX = 0;
                this.motionZ = 0;
                return;
            }

            if (modo == 0) {
                seguirConEscape(dueno);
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

    private void seguirConEscape(EntityPlayer dueno) {
        double dist = this.getDistanceSq(dueno);
        if (dist > 625.0D) {
            this.setPositionAndUpdate(dueno.posX, dueno.posY, dueno.posZ);
            ticksAtascado = 0;
            return;
        }
        if (dist > 12.0D && this.getAttackTarget() == null) {
            boolean ok = this.getNavigator().tryMoveToEntityLiving(dueno, 1.25D);
            Path path = this.getNavigator().getPath();
            if (!ok || path == null || path.isFinished()) {
                ticksAtascado++;
            } else {
                ticksAtascado = 0;
            }
            if (ticksAtascado >= 25) {
                BlockPos obstaculo = buscarObstaculoEscapeLocal(dueno);
                if (obstaculo != null) {
                    IBlockState st = world.getBlockState(obstaculo);
                    EquipmentScanner.equiparMejorPicoParaBloque(this, st);
                    this.getLookHelper().setLookPosition(obstaculo.getX() + 0.5D, obstaculo.getY() + 0.5D, obstaculo.getZ() + 0.5D, 30.0F, 30.0F);
                    this.swingArm(EnumHand.MAIN_HAND);
                    world.destroyBlock(obstaculo, true);
                    equipo.getStackInSlot(4).damageItem(1, this);
                }
                ticksAtascado = 10;
            }
        } else {
            ticksAtascado = 0;
        }
    }

    private BlockPos buscarObstaculoEscapeLocal(EntityPlayer dueno) {
        double dx = dueno.posX - this.posX;
        double dz = dueno.posZ - this.posZ;
        EnumFacing dir = EnumFacing.getFacingFromVector((float) dx, 0.0F, (float) dz);
        BlockPos base = this.getPosition().offset(dir);
        BlockPos[] candidatos = new BlockPos[] {
            base.up(),
            base,
            this.getPosition().up(2),
            base.up(2)
        };
        for (BlockPos p : candidatos) {
            IBlockState st = world.getBlockState(p);
            if (!world.isAirBlock(p) && st.getBlockHardness(world, p) >= 0.0F && st.getMaterial().blocksMovement()) {
                return p;
            }
        }
        return null;
    }

    private void recogerObjetosCercanos(EntityPlayer dueno) {
        AxisAlignedBB boxSeg = this.getEntityBoundingBox().grow(5.0D);
        List<EntityXPOrb> orbes = this.world.getEntitiesWithinAABB(EntityXPOrb.class, boxSeg);
        for (EntityXPOrb orb : orbes) {
            if (!orb.isDead) {
                ganarXP(orb.getXpValue());
                orb.setDead();
            }
        }
        List<EntityItem> itemsSeg = this.world.getEntitiesWithinAABB(EntityItem.class, boxSeg);
        for (EntityItem it : itemsSeg) {
            if (!it.isDead && !it.cannotPickup()) {
                if (this.getDistanceSq(it) <= 4.0D) {
                    ItemStack st = it.getItem();
                    ItemStack sobrante = guardarEnMochila(st.copy());
                    if (sobrante.isEmpty()) it.setDead();
                    else it.setItem(sobrante);
                } else if (this.getAttackTarget() == null && getModo() == 0) {
                    this.getNavigator().tryMoveToEntityLiving(it, 1.15D);
                }
            }
        }
        if (dueno != null && this.getAttackTarget() == null && getModo() == 0) {
            AxisAlignedBB boxDueno = dueno.getEntityBoundingBox().grow(5.0D);
            List<EntityItem> itemsDueno = this.world.getEntitiesWithinAABB(EntityItem.class, boxDueno);
            for (EntityItem it : itemsDueno) {
                if (!it.isDead && !it.cannotPickup()) {
                    if (this.getDistanceSq(it) <= 4.0D) {
                        ItemStack sobrante = guardarEnMochila(it.getItem().copy());
                        if (sobrante.isEmpty()) it.setDead();
                        else it.setItem(sobrante);
                    } else {
                        this.getNavigator().tryMoveToEntityLiving(it, 1.15D);
                        break;
                    }
                }
            }
        }
    }

    private void darComidaADueno(EntityPlayer dueno) {
        ItemStack comida = ItemStack.EMPTY;
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                comida = st.splitStack(1);
                break;
            }
        }
        if (comida.isEmpty()) {
            comida = UsefulBackpacksScanner.extraerComidaDeMochilas(this);
        }
        if (!comida.isEmpty()) {
            EntityItem drop = new EntityItem(world, this.posX, this.posY + 1.2D, this.posZ, comida);
            double dx = dueno.posX - this.posX;
            double dz = dueno.posZ - this.posZ;
            double d = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
            drop.motionX = (dx / d) * 0.35D;
            drop.motionY = 0.25D;
            drop.motionZ = (dz / d) * 0.35D;
            drop.setPickupDelay(10);
            world.spawnEntity(drop);
            cooldownComidaDueno = 100;
            enviarMensaje(dueno, "msg.seguidorpro.comida_dueno", this.getCustomNameTag());
        }
    }

    private boolean intentarComer() {
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                comidaEnUso = st.splitStack(1);
                ticksComiendo = 24;
                this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, comidaEnUso);
                return true;
            }
        }
        ItemStack deMochila = UsefulBackpacksScanner.extraerComidaDeMochilas(this);
        if (!deMochila.isEmpty()) {
            comidaEnUso = deMochila;
            ticksComiendo = 24;
            this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, comidaEnUso);
            return true;
        }
        return false;
    }

    private void intentarDormir(EntityPlayer dueno) {
        BlockPos cama = camaHogar;
        if (cama == null || !(world.getBlockState(cama).getBlock() instanceof BlockBed)) {
            cama = HogarScanner.buscarCamaEnHogar(world, this.getPosition(), 16);
        }
        if (cama != null && world.getBlockState(cama).getBlock() instanceof BlockBed) {
            if (this.getDistanceSq(cama) > 4.0D) {
                this.getNavigator().tryMoveToXYZ(cama.getX() + 0.5D, cama.getY(), cama.getZ() + 0.5D, 1.1D);
            } else {
                this.dataManager.set(DURMIENDO, true);
                this.setPositionAndUpdate(cama.getX() + 0.5D, cama.getY() + 0.56D, cama.getZ() + 0.5D);
                if (dueno != null) {
                    enviarMensaje(dueno, "msg.seguidorpro.durmiendo", this.getCustomNameTag());
                }
            }
        }
    }

    private void despertar() {
        this.dataManager.set(DURMIENDO, false);
    }

    public boolean isDurmiendo() {
        return this.dataManager.get(DURMIENDO);
    }

    public boolean isBloqueando() {
        return this.dataManager.get(BLOQUEANDO);
    }

    public boolean isApuntandoArco() {
        return this.dataManager.get(APUNTANDO_ARCO);
    }

    public boolean tieneEscudoEquipado() {
        return equipo.getStackInSlot(5).getItem() instanceof ItemShield || equipo.getStackInSlot(4).getItem() instanceof ItemShield;
    }

    private void activarBloqueo(int ticks) {
        this.ticksBloqueando = ticks;
        this.dataManager.set(BLOQUEANDO, true);
    }

    public void iniciarMineria(EntityPlayer player) {
        if (!EquipmentScanner.tienePicoEnInventario(this)) {
            UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(this, 1);
        }
        if (!EquipmentScanner.tienePicoEnInventario(this)) {
            enviarMensaje(player, "msg.seguidorpro.sin_pico", this.getCustomNameTag());
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.ticksPicando = 0;
        setModo(4);
        enviarMensaje(player, "msg.seguidorpro.minando", this.getCustomNameTag());
    }

    public void iniciarTala(EntityPlayer player) {
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(this, 2);
        }
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            enviarMensaje(player, "msg.seguidorpro.sin_hacha", this.getCustomNameTag());
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.ticksPicando = 0;
        setModo(5);
        enviarMensaje(player, "msg.seguidorpro.talando", this.getCustomNameTag());
    }

    private void ejecutarMineria() {
        if (!EquipmentScanner.tienePicoEnInventario(this)) {
            UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(this, 1);
        }
        if (!EquipmentScanner.tienePicoEnInventario(this)) {
            EntityPlayer dueno = getDueno();
            if (dueno != null) enviarMensaje(dueno, "msg.seguidorpro.sin_pico", this.getCustomNameTag());
            setModo(0);
            return;
        }

        if (objetivoBloque == null || !ModBlockScanner.esMineral(world, objetivoBloque)) {
            ticksPicando = 0;
            objetivoBloque = buscarBloqueCercano(true, 6);
            if (objetivoBloque == null) {
                objetivoBloque = buscarBloqueCercano(true, 50);
            }
            if (objetivoBloque == null) {
                EntityPlayer dueno = getDueno();
                if (dueno != null) enviarMensaje(dueno, "msg.seguidorpro.fin_mineria", this.getCustomNameTag());
                setModo(0);
                return;
            }
        }

        IBlockState st = world.getBlockState(objetivoBloque);
        EquipmentScanner.equiparMejorPicoParaBloque(this, st);

        if (this.getDistanceSq(objetivoBloque) > 12.25D) {
            ticksPicando = 0;
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            if (ticksPicando == 0) {
                ticksNecesariosPicado = Math.max(8, EquipmentScanner.obtenerTicksPicado(this, world, objetivoBloque));
            }
            ticksPicando++;
            if (ticksPicando % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
                if (this.world instanceof WorldServer) {
                    ((WorldServer) this.world).spawnParticle(EnumParticleTypes.BLOCK_CRACK,
                        objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D,
                        4, 0.2D, 0.2D, 0.2D, 0.05D, Block.getStateId(st));
                }
            }
            if (ticksPicando >= ticksNecesariosPicado) {
                world.destroyBlock(objetivoBloque, true);
                equipo.getStackInSlot(4).damageItem(1, this);
                objetivoBloque = null;
                ticksPicando = 0;
            }
        }
    }

    private void ejecutarTala() {
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            UsefulBackpacksScanner.extraerHerramientaOArmaDeMochilas(this, 2);
        }
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            EntityPlayer dueno = getDueno();
            if (dueno != null) enviarMensaje(dueno, "msg.seguidorpro.sin_hacha", this.getCustomNameTag());
            setModo(0);
            return;
        }

        if (objetivoBloque == null || !ModBlockScanner.esTroncoNatural(world, objetivoBloque)) {
            ticksPicando = 0;
            BlockPos encontrado = buscarBloqueCercanoDesde(this.getPosition(), false, 12);
            if (encontrado == null) {
                encontrado = buscarBloqueCercano(false, 35);
            }
            if (encontrado == null) {
                EntityPlayer dueno = getDueno();
                if (dueno != null) enviarMensaje(dueno, "msg.seguidorpro.fin_tala", this.getCustomNameTag());
                setModo(0);
                return;
            }
            objetivoBloque = ModBlockScanner.obtenerTroncoBase(world, encontrado);
        }

        if (this.getDistanceSq(objetivoBloque) > 12.25D) {
            ticksPicando = 0;
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            ticksPicando++;
            if (ticksPicando % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
                if (this.world instanceof WorldServer) {
                    IBlockState st = world.getBlockState(objetivoBloque);
                    ((WorldServer) this.world).spawnParticle(EnumParticleTypes.BLOCK_CRACK,
                        objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D,
                        4, 0.2D, 0.2D, 0.2D, 0.05D, Block.getStateId(st));
                }
            }
            if (ticksPicando >= 14) {
                talarArbolCompleto(objetivoBloque);
                objetivoBloque = null;
                ticksPicando = 0;
            }
        }
    }

    private void talarArbolCompleto(BlockPos inicio) {
        Queue<BlockPos> cola = new LinkedList<BlockPos>();
        Set<BlockPos> visitados = new HashSet<BlockPos>();
        cola.add(inicio);
        visitados.add(inicio);
        int talados = 0;

        while (!cola.isEmpty() && talados < 250) {
            BlockPos actual = cola.poll();
            boolean esTronco = ModBlockScanner.esTroncoNatural(world, actual);
            boolean esHoja = esArbolValidoLocal(world, actual);
            if (esTronco || esHoja) {
                world.destroyBlock(actual, true);
                if (esTronco) equipo.getStackInSlot(4).damageItem(1, this);
                talados++;
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dy = -1; dy <= 2; dy++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            BlockPos vecino = actual.add(dx, dy, dz);
                            if (!visitados.contains(vecino) && (ModBlockScanner.esTroncoNatural(world, vecino) || esArbolValidoLocal(world, vecino))) {
                                visitados.add(vecino);
                                cola.add(vecino);
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean esArbolValidoLocal(World w, BlockPos pos) {
        if (w == null || pos == null || w.isAirBlock(pos)) return false;
        IBlockState st = w.getBlockState(pos);
        Block b = st.getBlock();
        if (b instanceof BlockPlanks || b instanceof BlockDoor) return false;
        if (b instanceof BlockLeaves || b.isLeaves(st, w, pos)) return true;
        return false;
    }

    private BlockPos buscarBloqueCercano(boolean buscarMineral, int radioHorizontal) {
        BlockPos origen = puntoBase != null ? puntoBase : this.getPosition();
        return buscarBloqueCercanoDesde(origen, buscarMineral, radioHorizontal);
    }

    private BlockPos buscarBloqueCercanoDesde(BlockPos origen, boolean buscarMineral, int radioHorizontal) {
        BlockPos mejor = null;
        double mejorDist = Double.MAX_VALUE;
        int minY = buscarMineral ? Math.max(1, origen.getY() - 35) : Math.max(1, origen.getY() - 5);
        int maxY = buscarMineral ? Math.min(255, origen.getY() + 20) : Math.min(255, origen.getY() + 25);
        int step = radioHorizontal <= 12 ? 1 : 2;

        for (int x = -radioHorizontal; x <= radioHorizontal; x += step) {
            for (int z = -radioHorizontal; z <= radioHorizontal; z += step) {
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

    public void organizarInventario() {
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack a = mochila.getStackInSlot(i);
            if (a.isEmpty() || a.getCount() >= a.getMaxStackSize()) continue;
            for (int j = i + 1; j < mochila.getSizeInventory(); j++) {
                ItemStack b = mochila.getStackInSlot(j);
                if (!b.isEmpty() && a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b)) {
                    int mover = Math.min(a.getMaxStackSize() - a.getCount(), b.getCount());
                    a.grow(mover);
                    b.shrink(mover);
                    if (a.getCount() >= a.getMaxStackSize()) break;
                }
            }
        }
        for (int i = 0; i < mochila.getSizeInventory() - 1; i++) {
            for (int j = i + 1; j < mochila.getSizeInventory(); j++) {
                ItemStack a = mochila.getStackInSlot(i);
                ItemStack b = mochila.getStackInSlot(j);
                if (EquipmentScanner.prioridadOrden(b) < EquipmentScanner.prioridadOrden(a)) {
                    mochila.setInventorySlotContents(i, b);
                    mochila.setInventorySlotContents(j, a);
                }
            }
        }
    }

    public ItemStack guardarEnMochila(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return ItemStack.EMPTY;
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
                return ItemStack.EMPTY;
            }
        }

        ItemStack sobrante = guardarEnMochilasLocal(stack);
        EntityPlayer dueno = getDueno();
        if (sobrante.getCount() < stack.getCount()) {
            if (!avisoMochilaUsada && dueno != null) {
                enviarMensaje(dueno, "msg.seguidorpro.usando_mochila", this.getCustomNameTag());
                avisoMochilaUsada = true;
            }
        }
        if (!sobrante.isEmpty() && !avisoMochilaLlena && dueno != null) {
            enviarMensaje(dueno, "msg.seguidorpro.mochilas_llenas", this.getCustomNameTag());
            avisoMochilaLlena = true;
        }
        return sobrante;
    }

    private ItemStack guardarEnMochilasLocal(ItemStack stack) {
        ItemStack restante = stack.copy();
        InventoryBasic[] invs = new InventoryBasic[] { equipo, baublesInv, mochila };
        for (InventoryBasic inv : invs) {
            for (int s = 0; s < inv.getSizeInventory(); s++) {
                ItemStack itemMochila = inv.getStackInSlot(s);
                if (!itemMochila.isEmpty() && UsefulBackpacksScanner.esMochilaUseful(itemMochila)) {
                    IItemHandler handler = itemMochila.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                    if (handler != null) {
                        for (int i = 0; i < handler.getSlots(); i++) {
                            restante = handler.insertItem(i, restante, false);
                            if (restante.isEmpty()) break;
                        }
                        NBTTagCompound tag = itemMochila.hasTagCompound() ? itemMochila.getTagCompound() : new NBTTagCompound();
                        NBTTagList lista = new NBTTagList();
                        for (int i = 0; i < handler.getSlots(); i++) {
                            ItemStack st = handler.getStackInSlot(i);
                            if (!st.isEmpty()) {
                                NBTTagCompound itemTag = new NBTTagCompound();
                                itemTag.setByte("Slot", (byte) i);
                                st.writeToNBT(itemTag);
                                lista.appendTag(itemTag);
                            }
                        }
                        tag.setTag("Inventory", lista);
                        tag.setTag("Items", lista.copy());
                        itemMochila.setTagCompound(tag);
                        if (restante.isEmpty()) return ItemStack.EMPTY;
                    }
                }
            }
        }
        return restante;
    }

    public void asignarHogar(EntityPlayer player) {
        BlockPos encontrada = HogarScanner.buscarCamaEnHogar(this.world, this.getPosition(), 20);
        if (encontrada != null) {
            this.camaHogar = encontrada;
            this.puntoBase = encontrada;
            setModo(3);
            enviarMensaje(player, "msg.seguidorpro.hogar_ok", this.getCustomNameTag(), String.valueOf(encontrada.getX()), String.valueOf(encontrada.getY()), String.valueOf(encontrada.getZ()));
        } else {
            enviarMensaje(player, "msg.seguidorpro.hogar_fail", this.getCustomNameTag());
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
                enviarMensaje(dueno, "msg.seguidorpro.nivel_up", this.getCustomNameTag(), String.valueOf(nuevoNivel));
            }
        }
    }

    private void enviarMensaje(EntityPlayer player, String key, Object... args) {
        if (player == null || world.isRemote) return;
        String base = LangHelper.tr("es", key);
        if (args != null && args.length > 0) {
            try {
                base = String.format(base, args);
            } catch (Exception ignored) {
                StringBuilder sb = new StringBuilder(base);
                for (Object a : args) sb.append(" ").append(a);
                base = sb.toString();
            }
        }
        player.sendMessage(new TextComponentString(base));
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (hand == EnumHand.MAIN_HAND) {
            if (estaMuerto()) return true;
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
                    enviarMensaje(player, "msg.seguidorpro.otro_jugador");
                }
                return true;
            }
            if (player.isSneaking()) {
                if (!world.isRemote) {
                    int siguienteModo = (getModo() + 1) % 3;
                    setModo(siguienteModo);
                    String keyModo = siguienteModo == 0 ? "msg.seguidorpro.modo_seguir" : (siguienteModo == 1 ? "msg.seguidorpro.modo_quieto" : "msg.seguidorpro.modo_patrullar");
                    enviarMensaje(player, keyModo, this.getCustomNameTag());
                }
                return true;
            }
            player.openGui(SeguidorMod.instance, 1, world, this.getEntityId(), 0, 0);
            return true;
        }
        return super.processInteract(player, hand);
    }

    public boolean estaMuerto() { return getTicksMuerto() > 0; }
    public int getTicksMuerto() { return this.dataManager.get(TICKS_MUERTO); }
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
        String nom = getDuenoNombre();
        if (nom != null && !nom.isEmpty()) {
            return this.world.getPlayerEntityByName(nom);
        }
        return null;
    }

    public boolean esDueno(EntityPlayer player) {
        if (player == null) return false;
        UUID id = getDuenoUUID();
        if (id != null && id.equals(player.getUniqueID())) return true;
        String nom = getDuenoNombre();
        return nom != null && !nom.isEmpty() && nom.equalsIgnoreCase(player.getName());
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
        if (modo == 1) {
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            this.motionX = 0;
            this.motionZ = 0;
        } else if (modo == 2) {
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
        compound.setInteger("TicksMuerto", getTicksMuerto());
        UUID id = getDuenoUUID();
        if (id != null) compound.setUniqueId("Dueno", id);
        compound.setString("DuenoNombre", getDuenoNombre());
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
        this.dataManager.set(TICKS_MUERTO, compound.getInteger("TicksMuerto"));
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
