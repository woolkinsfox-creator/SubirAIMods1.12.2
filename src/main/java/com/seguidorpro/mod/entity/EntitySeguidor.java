package com.seguidorpro.mod.entity;

import com.google.common.base.Optional;
import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.client.LangHelper;
import com.seguidorpro.mod.compat.BaublesScanner;
import com.seguidorpro.mod.compat.EquipmentScanner;
import com.seguidorpro.mod.compat.EscapeMiningHelper;
import com.seguidorpro.mod.compat.MascotaScanner;
import com.seguidorpro.mod.compat.ModBlockScanner;
import com.seguidorpro.mod.compat.UsefulBackpacksScanner;
import com.seguidorpro.mod.compat.WolfCompanionScanner;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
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
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import java.util.*;

public class EntitySeguidor extends EntityCreature {
    private static final DataParameter<Boolean> CONTRATADO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> MODO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> MODELO_SLIM = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Optional<UUID>> DUENO_UUID = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.OPTIONAL_UNIQUE_ID);
    private static final DataParameter<String> DUENO_NOMBRE = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.STRING);
    private static final DataParameter<Integer> NIVEL_XP = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> RECUPERANDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> DURMIENDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> BLOQUEANDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);

    public final InventoryBasic mochila = new InventoryBasic("Mochila", false, 36);
    public final InventoryBasic equipo = new InventoryBasic("Equipo", false, 6);
    public final InventoryBasic baublesInv = new InventoryBasic("Baubles", false, 7);

    private BlockPos puntoBase;
    private BlockPos camaHogar;
    private BlockPos camaActual;
    private BlockPos objetivoBloque;
    private int ticksPicando = 0;
    private int ticksNecesariosPicado = 20;
    private int xpAcumulada = 0;
    private int cooldownComer = 0;
    private int cooldownArco = 0;
    private int cooldownDarComida = 0;
    private int cooldownEscape = 0;
    private ItemStack comidaEnMano = ItemStack.EMPTY;
    private int ticksComiendo = 0;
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
        if (ticksComiendo > 0 && !comidaEnMano.isEmpty()) {
            this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, comidaEnMano);
        } else {
            this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, equipo.getStackInSlot(4));
        }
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
        this.dataManager.register(DURMIENDO, false);
        this.dataManager.register(BLOQUEANDO, false);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.2D, false) {
            @Override
            public boolean shouldExecute() {
                if (estaRecuperando() || estaDurmiendo() || getModo() == 1) return false;
                EntityLivingBase target = EntitySeguidor.this.getAttackTarget();
                if (target != null && EquipmentScanner.tieneFlechasDisponibles(EntitySeguidor.this)) {
                    double d = EntitySeguidor.this.getDistanceSq(target);
                    if (d > 36.0D || !target.onGround) return false;
                }
                return super.shouldExecute();
            }
        });
        this.tasks.addTask(3, new EntityAIWanderAvoidWater(this, 0.8D) {
            @Override
            public boolean shouldExecute() {
                if (estaRecuperando() || estaDurmiendo() || getModo() == 1 || getModo() == 4 || getModo() == 5) return false;
                return super.shouldExecute();
            }
        });
        this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityLiving>(this, EntityLiving.class, true) {
            @Override
            public boolean shouldExecute() {
                if (estaRecuperando() || estaDurmiendo() || getModo() == 1) return false;
                return super.shouldExecute();
            }

            @Override
            protected boolean isSuitableTarget(EntityLivingBase target, boolean includeInvincibles) {
                if (target == null || estaRecuperando() || estaDurmiendo() || getModo() == 1) return false;
                if (!(target instanceof IMob)) return false;
                if (target instanceof EntityPlayer || target instanceof EntitySeguidor) return false;
                return super.isSuitableTarget(target, includeInvincibles);
            }
        });
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        if (estaRecuperando() || estaDurmiendo() || getModo() == 1) return false;
        EquipmentScanner.equiparMejorArmaYEscudo(this);
        sincronizarEquipoVisible();
        this.swingArm(EnumHand.MAIN_HAND);
        float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        ItemStack arma = equipo.getStackInSlot(4);
        if (!arma.isEmpty() && entityIn instanceof EntityLivingBase) {
            dmg += EnchantmentHelper.getModifierForCreature(arma, ((EntityLivingBase) entityIn).getCreatureAttribute());
        }
        return entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
    }

    @Override
    public void setAttackTarget(EntityLivingBase entitylivingbaseIn) {
        if (estaRecuperando() || estaDurmiendo() || getModo() == 1 || entitylivingbaseIn instanceof EntityPlayer || entitylivingbaseIn instanceof EntitySeguidor) {
            super.setAttackTarget(null);
            return;
        }
        super.setAttackTarget(entitylivingbaseIn);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (estaRecuperando()) return false;
        if (estaDurmiendo()) despertar();

        if (source.getTrueSource() instanceof EntityPlayer && esDueno((EntityPlayer) source.getTrueSource())) {
            return false;
        }

        if (tieneEscudoEquipado() && !source.isUnblockable()) {
            Entity atacante = source.getTrueSource();
            if (atacante != null) {
                this.faceEntity(atacante, 30.0F, 30.0F);
                this.dataManager.set(BLOQUEANDO, true);
                this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0F, 0.9F + rand.nextFloat() * 0.2F);
                if (atacante instanceof EntityLivingBase) {
                    ((EntityLivingBase) atacante).knockBack(this, 0.45F, this.posX - atacante.posX, this.posZ - atacante.posZ);
                }
                double lado = rand.nextBoolean() ? 1.0D : -1.0D;
                this.motionX += -MathHelper.sin(this.rotationYaw * 0.017453292F + (float)(lado * 1.57F)) * 0.35D;
                this.motionZ += MathHelper.cos(this.rotationYaw * 0.017453292F + (float)(lado * 1.57F)) * 0.35D;
                return false;
            }
        }

        if (this.getHealth() - amount <= 1.0F && isContratado()) {
            this.setHealth(1.0F);
            this.dataManager.set(RECUPERANDO, true);
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            enviarMensajeDueno("msg.seguidorpro.recovering", this.getCustomNameTag());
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

        if (this.ticksExisted % 40 == 0) {
            EquipmentScanner.equiparMejorArmadura(this);
            organizarInventario();
        }

        EntityPlayer dueno = getDueno();
        if (dueno != null) {
            this.setSneaking(dueno.isSneaking() && !estaDurmiendo());
            if (dueno.isPlayerSleeping() && !estaDurmiendo() && !estaRecuperando()) {
                intentarDormirCerca(dueno.getPosition(), true);
            } else if (!dueno.isPlayerSleeping() && estaDurmiendo() && this.getHealth() >= this.getMaxHealth()) {
                despertar();
            }
        }

        if (estaDurmiendo()) {
            this.motionX = 0;
            this.motionZ = 0;
            this.getNavigator().clearPath();
            if (camaActual != null) {
                this.setPosition(camaActual.getX() + 0.5D, camaActual.getY() + 0.56D, camaActual.getZ() + 0.5D);
            }
            if (this.ticksExisted % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(2.0F);
                if (this.getHealth() >= this.getMaxHealth() && (dueno == null || !dueno.isPlayerSleeping())) {
                    despertar();
                }
            }
            return;
        }

        if (estaRecuperando()) {
            this.motionX = 0;
            this.motionZ = 0;
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            if (this.ticksExisted % 20 == 0) {
                this.heal(1.5F);
                if (this.getHealth() >= this.getMaxHealth()) {
                    this.dataManager.set(RECUPERANDO, false);
                    enviarMensajeDueno("msg.seguidorpro.recovered", this.getCustomNameTag());
                }
            }
            return;
        }

        manejarCombateTactico();
        manejarComidaYCuracion(dueno);
        recogerObjetosYOrbes(dueno);

        if (isContratado() && dueno != null) {
            if (this.ticksExisted % 20 == 0) {
                MascotaScanner.revisarMascotas(this);
                WolfCompanionScanner.gestionarLobos(this, dueno, getModo() == 1);
            }

            int modo = getModo();
            if (modo == 1) {
                this.setAttackTarget(null);
                this.getNavigator().clearPath();
                this.motionX = 0;
                this.motionZ = 0;
            } else if (modo == 0) {
                double dist = this.getDistanceSq(dueno);
                if (dist > 400.0D) {
                    this.setPositionAndUpdate(dueno.posX, dueno.posY, dueno.posZ);
                } else if (dist > 16.0D && this.getAttackTarget() == null) {
                    boolean movio = this.getNavigator().tryMoveToEntityLiving(dueno, 1.25D);
                    if (!movio && cooldownEscape <= 0) {
                        BlockPos bloqueEscape = EscapeMiningHelper.buscarBloqueEscape(this, dueno);
                        if (bloqueEscape != null) {
                            EscapeMiningHelper.picarBloqueEscape(this, bloqueEscape);
                            cooldownEscape = 15;
                        }
                    }
                }
                if (cooldownEscape > 0) cooldownEscape--;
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

    private void manejarCombateTactico() {
        EntityLivingBase target = this.getAttackTarget();
        if (cooldownArco > 0) cooldownArco--;

        if (target != null && target.isEntityAlive() && getModo() != 1) {
            double distSq = this.getDistanceSq(target);
            boolean enemigoLejosOVolando = distSq > 36.0D || !target.onGround;

            if (enemigoLejosOVolando && EquipmentScanner.tieneFlechasDisponibles(this)) {
                EquipmentScanner.equiparMejorArco(this);
                sincronizarEquipoVisible();
                this.getNavigator().clearPath();
                this.faceEntity(target, 30.0F, 30.0F);
                this.dataManager.set(BLOQUEANDO, true);

                if (cooldownArco <= 0 && this.canEntityBeSeen(target)) {
                    ItemStack arco = equipo.getStackInSlot(4);
                    EntityArrow flecha = EquipmentScanner.crearFlechaEncantada(world, this, arco);
                    double dx = target.posX - this.posX;
                    double dy = target.getEntityBoundingBox().minY + (double)(target.height / 3.0F) - flecha.posY;
                    double dz = target.posZ - this.posZ;
                    double horiz = MathHelper.sqrt(dx * dx + dz * dz);
                    flecha.shoot(dx, dy + horiz * 0.2D, dz, 1.6F, 2.0F);
                    this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                    this.world.spawnEntity(flecha);
                    EquipmentScanner.consumirUnaFlecha(this, arco);
                    cooldownArco = 28;
                    this.dataManager.set(BLOQUEANDO, false);
                }
                return;
            } else {
                EquipmentScanner.equiparMejorArmaYEscudo(this);
            }
        }

        if (tieneEscudoEquipado()) {
            List<EntityArrow> flechas = this.world.getEntitiesWithinAABB(EntityArrow.class, this.getEntityBoundingBox().grow(3.5D));
            boolean peligro = (target != null && this.getDistanceSq(target) < 16.0D);
            for (EntityArrow f : flechas) {
                if (f.shootingEntity != this && (f.motionX * f.motionX + f.motionY * f.motionY + f.motionZ * f.motionZ) > 0.05D) {
                    peligro = true;
                    f.setDead();
                    this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    break;
                }
            }
            this.dataManager.set(BLOQUEANDO, peligro);
        } else {
            this.dataManager.set(BLOQUEANDO, false);
        }
    }

    private void manejarComidaYCuracion(EntityPlayer dueno) {
        if (cooldownComer > 0) cooldownComer--;
        if (cooldownDarComida > 0) cooldownDarComida--;

        if (ticksComiendo > 0) {
            ticksComiendo--;
            if (this.ticksExisted % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
                this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.PLAYERS, 0.7F, 1.0F);
            }
            if (ticksComiendo == 0 && !comidaEnMano.isEmpty()) {
                if (comidaEnMano.getItem() instanceof ItemFood) {
                    int healAmt = ((ItemFood) comidaEnMano.getItem()).getHealAmount(comidaEnMano);
                    this.heal(Math.max(2.0F, healAmt));
                }
                comidaEnMano = ItemStack.EMPTY;
                sincronizarEquipoVisible();
            }
            return;
        }

        if (dueno != null && dueno.getFoodStats().getFoodLevel() <= 14 && cooldownDarComida <= 0 && this.getDistanceSq(dueno) <= 64.0D) {
            ItemStack comida = extraerComidaInterna();
            if (!comida.isEmpty()) {
                EntityItem drop = new EntityItem(world, this.posX, this.posY + 1.2D, this.posZ, comida);
                double dx = dueno.posX - this.posX;
                double dz = dueno.posZ - this.posZ;
                double dist = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
                drop.motionX = (dx / dist) * 0.35D;
                drop.motionY = 0.25D;
                drop.motionZ = (dz / dist) * 0.35D;
                drop.setNoPickupDelay();
                this.world.spawnEntity(drop);
                this.swingArm(EnumHand.MAIN_HAND);
                enviarMensajeDueno("msg.seguidorpro.gave_food", this.getCustomNameTag());
                cooldownDarComida = 100;
            }
        }

        if (this.getHealth() < this.getMaxHealth() - 2.0F && cooldownComer <= 0) {
            ItemStack comida = extraerComidaInterna();
            if (!comida.isEmpty()) {
                comidaEnMano = comida;
                ticksComiendo = 24;
                cooldownComer = 60;
                sincronizarEquipoVisible();
            } else if (this.getHealth() < this.getMaxHealth() * 0.5F && this.getAttackTarget() == null) {
                enviarMensajeDueno("msg.seguidorpro.no_food_sleep", this.getCustomNameTag());
                intentarDormirCerca(this.getPosition(), false);
                cooldownComer = 200;
            }
        }
    }

    private ItemStack extraerComidaInterna() {
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                ItemStack una = st.splitStack(1);
                if (st.isEmpty()) mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                return una;
            }
        }
        return UsefulBackpacksScanner.extraerComidaDeMochilas(this);
    }

    private void recogerObjetosYOrbes(EntityPlayer dueno) {
        AxisAlignedBB pickBox = this.getEntityBoundingBox().grow(2.5D);
        for (EntityXPOrb orb : this.world.getEntitiesWithinAABB(EntityXPOrb.class, pickBox)) {
            if (!orb.isDead) {
                ganarXP(orb.getXpValue());
                orb.setDead();
            }
        }
        for (EntityItem it : this.world.getEntitiesWithinAABB(EntityItem.class, pickBox)) {
            if (!it.isDead && !it.cannotPickup()) {
                ItemStack sobrante = guardarEnMochila(it.getItem().copy());
                if (sobrante.isEmpty()) it.setDead();
                else it.setItem(sobrante);
            }
        }

        if (this.getAttackTarget() == null && getModo() != 1) {
            AxisAlignedBB searchBox = this.getEntityBoundingBox().grow(10.0D);
            if (dueno != null) searchBox = searchBox.union(dueno.getEntityBoundingBox().grow(10.0D));
            List<EntityItem> cercanos = this.world.getEntitiesWithinAABB(EntityItem.class, searchBox);
            EntityItem mejor = null;
            double mejorDist = Double.MAX_VALUE;
            for (EntityItem it : cercanos) {
                if (!it.isDead && !it.cannotPickup() && !inventarioCompleto()) {
                    double d = this.getDistanceSq(it);
                    if (d < mejorDist) {
                        mejorDist = d;
                        mejor = it;
                    }
                }
            }
            if (mejor != null && mejorDist > 4.0D) {
                this.getNavigator().tryMoveToEntityLiving(mejor, 1.2D);
            }
        }
    }

    private boolean inventarioCompleto() {
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            if (mochila.getStackInSlot(i).isEmpty()) return false;
        }
        return true;
    }

    public void organizarInventario() {
        List<ItemStack> lista = new ArrayList<ItemStack>();
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty()) {
                boolean fusionado = false;
                for (ItemStack ex : lista) {
                    if (ex.isItemEqual(st) && ItemStack.areItemStackTagsEqual(ex, st) && ex.getCount() < ex.getMaxStackSize()) {
                        int mover = Math.min(ex.getMaxStackSize() - ex.getCount(), st.getCount());
                        ex.grow(mover);
                        st.shrink(mover);
                        if (st.isEmpty()) {
                            fusionado = true;
                            break;
                        }
                    }
                }
                if (!fusionado && !st.isEmpty()) lista.add(st.copy());
            }
            mochila.setInventorySlotContents(i, ItemStack.EMPTY);
        }
        Collections.sort(lista, new Comparator<ItemStack>() {
            @Override
            public int compare(ItemStack a, ItemStack b) {
                return Integer.compare(EquipmentScanner.prioridadOrden(a), EquipmentScanner.prioridadOrden(b));
            }
        });
        for (int i = 0; i < lista.size() && i < mochila.getSizeInventory(); i++) {
            mochila.setInventorySlotContents(i, lista.get(i));
        }
    }

    public void iniciarMineria(EntityPlayer player) {
        if (!EquipmentScanner.tienePicoEnInventario(this)) {
            enviarMensajeDueno("msg.seguidorpro.no_pickaxe", this.getCustomNameTag());
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.ticksPicando = 0;
        setModo(4);
        enviarMensajeDueno("msg.seguidorpro.start_mining", this.getCustomNameTag());
    }

    public void iniciarTala(EntityPlayer player) {
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            enviarMensajeDueno("msg.seguidorpro.no_axe", this.getCustomNameTag());
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.ticksPicando = 0;
        setModo(5);
        enviarMensajeDueno("msg.seguidorpro.start_chopping", this.getCustomNameTag());
    }

    private void ejecutarMineria() {
        if (!EquipmentScanner.tienePicoEnInventario(this)) {
            enviarMensajeDueno("msg.seguidorpro.no_pickaxe", this.getCustomNameTag());
            setModo(0);
            return;
        }

        if (objetivoBloque == null || !ModBlockScanner.esMineral(world, objetivoBloque)) {
            objetivoBloque = buscarMineralCercanoPrimero();
            ticksPicando = 0;
            if (objetivoBloque == null) {
                enviarMensajeDueno("msg.seguidorpro.no_more_ores", this.getCustomNameTag());
                setModo(0);
                return;
            }
        }

        IBlockState state = world.getBlockState(objetivoBloque);
        if (!EquipmentScanner.equiparMejorPicoParaBloque(this, state)) {
            objetivoBloque = null;
            return;
        }
        sincronizarEquipoVisible();

        if (this.getDistanceSq(objetivoBloque) > 12.25D) {
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            ticksNecesariosPicado = EquipmentScanner.obtenerTicksPicado(this, world, objetivoBloque);
            ticksPicando++;
            if (ticksPicando % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
                if (this.world instanceof WorldServer) {
                    ((WorldServer) this.world).spawnParticle(EnumParticleTypes.BLOCK_CRACK,
                            objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D,
                            5, 0.2D, 0.2D, 0.2D, 0.05D, Block.getStateId(state));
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
            enviarMensajeDueno("msg.seguidorpro.no_axe", this.getCustomNameTag());
            setModo(0);
            return;
        }
        sincronizarEquipoVisible();

        if (objetivoBloque == null || !ModBlockScanner.esTroncoNatural(world, objetivoBloque)) {
            BlockPos encontrado = buscarTroncoCercano();
            objetivoBloque = encontrado != null ? ModBlockScanner.obtenerTroncoBase(world, encontrado) : null;
            ticksPicando = 0;
            if (objetivoBloque == null) {
                enviarMensajeDueno("msg.seguidorpro.no_more_trees", this.getCustomNameTag());
                setModo(0);
                return;
            }
        }

        if (this.getDistanceSq(objetivoBloque) > 12.25D) {
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            ticksPicando++;
            if (ticksPicando % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
            }
            if (ticksPicando >= 12) {
                derribarArbolCompletoDesdeBase(objetivoBloque);
                objetivoBloque = null;
                ticksPicando = 0;
            }
        }
    }

    private void derribarArbolCompletoDesdeBase(BlockPos base) {
        Queue<BlockPos> cola = new LinkedList<BlockPos>();
        Set<BlockPos> visitados = new HashSet<BlockPos>();
        cola.add(base);
        visitados.add(base);
        int bloques = 0;

        while (!cola.isEmpty() && bloques < 350) {
            BlockPos actual = cola.poll();
            if (ModBlockScanner.esParteDeArbol(world, actual)) {
                boolean esTronco = ModBlockScanner.esTroncoNatural(world, actual);
                world.destroyBlock(actual, true);
                if (esTronco) equipo.getStackInSlot(4).damageItem(1, this);
                bloques++;
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dy = -1; dy <= 2; dy++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            BlockPos vecino = actual.add(dx, dy, dz);
                            if (!visitados.contains(vecino) && ModBlockScanner.esParteDeArbol(world, vecino)) {
                                visitados.add(vecino);
                                cola.add(vecino);
                            }
                        }
                    }
                }
            }
        }
    }

    private BlockPos buscarMineralCercanoPrimero() {
        BlockPos posActual = this.getPosition();
        BlockPos mejor = null;
        double mejorDist = Double.MAX_VALUE;
        for (int x = -6; x <= 6; x++) {
            for (int y = -5; y <= 6; y++) {
                for (int z = -6; z <= 6; z++) {
                    BlockPos p = posActual.add(x, y, z);
                    if (ModBlockScanner.esMineral(world, p)) {
                        double d = this.getDistanceSq(p);
                        if (d < mejorDist) {
                            mejorDist = d;
                            mejor = p;
                        }
                    }
                }
            }
        }
        if (mejor != null) return mejor;

        BlockPos origen = puntoBase != null ? puntoBase : posActual;
        for (int x = -50; x <= 50; x += 2) {
            for (int z = -50; z <= 50; z += 2) {
                for (int y = Math.max(1, origen.getY() - 35); y <= Math.min(255, origen.getY() + 20); y++) {
                    BlockPos p = new BlockPos(origen.getX() + x, y, origen.getZ() + z);
                    if (ModBlockScanner.esMineral(world, p)) {
                        double d = this.getDistanceSq(p);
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

    private boolean esArbolValidoLocal(BlockPos pos) {
        if (!ModBlockScanner.esTroncoNatural(world, pos)) return false;
        boolean tieneHojas = false;
        for (int dy = 0; dy <= 16; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos p = pos.add(dx, dy, dz);
                    IBlockState st = world.getBlockState(p);
                    Block b = st.getBlock();
                    if (b instanceof BlockPlanks || b instanceof BlockDoor) return false;
                    if (b instanceof BlockLeaves || b.isLeaves(st, world, p)) tieneHojas = true;
                }
            }
        }
        return tieneHojas;
    }

    private BlockPos buscarTroncoCercano() {
        BlockPos posActual = this.getPosition();
        BlockPos mejor = null;
        double mejorDist = Double.MAX_VALUE;
        for (int x = -12; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {
                for (int y = -4; y <= 16; y++) {
                    BlockPos p = posActual.add(x, y, z);
                    if (esArbolValidoLocal(p)) {
                        double d = this.getDistanceSq(p);
                        if (d < mejorDist) {
                            mejorDist = d;
                            mejor = p;
                        }
                    }
                }
            }
        }
        if (mejor != null) return mejor;

        BlockPos origen = puntoBase != null ? puntoBase : posActual;
        for (int x = -35; x <= 35; x += 2) {
            for (int z = -35; z <= 35; z += 2) {
                for (int y = Math.max(1, origen.getY() - 5); y <= Math.min(255, origen.getY() + 25); y++) {
                    BlockPos p = new BlockPos(origen.getX() + x, y, origen.getZ() + z);
                    if (esArbolValidoLocal(p)) {
                        double d = this.getDistanceSq(p);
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
                return ItemStack.EMPTY;
            }
        }

        ItemStack sobrante = guardarEnMochilasLocal(stack);
        if (sobrante.getCount() < stack.getCount() && !avisoMochilaUsada) {
            avisoMochilaUsada = true;
            enviarMensajeDueno("msg.seguidorpro.using_backpack", this.getCustomNameTag());
        }
        if (!sobrante.isEmpty() && !avisoMochilaLlena) {
            avisoMochilaLlena = true;
            enviarMensajeDueno("msg.seguidorpro.backpacks_full", this.getCustomNameTag());
        }
        return sobrante;
    }

    private ItemStack guardarEnMochilasLocal(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack restante = stack.copy();
        List<ItemStack> mochilas = new ArrayList<ItemStack>();
        for (int i = 0; i < equipo.getSizeInventory(); i++) {
            if (UsefulBackpacksScanner.esMochilaUseful(equipo.getStackInSlot(i))) mochilas.add(equipo.getStackInSlot(i));
        }
        for (int i = 0; i < baublesInv.getSizeInventory(); i++) {
            if (UsefulBackpacksScanner.esMochilaUseful(baublesInv.getStackInSlot(i))) mochilas.add(baublesInv.getStackInSlot(i));
        }
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            if (UsefulBackpacksScanner.esMochilaUseful(mochila.getStackInSlot(i))) mochilas.add(mochila.getStackInSlot(i));
        }
        for (ItemStack m : mochilas) {
            IItemHandler handler = m.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler != null) {
                for (int s = 0; s < handler.getSlots(); s++) {
                    restante = handler.insertItem(s, restante, false);
                    if (restante.isEmpty()) break;
                }
                NBTTagCompound tag = m.hasTagCompound() ? m.getTagCompound() : new NBTTagCompound();
                NBTTagList lista = new NBTTagList();
                for (int s = 0; s < handler.getSlots(); s++) {
                    ItemStack it = handler.getStackInSlot(s);
                    if (!it.isEmpty()) {
                        NBTTagCompound itemTag = new NBTTagCompound();
                        itemTag.setByte("Slot", (byte) s);
                        it.writeToNBT(itemTag);
                        lista.appendTag(itemTag);
                    }
                }
                tag.setTag("Inventory", lista);
                tag.setTag("Items", lista.copy());
                m.setTagCompound(tag);
                if (restante.isEmpty()) return ItemStack.EMPTY;
            }
        }
        return restante;
    }

    private void intentarDormirCerca(BlockPos centro, boolean conDueno) {
        BlockPos cama = (camaHogar != null && world.getBlockState(camaHogar).getBlock() instanceof BlockBed)
                ? camaHogar : HogarScanner.buscarCamaEnHogar(this.world, centro, 16);
        if (cama != null) {
            if (this.getDistanceSq(cama) > 6.0D) {
                this.getNavigator().tryMoveToXYZ(cama.getX() + 0.5D, cama.getY(), cama.getZ() + 0.5D, 1.2D);
            } else {
                this.camaActual = cama;
                this.dataManager.set(DURMIENDO, true);
                this.getNavigator().clearPath();
                IBlockState st = world.getBlockState(cama);
                if (st.getBlock() instanceof BlockBed) {
                    EnumFacing facing = st.getValue(BlockBed.FACING);
                    this.rotationYaw = facing.getHorizontalAngle();
                }
            }
        }
    }

    public void despertar() {
        this.dataManager.set(DURMIENDO, false);
        this.camaActual = null;
    }

    public void asignarHogar(EntityPlayer player) {
        BlockPos encontrada = HogarScanner.buscarCamaEnHogar(this.world, this.getPosition(), 20);
        if (encontrada != null) {
            this.camaHogar = encontrada;
            this.puntoBase = encontrada;
            setModo(3);
            enviarMensajeDueno("msg.seguidorpro.home_set", this.getCustomNameTag(),
                    String.valueOf(encontrada.getX()), String.valueOf(encontrada.getY()), String.valueOf(encontrada.getZ()));
        } else {
            enviarMensajeDueno("msg.seguidorpro.no_bed", this.getCustomNameTag());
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
            enviarMensajeDueno("msg.seguidorpro.level_up", this.getCustomNameTag(), String.valueOf(nuevoNivel));
        }
    }

    private void enviarMensajeDueno(String key, Object... args) {
        EntityPlayer dueno = getDueno();
        if (dueno != null && !world.isRemote) {
            dueno.sendMessage(new TextComponentString(LangHelper.tr("es", key, args)));
        }
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (hand == EnumHand.MAIN_HAND) {
            if (estaDurmiendo()) {
                despertar();
                return true;
            }
            if (!isContratado()) {
                player.openGui(SeguidorMod.instance, 0, world, this.getEntityId(), 0, 0);
                return true;
            }
            if (!esDueno(player)) {
                if (!world.isRemote) {
                    player.sendMessage(new TextComponentString(LangHelper.tr("es", "msg.seguidorpro.not_yours")));
                }
                return true;
            }
            if (player.isSneaking()) {
                if (!world.isRemote) {
                    int siguienteModo = (getModo() + 1) % 3;
                    setModo(siguienteModo);
                    String k = siguienteModo == 0 ? "msg.seguidorpro.mode_follow" : (siguienteModo == 1 ? "msg.seguidorpro.mode_stay" : "msg.seguidorpro.mode_patrol");
                    enviarMensajeDueno(k, this.getCustomNameTag());
                }
                return true;
            }
            player.openGui(SeguidorMod.instance, 1, world, this.getEntityId(), 0, 0);
            return true;
        }
        return super.processInteract(player, hand);
    }

    public boolean estaMuerto() { return estaRecuperando(); }
    public boolean estaRecuperando() { return this.dataManager.get(RECUPERANDO); }
    public boolean estaDurmiendo() { return this.dataManager.get(DURMIENDO); }
    public boolean estaBloqueando() { return this.dataManager.get(BLOQUEANDO); }
    public boolean tieneEscudoEquipado() {
        return equipo.getStackInSlot(5).getItem() instanceof ItemShield || equipo.getStackInSlot(4).getItem() instanceof ItemShield;
    }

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
        return nombre != null && !nombre.isEmpty() && nombre.equalsIgnoreCase(player.getName());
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
        }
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
        compound.setBoolean("Recuperando", estaRecuperando());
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
