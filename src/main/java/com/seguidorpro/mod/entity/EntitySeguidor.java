package com.seguidorpro.mod.entity;

import com.google.common.base.Optional;
import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.compat.BaublesScanner;
import com.seguidorpro.mod.compat.EquipmentScanner;
import com.seguidorpro.mod.compat.MascotaScanner;
import com.seguidorpro.mod.compat.ModBlockScanner;
import com.seguidorpro.mod.compat.UsefulBackpacksScanner;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.*;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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
    private static final DataParameter<Integer> NIVEL_XP = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> RECUPERANDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> AGACHADO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> DURMIENDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Optional<BlockPos>> CAMA_SYNC = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.OPTIONAL_BLOCK_POS);
    private static final DataParameter<Boolean> BLOQUEANDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);

    public final InventoryBasic mochila = new InventoryBasic("Mochila", false, 36);
    public final InventoryBasic equipo = new InventoryBasic("Equipo", false, 6);
    public final InventoryBasic baublesInv = new InventoryBasic("Baubles", false, 7);

    private BlockPos puntoBase;
    private BlockPos camaHogar;
    private BlockPos objetivoBloque;
    private int xpAcumulada = 0;
    private int cooldownTrabajo = 0;
    private int progresoPicado = 0;

    private int ticksComiendo = 0;
    private int slotComidaActual = -1;
    private ItemStack itemManoRespaldo = ItemStack.EMPTY;

    private boolean yendoADormirPorCuracion = false;
    private boolean yendoADormirPorDueno = false;

    private int ticksBloqueo = 0;
    private int cooldownEsquive = 0;
    private int direccionStrafe = 1;

    private boolean avisoMochilaUsada = false;
    private boolean avisoTodoLleno = false;
    private int cooldownDarComida = 0;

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
        if (ticksComiendo <= 0) {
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
        this.dataManager.register(NIVEL_XP, 1);
        this.dataManager.register(RECUPERANDO, false);
        this.dataManager.register(AGACHADO, false);
        this.dataManager.register(DURMIENDO, false);
        this.dataManager.register(CAMA_SYNC, Optional.absent());
        this.dataManager.register(BLOQUEANDO, false);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.2D, false));
        this.tasks.addTask(3, new EntityAIWanderAvoidWater(this, 0.8D) {
            @Override
            public boolean shouldExecute() {
                if (getModo() == 1 || estaRecuperando() || estaDurmiendo() || yendoADormirPorCuracion || yendoADormirPorDueno) return false;
                return super.shouldExecute();
            }
        });
        this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityLiving>(this, EntityLiving.class, true) {
            @Override
            protected boolean isSuitableTarget(EntityLivingBase target, boolean includeInvincibles) {
                if (target == null || estaRecuperando() || getModo() == 1 || estaDurmiendo()) return false;
                if (!(target instanceof IMob)) return false;
                if (target instanceof EntityPlayer || target instanceof EntitySeguidor) return false;
                return super.isSuitableTarget(target, includeInvincibles);
            }
        });
    }

    public boolean tieneEscudoEquipado() {
        ItemStack off = equipo.getStackInSlot(5);
        ItemStack main = equipo.getStackInSlot(4);
        return (!off.isEmpty() && off.getItem() instanceof ItemShield) || (!main.isEmpty() && main.getItem() instanceof ItemShield);
    }

    private ItemStack getEscudoEquipado() {
        ItemStack off = equipo.getStackInSlot(5);
        if (!off.isEmpty() && off.getItem() instanceof ItemShield) return off;
        ItemStack main = equipo.getStackInSlot(4);
        if (!main.isEmpty() && main.getItem() instanceof ItemShield) return main;
        return ItemStack.EMPTY;
    }

    public boolean estaBloqueando() {
        return this.dataManager.get(BLOQUEANDO);
    }

    private void setBloqueando(boolean val) {
        this.dataManager.set(BLOQUEANDO, val);
    }

    @Override
    public boolean isSneaking() {
        return !estaDurmiendo() && this.dataManager.get(AGACHADO);
    }

    @Override
    public void setSneaking(boolean sneaking) {
        super.setSneaking(sneaking);
        this.dataManager.set(AGACHADO, sneaking);
    }

    public boolean estaDurmiendo() {
        return this.dataManager.get(DURMIENDO);
    }

    public BlockPos getCamaActual() {
        return this.dataManager.get(CAMA_SYNC).orNull();
    }

    private void setDurmiendo(boolean durmiendo, BlockPos cama) {
        this.dataManager.set(DURMIENDO, durmiendo);
        if (durmiendo && cama != null) {
            this.dataManager.set(CAMA_SYNC, Optional.of(cama));
            this.setSize(0.2F, 0.2F);
            this.setPositionAndUpdate(cama.getX() + 0.5D, cama.getY() + 0.6875D, cama.getZ() + 0.5D);
        } else {
            this.setSize(0.6F, 1.8F);
            if (cama != null) {
                this.setPositionAndUpdate(cama.getX() + 0.5D, cama.getY() + 1.0D, cama.getZ() + 0.5D);
            }
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        if (estaRecuperando() || estaDurmiendo()) return false;
        EquipmentScanner.equiparMejorCombate(this);
        setBloqueando(false);
        this.swingArm(EnumHand.MAIN_HAND);
        float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        boolean golpeo = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
        if (golpeo && tieneEscudoEquipado()) {
            ticksBloqueo = 22;
            setBloqueando(true);
            ejecutarPasoEsquive(entityIn);
        }
        return golpeo;
    }

    private void ejecutarPasoEsquive(Entity objetivo) {
        if (objetivo == null || cooldownEsquive > 0) return;
        double dx = this.posX - objetivo.posX;
        double dz = this.posZ - objetivo.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist > 0.01D) {
            double perpX = (-dz / dist) * direccionStrafe * 0.42D;
            double perpZ = (dx / dist) * direccionStrafe * 0.42D;
            double backX = (dx / dist) * 0.25D;
            double backZ = (dz / dist) * 0.25D;
            this.motionX += perpX + backX;
            this.motionZ += perpZ + backZ;
            this.velocityChanged = true;
            direccionStrafe = -direccionStrafe;
            cooldownEsquive = 18;
        }
    }

    @Override
    public void setAttackTarget(EntityLivingBase entitylivingbaseIn) {
        if (estaRecuperando() || getModo() == 1 || estaDurmiendo() || entitylivingbaseIn instanceof EntityPlayer || entitylivingbaseIn instanceof EntitySeguidor) return;
        if (entitylivingbaseIn != null) {
            EquipmentScanner.equiparMejorCombate(this);
        }
        super.setAttackTarget(entitylivingbaseIn);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (estaRecuperando()) return false;
        if (source.getTrueSource() instanceof EntityPlayer && esDueno((EntityPlayer) source.getTrueSource())) {
            return false;
        }
        if (estaDurmiendo()) {
            setDurmiendo(false, getCamaActual());
            yendoADormirPorCuracion = false;
            yendoADormirPorDueno = false;
        }

        EquipmentScanner.equiparMejorCombate(this);

        if (tieneEscudoEquipado() && !source.isUnblockable() && amount > 0.0F) {
            Entity atacante = source.getTrueSource();
            boolean puedeBloquear = true;
            if (atacante != null) {
                Vec3d mirada = this.getLook(1.0F);
                Vec3d dirAtacante = new Vec3d(atacante.posX - this.posX, 0.0D, atacante.posZ - this.posZ).normalize();
                double dot = mirada.x * dirAtacante.x + mirada.z * dirAtacante.z;
                if (dot < -0.3D && !estaBloqueando() && this.rand.nextFloat() > 0.35F) {
                    puedeBloquear = false;
                }
            }

            if (puedeBloquear) {
                setBloqueando(true);
                ticksBloqueo = 25;
                this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.NEUTRAL, 1.0F, 0.85F + this.rand.nextFloat() * 0.3F);
                ItemStack escudo = getEscudoEquipado();
                if (!escudo.isEmpty()) {
                    escudo.damageItem(Math.max(1, (int) amount), this);
                }
                if (atacante instanceof EntityLivingBase) {
                    ((EntityLivingBase) atacante).knockBack(this, 0.45F, this.posX - atacante.posX, this.posZ - atacante.posZ);
                    ejecutarPasoEsquive(atacante);
                } else if (source.getImmediateSource() instanceof EntityArrow) {
                    source.getImmediateSource().setDead();
                }
                return false;
            }
        }

        if (this.getHealth() - amount <= 1.0F) {
            this.setHealth(1.0F);
            this.dataManager.set(RECUPERANDO, true);
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            setBloqueando(false);
            EntityPlayer dueno = getDueno();
            if (dueno != null && !world.isRemote) {
                dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.low_hp", this.getCustomNameTag()));
            }
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void setHealth(float health) {
        if (health <= 1.0F && isContratado()) {
            super.setHealth(1.0F);
            if (this.dataManager != null) {
                this.dataManager.set(RECUPERANDO, true);
            }
            return;
        }
        super.setHealth(health);
    }

    @Override
    public void onDeath(DamageSource cause) {
        this.setHealth(1.0F);
        this.dead = false;
        this.deathTime = 0;
        this.dataManager.set(RECUPERANDO, true);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote) return;

        sincronizarEquipoVisible();
        BaublesScanner.actualizarEfectosBaubles(this);

        if (cooldownEsquive > 0) cooldownEsquive--;
        if (cooldownDarComida > 0) cooldownDarComida--;
        if (ticksBloqueo > 0) {
            ticksBloqueo--;
            if (ticksBloqueo == 0 && this.getAttackTarget() == null) {
                setBloqueando(false);
            }
        }

        if (this.getAttackTarget() != null && ticksComiendo <= 0) {
            EquipmentScanner.equiparMejorCombate(this);
        }

        if (tieneEscudoEquipado() && !estaRecuperando() && !estaDurmiendo() && getModo() != 1) {
            EntityLivingBase objetivo = this.getAttackTarget();
            List<EntityArrow> flechas = this.world.getEntitiesWithinAABB(EntityArrow.class, this.getEntityBoundingBox().grow(5.0D));
            boolean flechaCerca = false;
            for (EntityArrow f : flechas) {
                double velSq = f.motionX * f.motionX + f.motionY * f.motionY + f.motionZ * f.motionZ;
                if (velSq > 0.05D && f.shootingEntity != this) {
                    flechaCerca = true;
                    break;
                }
            }
            if (flechaCerca || (objetivo != null && this.getDistanceSq(objetivo) < 12.0D && this.hurtTime > 0)) {
                setBloqueando(true);
                ticksBloqueo = 15;
                if (objetivo != null && cooldownEsquive == 0 && this.getDistanceSq(objetivo) < 9.0D) {
                    ejecutarPasoEsquive(objetivo);
                }
            } else if (objetivo == null && ticksBloqueo <= 0) {
                setBloqueando(false);
            }
        } else {
            setBloqueando(false);
        }

        if (estaRecuperando()) {
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            this.motionX = 0;
            this.motionZ = 0;
            if (this.ticksExisted % 20 == 0) {
                float curacion = Math.max(1.0F, this.getMaxHealth() * 0.05F);
                float nuevaVida = Math.min(this.getMaxHealth(), this.getHealth() + curacion);
                super.setHealth(nuevaVida);
                if (nuevaVida >= this.getMaxHealth()) {
                    this.dataManager.set(RECUPERANDO, false);
                    EntityPlayer dueno = getDueno();
                    if (dueno != null) {
                        dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.full_hp", this.getCustomNameTag()));
                    }
                }
            }
            return;
        }

        procesarComidaYDescanso();

        if (this.ticksExisted % 80 == 0) {
            organizarInventarioAutomaticamente();
        }

        UUID duenoId = getDuenoUUID();
        EntityPlayer dueno = (isContratado() && duenoId != null) ? this.world.getPlayerEntityByUUID(duenoId) : null;

        if (!estaDurmiendo()) {
            recogerObjetosYOrbesCercanos(dueno);
        }

        if (isContratado() && duenoId != null) {
            if (this.ticksExisted % 20 == 0 && !estaDurmiendo()) {
                MascotaScanner.revisarMascotas(this);
                alimentarDuenoSiTieneHambre(dueno);
            }

            if (dueno != null && dueno.isPlayerSleeping()) {
                yendoADormirPorDueno = true;
            } else if (yendoADormirPorDueno) {
                yendoADormirPorDueno = false;
                if (estaDurmiendo() && !yendoADormirPorCuracion) {
                    setDurmiendo(false, getCamaActual());
                }
            }

            if (yendoADormirPorDueno || yendoADormirPorCuracion) {
                gestionarSueno(dueno);
                return;
            } else if (estaDurmiendo()) {
                setDurmiendo(false, getCamaActual());
            }

            if (dueno != null) {
                this.setSneaking(dueno.isSneaking());
            } else {
                this.setSneaking(false);
            }

            int modo = getModo();

            if (modo == 0 && dueno != null) {
                double dist = this.getDistanceSq(dueno);
                if (dist > 400.0D) {
                    this.setPositionAndUpdate(dueno.posX, dueno.posY, dueno.posZ);
                } else if (dist > 16.0D && this.getAttackTarget() == null) {
                    double vel = dueno.isSneaking() ? 0.8D : 1.25D;
                    this.getNavigator().tryMoveToEntityLiving(dueno, vel);
                }
            } else if (modo == 1) {
                this.setAttackTarget(null);
                this.getNavigator().clearPath();
                this.motionX = 0;
                this.motionZ = 0;
                if (puntoBase != null && this.getDistanceSq(puntoBase) > 1.5D) {
                    this.setPositionAndUpdate(puntoBase.getX() + 0.5D, puntoBase.getY(), puntoBase.getZ() + 0.5D);
                }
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

    private void recogerObjetosYOrbesCercanos(EntityPlayer dueno) {
        AxisAlignedBB pickBox = this.getEntityBoundingBox().grow(3.0D);
        List<EntityXPOrb> orbes = this.world.getEntitiesWithinAABB(EntityXPOrb.class, pickBox);
        for (EntityXPOrb orb : orbes) {
            if (!orb.isDead) {
                ganarXP(orb.getXpValue());
                orb.setDead();
            }
        }
        List<EntityItem> items = this.world.getEntitiesWithinAABB(EntityItem.class, pickBox);
        for (EntityItem it : items) {
            if (!it.isDead && !it.cannotPickup()) {
                ItemStack st = it.getItem();
                ItemStack sobrante = guardarEnMochila(st.copy());
                if (sobrante.isEmpty()) it.setDead();
                else it.setItem(sobrante);
            }
        }

        // Escanear items en un radio 10x10 alrededor del seguidor y del jugador si no esta quieto ni peleando
        if (getModo() != 1 && this.getAttackTarget() == null && !avisoTodoLleno) {
            EntityItem itemObjetivo = buscarItemTirado10x10(this.getPosition());
            if (itemObjetivo == null && dueno != null && this.getDistanceSq(dueno) <= 400.0D) {
                itemObjetivo = buscarItemTirado10x10(dueno.getPosition());
            }
            if (itemObjetivo != null) {
                this.getNavigator().tryMoveToEntityLiving(itemObjetivo, 1.25D);
            }
        }
    }

    private EntityItem buscarItemTirado10x10(BlockPos centro) {
        AxisAlignedBB area10x10 = new AxisAlignedBB(centro).grow(5.0D, 3.0D, 5.0D);
        List<EntityItem> lista = this.world.getEntitiesWithinAABB(EntityItem.class, area10x10);
        EntityItem mejor = null;
        double mejorDist = Double.MAX_VALUE;
        for (EntityItem it : lista) {
            if (!it.isDead && !it.cannotPickup() && !it.getItem().isEmpty()) {
                // No recoger comida que acaba de lanzar al jugador
                if (cooldownDarComida > 60 && it.getItem().getItem() instanceof ItemFood) continue;
                double d = this.getDistanceSq(it);
                if (d < mejorDist) {
                    mejorDist = d;
                    mejor = it;
                }
            }
        }
        return mejor;
    }

    private void alimentarDuenoSiTieneHambre(EntityPlayer dueno) {
        if (dueno == null || cooldownDarComida > 0 || dueno.isCreative()) return;
        if (dueno.getFoodStats().getFoodLevel() <= 14 && this.getDistanceSq(dueno) <= 64.0D) {
            ItemStack comidaParaDar = ItemStack.EMPTY;
            for (int i = 0; i < mochila.getSizeInventory(); i++) {
                ItemStack st = mochila.getStackInSlot(i);
                if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                    comidaParaDar = st.splitStack(1);
                    if (st.isEmpty()) mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                    break;
                }
            }
            if (comidaParaDar.isEmpty()) {
                comidaParaDar = UsefulBackpacksScanner.extraerComidaDeMochilas(this);
            }
            if (!comidaParaDar.isEmpty()) {
                this.swingArm(EnumHand.MAIN_HAND);
                double dx = dueno.posX - this.posX;
                double dy = (dueno.posY + dueno.getEyeHeight()) - (this.posY + this.getEyeHeight());
                double dz = dueno.posZ - this.posZ;
                double dist = Math.sqrt(dx * dx + dz * dz);
                EntityItem drop = new EntityItem(this.world, this.posX, this.posY + this.getEyeHeight() - 0.2D, this.posZ, comidaParaDar);
                drop.setPickupDelay(10);
                if (dist > 0.05D) {
                    drop.motionX = (dx / dist) * 0.35D;
                    drop.motionY = Math.max(0.15D, (dy / dist) * 0.25D + 0.15D);
                    drop.motionZ = (dz / dist) * 0.35D;
                }
                this.world.spawnEntity(drop);
                cooldownDarComida = 120;
                dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.give_food", this.getCustomNameTag()));
            }
        }
    }

    public void organizarInventarioAutomaticamente() {
        List<ItemStack> todos = new ArrayList<ItemStack>();
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty()) {
                // Intentar fusionar con stacks iguales
                boolean fusionado = false;
                for (ItemStack existente : todos) {
                    if (existente.isItemEqual(st) && ItemStack.areItemStackTagsEqual(existente, st)) {
                        int espacio = existente.getMaxStackSize() - existente.getCount();
                        if (espacio > 0) {
                            int mover = Math.min(espacio, st.getCount());
                            existente.grow(mover);
                            st.shrink(mover);
                            if (st.isEmpty()) {
                                fusionado = true;
                                break;
                            }
                        }
                    }
                }
                if (!fusionado && !st.isEmpty()) {
                    todos.add(st.copy());
                }
            }
            mochila.setInventorySlotContents(i, ItemStack.EMPTY);
        }

        Collections.sort(todos, new Comparator<ItemStack>() {
            @Override
            public int compare(ItemStack a, ItemStack b) {
                int catA = obtenerCategoriaOrden(a);
                int catB = obtenerCategoriaOrden(b);
                if (catA != catB) return Integer.compare(catA, catB);
                int nameCmp = a.getItem().getUnlocalizedName().compareTo(b.getItem().getUnlocalizedName());
                if (nameCmp != 0) return nameCmp;
                return Integer.compare(b.getCount(), a.getCount());
            }
        });

        for (int i = 0; i < todos.size() && i < mochila.getSizeInventory(); i++) {
            mochila.setInventorySlotContents(i, todos.get(i));
        }
        mochila.markDirty();
    }

    private int obtenerCategoriaOrden(ItemStack st) {
        Item it = st.getItem();
        if (UsefulBackpacksScanner.esMochilaUseful(st)) return 0;
        if (it instanceof ItemSword || it instanceof ItemShield) return 1;
        if (it instanceof ItemPickaxe || it instanceof ItemAxe) return 2;
        if (it instanceof ItemArmor) return 3;
        if (it instanceof ItemFood) return 4;
        return 5;
    }

    private void gestionarSueno(EntityPlayer dueno) {
        BlockPos camaDestino = obtenerCamaParaDormir(dueno);
        if (camaDestino == null) {
            if (yendoADormirPorCuracion && this.ticksExisted % 20 == 0) {
                super.setHealth(Math.min(this.getMaxHealth(), this.getHealth() + 1.0F));
                if (this.getHealth() >= this.getMaxHealth()) {
                    yendoADormirPorCuracion = false;
                }
            }
            return;
        }

        if (estaDurmiendo()) {
            this.motionX = 0;
            this.motionZ = 0;
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            this.setPosition(camaDestino.getX() + 0.5D, camaDestino.getY() + 0.6875D, camaDestino.getZ() + 0.5D);
            if (yendoADormirPorCuracion && this.ticksExisted % 20 == 0) {
                float nuevaVida = Math.min(this.getMaxHealth(), this.getHealth() + 2.0F);
                super.setHealth(nuevaVida);
                if (nuevaVida >= this.getMaxHealth()) {
                    yendoADormirPorCuracion = false;
                    if (!yendoADormirPorDueno) {
                        setDurmiendo(false, camaDestino);
                    }
                }
            }
        } else {
            if (this.getDistanceSq(camaDestino) > 6.0D) {
                this.getNavigator().tryMoveToXYZ(camaDestino.getX() + 0.5D, camaDestino.getY(), camaDestino.getZ() + 0.5D, 1.25D);
            } else {
                setDurmiendo(true, camaDestino);
            }
        }
    }

    private BlockPos obtenerCamaParaDormir(EntityPlayer dueno) {
        if (camaHogar != null && world.getBlockState(camaHogar).getBlock() instanceof BlockBed) {
            return camaHogar;
        }
        BlockPos encontrada = HogarScanner.buscarCamaEnHogar(this.world, this.getPosition(), 25);
        if (encontrada != null) {
            this.camaHogar = encontrada;
            return encontrada;
        }
        BlockPos centro = dueno != null ? dueno.getPosition() : this.getPosition();
        for (int x = -15; x <= 15; x++) {
            for (int y = -5; y <= 5; y++) {
                for (int z = -15; z <= 15; z++) {
                    BlockPos p = centro.add(x, y, z);
                    IBlockState st = world.getBlockState(p);
                    if (st.getBlock() instanceof BlockBed && st.getValue(BlockBed.PART) == BlockBed.EnumPartType.HEAD) {
                        if (dueno == null || dueno.getDistanceSq(p) > 4.0D) {
                            return p;
                        }
                    }
                }
            }
        }
        return null;
    }

    private boolean tieneComidaEnMochila() {
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                return true;
            }
        }
        return false;
    }

    private void procesarComidaYDescanso() {
        if (ticksComiendo > 0) {
            ticksComiendo--;
            if (ticksComiendo % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
                this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.7F, 1.0F);
                if (this.world instanceof WorldServer && slotComidaActual >= 0) {
                    ItemStack comida = mochila.getStackInSlot(slotComidaActual);
                    if (!comida.isEmpty()) {
                        ((WorldServer) this.world).spawnParticle(
                            EnumParticleTypes.ITEM_CRACK,
                            this.posX, this.posY + this.getEyeHeight() - 0.1D, this.posZ,
                            3, 0.15D, 0.15D, 0.15D, 0.05D,
                            net.minecraft.item.Item.getIdFromItem(comida.getItem()), comida.getMetadata()
                        );
                    }
                }
            }
            if (ticksComiendo == 0) {
                if (slotComidaActual >= 0) {
                    ItemStack comida = mochila.getStackInSlot(slotComidaActual);
                    if (!comida.isEmpty() && comida.getItem() instanceof ItemFood) {
                        ItemFood foodItem = (ItemFood) comida.getItem();
                        float curacion = Math.max(2.0F, (float) foodItem.getHealAmount(comida));
                        super.setHealth(Math.min(this.getMaxHealth(), this.getHealth() + curacion));
                        comida.shrink(1);
                        if (comida.isEmpty()) {
                            mochila.setInventorySlotContents(slotComidaActual, ItemStack.EMPTY);
                        }
                        this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.NEUTRAL, 0.6F, 1.0F);
                    }
                }
                this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, itemManoRespaldo);
                slotComidaActual = -1;
            }
            return;
        }

        if (this.getHealth() <= this.getMaxHealth() - 3.0F && this.ticksExisted % 20 == 0) {
            if (!tieneComidaEnMochila()) {
                ItemStack deMochila = UsefulBackpacksScanner.extraerComidaDeMochilas(this);
                if (!deMochila.isEmpty()) {
                    guardarEnMochila(deMochila);
                }
            }
            if (tieneComidaEnMochila()) {
                yendoADormirPorCuracion = false;
                for (int i = 0; i < mochila.getSizeInventory(); i++) {
                    ItemStack st = mochila.getStackInSlot(i);
                    if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                        slotComidaActual = i;
                        ticksComiendo = 24;
                        itemManoRespaldo = equipo.getStackInSlot(4);
                        ItemStack visual = st.copy();
                        visual.setCount(1);
                        this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, visual);
                        this.swingArm(EnumHand.MAIN_HAND);
                        break;
                    }
                }
            } else if (!yendoADormirPorCuracion && isContratado()) {
                yendoADormirPorCuracion = true;
                EntityPlayer dueno = getDueno();
                if (dueno != null) {
                    dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.no_food_sleep", this.getCustomNameTag()));
                }
            }
        }
    }

    public void iniciarMineria(EntityPlayer player) {
        if (!EquipmentScanner.equiparMejorPico(this)) {
            player.sendMessage(new TextComponentTranslation("msg.seguidorpro.no_pickaxe", this.getCustomNameTag()));
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.progresoPicado = 0;
        setModo(4);
        player.sendMessage(new TextComponentTranslation("msg.seguidorpro.mining_start", this.getCustomNameTag()));
    }

    public void iniciarTala(EntityPlayer player) {
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            player.sendMessage(new TextComponentTranslation("msg.seguidorpro.no_axe", this.getCustomNameTag()));
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.progresoPicado = 0;
        setModo(5);
        player.sendMessage(new TextComponentTranslation("msg.seguidorpro.chopping_start", this.getCustomNameTag()));
    }

    private void mostrarAnimacionPicadoBloque(BlockPos pos) {
        this.getLookHelper().setLookPosition(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 30.0F, 30.0F);
        this.swingArm(EnumHand.MAIN_HAND);
        IBlockState st = world.getBlockState(pos);
        if (this.world instanceof WorldServer && !world.isAirBlock(pos)) {
            ((WorldServer) this.world).spawnParticle(
                EnumParticleTypes.BLOCK_CRACK,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                4, 0.25D, 0.25D, 0.25D, 0.05D,
                Block.getStateId(st)
            );
        }
    }

    private void ejecutarMineria() {
        if (!EquipmentScanner.equiparMejorPico(this)) {
            EntityPlayer dueno = getDueno();
            if (dueno != null) dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.no_pickaxe", this.getCustomNameTag()));
            setModo(0);
            return;
        }

        if (cooldownTrabajo > 0) {
            cooldownTrabajo--;
            return;
        }

        if (objetivoBloque == null || !ModBlockScanner.esMineral(world, objetivoBloque)) {
            progresoPicado = 0;
            objetivoBloque = buscarBloqueExactoCercano(true, 6);
            if (objetivoBloque == null) {
                objetivoBloque = buscarBloqueCercano(true, 50);
            }
            if (objetivoBloque == null) {
                EntityPlayer dueno = getDueno();
                if (dueno != null) dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.mining_done", this.getCustomNameTag()));
                setModo(0);
                return;
            }
        }

        if (this.getDistanceSq(objetivoBloque) > 20.0D) {
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getNavigator().clearPath();
            progresoPicado++;
            if (progresoPicado % 4 == 1) {
                mostrarAnimacionPicadoBloque(objetivoBloque);
            }
            if (progresoPicado >= 12) {
                world.destroyBlock(objetivoBloque, true);
                equipo.getStackInSlot(4).damageItem(1, this);
                objetivoBloque = null;
                progresoPicado = 0;
                cooldownTrabajo = 6;
            }
        }
    }

    private void ejecutarTala() {
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            EntityPlayer dueno = getDueno();
            if (dueno != null) dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.no_axe", this.getCustomNameTag()));
            setModo(0);
            return;
        }

        if (cooldownTrabajo > 0) {
            cooldownTrabajo--;
            return;
        }

        if (objetivoBloque == null || !ModBlockScanner.esTroncoNatural(world, objetivoBloque)) {
            progresoPicado = 0;
            // Primero busca cualquier tronco cercano a su posicion actual (incluso fuera del rango base)
            BlockPos encontrado = buscarBloqueExactoCercano(false, 12);
            if (encontrado == null) {
                encontrado = buscarBloqueCercano(false, 35);
            }
            if (encontrado != null) {
                objetivoBloque = ModBlockScanner.obtenerTroncoBase(world, encontrado);
            } else {
                objetivoBloque = null;
            }
            if (objetivoBloque == null) {
                EntityPlayer dueno = getDueno();
                if (dueno != null) dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.chopping_done", this.getCustomNameTag()));
                setModo(0);
                return;
            }
        }

        if (this.getDistanceSq(objetivoBloque) > 16.0D) {
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getNavigator().clearPath();
            progresoPicado++;
            if (progresoPicado % 4 == 1) {
                mostrarAnimacionPicadoBloque(objetivoBloque);
            }
            if (progresoPicado >= 14) {
                derribarArbolCompletoDesdeBase(objetivoBloque);
                objetivoBloque = null;
                progresoPicado = 0;
                cooldownTrabajo = 10;
            }
        }
    }

    private void derribarArbolCompletoDesdeBase(BlockPos baseTronco) {
        Queue<BlockPos> colaTroncos = new LinkedList<BlockPos>();
        Set<BlockPos> troncosVisitados = new HashSet<BlockPos>();
        Set<BlockPos> hojasParaRomper = new HashSet<BlockPos>();

        colaTroncos.add(baseTronco);
        troncosVisitados.add(baseTronco);
        int troncosRotos = 0;

        while (!colaTroncos.isEmpty() && troncosRotos < 200) {
            BlockPos actual = colaTroncos.poll();
            if (ModBlockScanner.esTroncoNatural(world, actual)) {
                world.destroyBlock(actual, true);
                equipo.getStackInSlot(4).damageItem(1, this);
                troncosRotos++;

                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = 0; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            BlockPos vecino = actual.add(dx, dy, dz);
                            if (!troncosVisitados.contains(vecino) && ModBlockScanner.esTroncoNatural(world, vecino)) {
                                troncosVisitados.add(vecino);
                                colaTroncos.add(vecino);
                            }
                        }
                    }
                }

                for (int hx = -3; hx <= 3; hx++) {
                    for (int hy = 0; hy <= 3; hy++) {
                        for (int hz = -3; hz <= 3; hz++) {
                            BlockPos hojaPos = actual.add(hx, hy, hz);
                            if (ModBlockScanner.esHojaNatural(world, hojaPos)) {
                                hojasParaRomper.add(hojaPos);
                            }
                        }
                    }
                }
            }
        }

        for (BlockPos hoja : hojasParaRomper) {
            if (ModBlockScanner.esHojaNatural(world, hoja)) {
                world.destroyBlock(hoja, true);
            }
        }
    }

    private BlockPos buscarBloqueExactoCercano(boolean buscarMineral, int radio) {
        BlockPos centro = this.getPosition();
        BlockPos mejor = null;
        double mejorDist = Double.MAX_VALUE;
        for (int x = -radio; x <= radio; x++) {
            for (int y = -radio; y <= radio; y++) {
                for (int z = -radio; z <= radio; z++) {
                    BlockPos pos = centro.add(x, y, z);
                    boolean coincide = buscarMineral ? ModBlockScanner.esMineral(world, pos) : ModBlockScanner.esArbolReal(world, pos);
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
                    boolean coincide = buscarMineral ? ModBlockScanner.esMineral(world, pos) : ModBlockScanner.esArbolReal(world, pos);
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
        if (stack.isEmpty()) return ItemStack.EMPTY;

        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack slot = mochila.getStackInSlot(i);
            if (!slot.isEmpty() && slot.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(slot, stack)) {
                int espacio = slot.getMaxStackSize() - slot.getCount();
                if (espacio > 0) {
                    int mover = Math.min(espacio, stack.getCount());
                    slot.grow(mover);
                    stack.shrink(mover);
                    if (stack.isEmpty()) {
                        avisoTodoLleno = false;
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            if (mochila.getStackInSlot(i).isEmpty()) {
                mochila.setInventorySlotContents(i, stack.copy());
                avisoTodoLleno = false;
                return ItemStack.EMPTY;
            }
        }

        ItemStack antes = stack.copy();
        ItemStack despues = UsefulBackpacksScanner.guardarEnMochilasUseful(this, stack);
        if (despues.getCount() < antes.getCount()) {
            if (!avisoMochilaUsada) {
                avisoMochilaUsada = true;
                EntityPlayer dueno = getDueno();
                if (dueno != null && !world.isRemote) {
                    dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.using_backpack", this.getCustomNameTag()));
                }
            }
            if (despues.isEmpty()) {
                avisoTodoLleno = false;
                return ItemStack.EMPTY;
            }
        }
        stack = despues;

        if (!stack.isEmpty() && !avisoTodoLleno) {
            avisoTodoLleno = true;
            EntityPlayer dueno = getDueno();
            if (dueno != null && !world.isRemote) {
                dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.all_full", this.getCustomNameTag()));
            }
        }
        return stack;
    }

    public void asignarHogar(EntityPlayer player) {
        BlockPos encontrada = HogarScanner.buscarCamaEnHogar(this.world, this.getPosition(), 20);
        if (encontrada != null) {
            this.camaHogar = encontrada;
            this.puntoBase = encontrada;
            setModo(3);
            player.sendMessage(new TextComponentTranslation("msg.seguidorpro.home_set", this.getCustomNameTag(), encontrada.getX(), encontrada.getY(), encontrada.getZ()));
        } else {
            player.sendMessage(new TextComponentTranslation("msg.seguidorpro.home_not_found", this.getCustomNameTag()));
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
                dueno.sendMessage(new TextComponentTranslation("msg.seguidorpro.level_up", this.getCustomNameTag(), nuevoNivel));
            }
        }
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (hand == EnumHand.MAIN_HAND) {
            if (!isContratado()) {
                player.openGui(SeguidorMod.instance, 0, world, this.getEntityId(), 0, 0);
                return true;
            }
            if (!esDueno(player)) {
                if (!world.isRemote) {
                    player.sendMessage(new TextComponentTranslation("msg.seguidorpro.private"));
                }
                return true;
            }
            if (estaDurmiendo()) {
                if (!world.isRemote) {
                    setDurmiendo(false, getCamaActual());
                    yendoADormirPorCuracion = false;
                    yendoADormirPorDueno = false;
                }
                return true;
            }
            if (player.isSneaking()) {
                if (!world.isRemote) {
                    int siguienteModo = (getModo() + 1) % 3;
                    setModo(siguienteModo);
                    String claveModo = siguienteModo == 0 ? "msg.seguidorpro.mode_follow" : (siguienteModo == 1 ? "msg.seguidorpro.mode_stay" : "msg.seguidorpro.mode_patrol");
                    player.sendMessage(new TextComponentTranslation(claveModo, this.getCustomNameTag()));
                }
                return true;
            }
            player.openGui(SeguidorMod.instance, 1, world, this.getEntityId(), 0, 0);
            return true;
        }
        return super.processInteract(player, hand);
    }

    public boolean estaRecuperando() { return this.dataManager.get(RECUPERANDO); }
    public int getNivelXP() { return this.dataManager.get(NIVEL_XP); }
    public boolean isContratado() { return this.dataManager.get(CONTRATADO); }
    public boolean isSlim() { return this.dataManager.get(MODELO_SLIM); }
    public void setSlim(boolean slim) { this.dataManager.set(MODELO_SLIM, slim); }
    public UUID getDuenoUUID() { return this.dataManager.get(DUENO_UUID).orNull(); }
    public EntityPlayer getDueno() {
        UUID id = getDuenoUUID();
        return id != null ? this.world.getPlayerEntityByUUID(id) : null;
    }

    public boolean esDueno(EntityPlayer player) {
        UUID id = getDuenoUUID();
        return id != null && player != null && id.equals(player.getUniqueID());
    }

    public void setContratado(boolean val, EntityPlayer player) {
        if (isContratado() && !esDueno(player)) return;
        this.dataManager.set(CONTRATADO, val);
        if (val && player != null) {
            this.dataManager.set(DUENO_UUID, Optional.of(player.getUniqueID()));
            this.puntoBase = this.getPosition();
        }
    }

    public int getModo() { return this.dataManager.get(MODO); }
    public void setModo(int modo) {
        this.dataManager.set(MODO, modo);
        if (modo == 1 || modo == 2) {
            this.puntoBase = this.getPosition();
        }
        if (modo == 1) {
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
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
        if (compound.hasKey("CamaHogar")) {
            this.camaHogar = BlockPos.fromLong(compound.getLong("CamaHogar"));
            this.dataManager.set(CAMA_SYNC, Optional.of(this.camaHogar));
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
