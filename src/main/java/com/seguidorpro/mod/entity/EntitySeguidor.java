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
import net.minecraft.item.ItemBow;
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
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import java.util.*;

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
    private static final DataParameter<Float> ANGULO_SUENO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> BLOQUEANDO_SYNC = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> APUNTANDO_ARCO_SYNC = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Optional<BlockPos>> CAMA_SYNC = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.OPTIONAL_BLOCK_POS);

    public final InventoryBasic mochila = new InventoryBasic("Mochila", false, 36);
    public final InventoryBasic equipo = new InventoryBasic("Equipo", false, 6);
    public final InventoryBasic baublesInv = new InventoryBasic("Baubles", false, 7);

    private BlockPos puntoBase, camaHogar, objetivoBloque, bloqueEscape;
    private int xpAcumulada = 0, cooldownTrabajo = 0, progresoPicado = 0, ticksEscape = 0;
    private int cooldownComida = 0;
    private int ticksComiendo = 0;
    private int slotComidaActual = -1;
    private ItemStack armaPreviaComida = ItemStack.EMPTY;
    private boolean yendoADormirPorCuracion = false, yendoADormirPorDueno = false;
    private int ticksBuscandoCama = 0, direccionStrafe = 1;
    private int ticksTensandoArco = 0, cooldownDisparo = 0, cooldownDarComida = 0;
    private int ticksInventarioLleno = 20;
    private int ticksEscaneo = 0;
    private int cooldownEscudo = 0;
    private boolean avisoMochilaLlenaEnviado = false;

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
        this.dataManager.register(ANGULO_SUENO, 0.0F);
        this.dataManager.register(BLOQUEANDO_SYNC, false);
        this.dataManager.register(APUNTANDO_ARCO_SYNC, false);
        this.dataManager.register(CAMA_SYNC, Optional.absent());
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.2D, false) {
            @Override
            public boolean shouldExecute() {
                if (equipo.getStackInSlot(4).getItem() instanceof ItemBow) return false;
                return super.shouldExecute();
            }
        });
        this.tasks.addTask(3, new EntityAIWanderAvoidWater(this, 0.8D) {
            @Override
            public boolean shouldExecute() {
                if (getModo() == 1 || estaRecuperando() || estaDurmiendo() || yendoADormirPorCuracion || yendoADormirPorDueno) {
                    return false;
                }
                return super.shouldExecute();
            }
        });
        this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityLiving>(this, EntityLiving.class, true) {
            @Override
            protected boolean isSuitableTarget(EntityLivingBase target, boolean includeInvincibles) {
                if (target == null || estaRecuperando() || estaDurmiendo()) return false;
                if (getModo() == 1) return false;
                if (!(target instanceof IMob)) return false;
                if (target instanceof EntityPlayer || target instanceof EntitySeguidor) return false;
                return super.isSuitableTarget(target, includeInvincibles);
            }
        });
    }

    public boolean tieneEscudoEquipado() {
        if (this.dataManager.get(BLOQUEANDO_SYNC)) return true;
        return equipo.getStackInSlot(5).getItem() instanceof ItemShield || equipo.getStackInSlot(4).getItem() instanceof ItemShield;
    }

    public ItemStack getEscudoEquipado() {
        if (equipo.getStackInSlot(5).getItem() instanceof ItemShield) return equipo.getStackInSlot(5);
        if (equipo.getStackInSlot(4).getItem() instanceof ItemShield) return equipo.getStackInSlot(4);
        return ItemStack.EMPTY;
    }

    public boolean estaBloqueando() { return this.dataManager.get(BLOQUEANDO_SYNC); }
    public boolean estaApuntandoArco() { return this.dataManager.get(APUNTANDO_ARCO_SYNC); }
    public boolean estaAgachado() { return this.dataManager.get(AGACHADO_SYNC); }
    public boolean estaDurmiendo() { return this.dataManager.get(DURMIENDO_SYNC); }
    public float getAnguloSueno() { return this.dataManager.get(ANGULO_SUENO); }
    public BlockPos getCamaPosSync() { return this.dataManager.get(CAMA_SYNC).orNull(); }

    private void setDurmiendo(boolean durmiendo, BlockPos cama) {
        this.dataManager.set(DURMIENDO_SYNC, durmiendo);
        if (durmiendo && cama != null) {
            this.dataManager.set(CAMA_SYNC, Optional.of(cama));
            this.setSize(0.2F, 0.2F);
            this.setPosition(cama.getX() + 0.5D, cama.getY() + 0.6875D, cama.getZ() + 0.5D);
        } else {
            this.dataManager.set(CAMA_SYNC, Optional.absent());
            this.setSize(0.6F, 1.8F);
            if (cama != null) this.setPosition(cama.getX() + 0.5D, cama.getY() + 1.0D, cama.getZ() + 0.5D);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        if (estaRecuperando() || estaDurmiendo()) return false;
        this.swingArm(EnumHand.MAIN_HAND);
        float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        if (tieneEscudoEquipado()) {
            setBloqueando(true);
            cooldownEscudo = 18;
        }
        boolean golpeo = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
        if (golpeo) {
            ejecutarEsquiveTactico(entityIn);
        }
        return golpeo;
    }

    private void ejecutarEsquiveTactico(Entity objetivo) {
        double dx = this.posX - objetivo.posX;
        double dz = this.posZ - objetivo.posZ;
        double dist = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
        double latX = (-dz / dist) * direccionStrafe * 0.42D + (dx / dist) * 0.25D;
        double latZ = (dx / dist) * direccionStrafe * 0.42D + (dz / dist) * 0.25D;
        this.velocityChanged = true;
        this.addVelocity(latX, 0.16D, latZ);
        if (this.rand.nextBoolean()) direccionStrafe = -direccionStrafe;
        cooldownEscudo = 24;
    }

    @Override
    public void setAttackTarget(EntityLivingBase entitylivingbaseIn) {
        if (estaRecuperando() || estaDurmiendo() || getModo() == 1 || entitylivingbaseIn instanceof EntityPlayer || entitylivingbaseIn instanceof EntitySeguidor) {
            return;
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
            despertar();
        }

        if (tieneEscudoEquipado() && !source.isUnblockable()) {
            ItemStack escudo = getEscudoEquipado();
            if (!escudo.isEmpty()) {
                this.world.playSound(null, this.getPosition(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.NEUTRAL, 1.0F, 0.9F + this.rand.nextFloat() * 0.2F);
                if (this.world instanceof WorldServer) {
                    ((WorldServer) this.world).spawnParticle(EnumParticleTypes.CRIT, this.posX, this.posY + 1.1D, this.posZ, 6, 0.3D, 0.3D, 0.3D, 0.1D);
                }
                escudo.damageItem(Math.max(1, (int) amount), this);
                if (source.getTrueSource() instanceof EntityLivingBase) {
                    ((EntityLivingBase) source.getTrueSource()).knockBack(this, 0.45F, this.posX - source.getTrueSource().posX, this.posZ - source.getTrueSource().posZ);
                }
                ejecutarEsquiveTactico(source.getTrueSource() != null ? source.getTrueSource() : this);
                return false;
            }
        }

        if (source.getImmediateSource() instanceof EntityArrow) {
            Entity atacante = source.getTrueSource();
            if (atacante instanceof EntityLivingBase && !(atacante instanceof EntityPlayer) && !(atacante instanceof EntitySeguidor)) {
                this.setAttackTarget((EntityLivingBase) atacante);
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
            String idioma = LangHelper.getLang(dueno);
            if (dueno != null && !world.isRemote) {
                dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "low_hp", this.getCustomNameTag())));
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

        if (cooldownEscudo > 0) {
            cooldownEscudo--;
            if (cooldownEscudo == 0) this.dataManager.set(BLOQUEANDO_SYNC, false);
        }
        if (cooldownComida > 0) cooldownComida--;
        if (cooldownDisparo > 0) cooldownDisparo--;
        if (cooldownDarComida > 0) cooldownDarComida--;

        if (estaRecuperando()) {
            this.motionX = 0;
            this.motionZ = 0;
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            if (this.ticksExisted % 20 == 0) {
                float nuevaSalud = Math.min(this.getMaxHealth(), this.getHealth() + 1.0F);
                this.setHealth(nuevaSalud);
                if (nuevaSalud >= this.getMaxHealth()) {
                    this.dataManager.set(RECUPERANDO, false);
                    EntityPlayer dueno = getDueno();
                    String idioma = LangHelper.getLang(dueno);
                    if (dueno != null) {
                        dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "recovered", this.getCustomNameTag())));
                    }
                }
            }
            return;
        }

        gestionarCombateDistanciaOCuerpo();
        procesarComidaYDescanso();

        if (++ticksEscaneo >= 20) {
            ticksEscaneo = 0;
            organizarInventarioAutomaticamente();
        }

        if (ticksComiendo > 0) {
            ticksComiendo--;
            return;
        }

        EntityPlayer dueno = getDueno();
        if (isContratado() && dueno != null) {
            this.dataManager.set(AGACHADO_SYNC, dueno.isSneaking());
            if (cooldownDarComida == 0 && dueno.getFoodStats().getFoodLevel() <= 14) {
                alimentarDuenoSiTieneHambre(dueno);
            }
        }

        if (isContratado()) {
            recogerItemsYOrbesCercanos(dueno);
        }

        if (isContratado() && dueno != null) {
            if (this.ticksExisted % 20 == 0) {
                MascotaScanner.revisarMascotas(this);
                WolfCompanionScanner.gestionarLobos(this, dueno, getModo() == 1);
            }

            gestionarSuenoConDueno(dueno);
            if (estaDurmiendo()) {
                this.motionX = 0;
                this.motionZ = 0;
                if (this.ticksExisted % 20 == 0) {
                    this.heal(1.0F);
                }
                return;
            }

            if (dueno != null && !dueno.isPlayerSleeping()) {
                if (yendoADormirPorDueno) {
                    yendoADormirPorDueno = false;
                }
                if (this.getHealth() < this.getMaxHealth() && !yendoADormirPorCuracion) {
                    intentarComerParaCurarse();
                }
            }

            int modo = getModo();
            if (modo == 0 && dueno != null && !yendoADormirPorCuracion && !yendoADormirPorDueno) {
                seguirConEscape(dueno);
            } else if (modo == 1) {
                this.setAttackTarget(null);
                this.getNavigator().clearPath();
                this.motionX = 0;
                this.motionZ = 0;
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
            bloqueEscape = null;
            ticksEscape = 0;
            this.setPositionAndUpdate(dueno.posX, dueno.posY, dueno.posZ);
            return;
        }
        if (dist <= 16.0D) {
            bloqueEscape = null;
            ticksEscape = 0;
            return;
        }
        if (this.getAttackTarget() != null) return;

        if (bloqueEscape != null) {
            if (this.world.isAirBlock(bloqueEscape) || this.getDistanceSq(bloqueEscape) > 25.0D) {
                bloqueEscape = null;
                ticksEscape = 0;
            } else {
                this.getLookHelper().setLookPosition(bloqueEscape.getX() + 0.5D, bloqueEscape.getY() + 0.5D, bloqueEscape.getZ() + 0.5D, 30.0F, 30.0F);
                if (this.ticksExisted % 5 == 0) this.swingArm(EnumHand.MAIN_HAND);
                int tiempoReq = EquipmentScanner.obtenerTicksPicado(this, world, bloqueEscape);
                if (++ticksEscape >= tiempoReq) {
                    EscapeMiningHelper.picarBloqueEscape(this, bloqueEscape);
                    bloqueEscape = null;
                    ticksEscape = 0;
                }
                return;
            }
        }

        boolean moviendo = this.getNavigator().tryMoveToEntityLiving(dueno, 1.25D);
        if (!moviendo || this.getNavigator().noPath()) {
            if (++ticksEscape % 20 == 0) {
                BlockPos obstaculo = EscapeMiningHelper.encontrarBloqueEscape(this, dueno);
                if (obstaculo != null) {
                    bloqueEscape = obstaculo;
                    ticksEscape = 0;
                }
            }
        } else {
            ticksEscape = 0;
        }
    }

    private void gestionarCombateDistanciaOCuerpo() {
        EntityLivingBase objetivo = this.getAttackTarget();
        if (objetivo == null || !objetivo.isEntityAlive()) {
            this.dataManager.set(APUNTANDO_ARCO_SYNC, false);
            ticksTensandoArco = 0;
            return;
        }

        double distSq = this.getDistanceSq(objetivo);
        boolean lejosOVolando = distSq > 49.0D || !objetivo.onGround || (objetivo.posY - this.posY) > 2.5D;

        if (lejosOVolando && EquipmentScanner.tieneFlechasDisponibles(this)) {
            if (EquipmentScanner.equiparMejorArco(this)) {
                this.getNavigator().clearPath();
                this.getLookHelper().setLookPositionWithEntity(objetivo, 30.0F, 30.0F);
                this.dataManager.set(APUNTANDO_ARCO_SYNC, true);
                this.dataManager.set(BLOQUEANDO_SYNC, false);
                ticksTensandoArco++;
                if (ticksTensandoArco >= 22 && cooldownDisparo == 0) {
                    dispararFlechaA(objetivo);
                    ticksTensandoArco = 0;
                    cooldownDisparo = 18;
                }
                return;
            }
        }

        this.dataManager.set(APUNTANDO_ARCO_SYNC, false);
        ticksTensandoArco = 0;
        EquipmentScanner.equiparMejorArmaYEscudo(this);
    }

    private void dispararFlechaA(EntityLivingBase objetivo) {
        ItemStack arco = equipo.getStackInSlot(4);
        if (!(arco.getItem() instanceof ItemBow)) return;
        if (!EquipmentScanner.consumirUnaFlecha(this, arco)) return;

        EntityArrow flecha = EquipmentScanner.crearFlechaEncantada(this.world, this, arco);
        double dx = objetivo.posX - this.posX;
        double dy = objetivo.getEntityBoundingBox().minY + (double) (objetivo.height / 3.0F) - flecha.posY;
        double dz = objetivo.posZ - this.posZ;
        double horiz = MathHelper.sqrt(dx * dx + dz * dz);
        flecha.shoot(dx, dy + horiz * 0.20000000298023224D, dz, 1.6F, 4.0F);
        this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_SKELETON_SHOOT, SoundCategory.NEUTRAL, 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
        this.world.spawnEntity(flecha);
        arco.damageItem(1, this);
        this.swingArm(EnumHand.MAIN_HAND);
    }

    private void recogerItemsYOrbesCercanos(EntityPlayer dueno) {
        List<AxisAlignedBB> areas = new ArrayList<AxisAlignedBB>();
        areas.add(this.getEntityBoundingBox().grow(5.0D));
        if (dueno != null && this.getDistanceSq(dueno) < 900.0D) {
            areas.add(dueno.getEntityBoundingBox().grow(5.0D));
        }

        EntityItem itemLejano = null;
        double mejorDist = Double.MAX_VALUE;

        for (AxisAlignedBB box : areas) {
            for (EntityXPOrb orb : this.world.getEntitiesWithinAABB(EntityXPOrb.class, box)) {
                if (!orb.isDead && this.getDistanceSq(orb) <= 12.0D) {
                    ganarXP(orb.getXpValue());
                    orb.setDead();
                }
            }
            for (EntityItem it : this.world.getEntitiesWithinAABB(EntityItem.class, box)) {
                if (!it.isDead && !it.cannotPickup()) {
                    double d = this.getDistanceSq(it);
                    if (d <= 6.25D) {
                        ItemStack sobrante = guardarEnMochila(it.getItem().copy());
                        if (sobrante.isEmpty()) it.setDead();
                        else it.setItem(sobrante);
                    } else if (d < mejorDist) {
                        mejorDist = d;
                        itemLejano = it;
                    }
                }
            }
        }

        if (itemLejano != null && this.getAttackTarget() == null && getModo() != 1 && getModo() != 4 && getModo() != 5) {
            this.getNavigator().tryMoveToEntityLiving(itemLejano, 1.15D);
        }
    }

    private void alimentarDuenoSiTieneHambre(EntityPlayer dueno) {
        ItemStack comida = extraerComidaDeMochilaOMochilas();
        if (comida.isEmpty()) return;

        this.swingArm(EnumHand.MAIN_HAND);
        double dx = dueno.posX - this.posX;
        double dy = (dueno.posY + dueno.getEyeHeight() * 0.5D) - (this.posY + 1.2D);
        double dz = dueno.posZ - this.posZ;
        EntityItem drop = new EntityItem(this.world, this.posX, this.posY + 1.2D, this.posZ, comida);
        drop.setPickupDelay(10);
        double dist = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
        drop.motionX = (dx / dist) * 0.35D;
        drop.motionY = 0.25D + (dy / dist) * 0.1D;
        drop.motionZ = (dz / dist) * 0.35D;
        this.world.spawnEntity(drop);

        cooldownDarComida = 120;
        String idioma = LangHelper.getLang(dueno);
        dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "gave_food", this.getCustomNameTag())));
    }

    private ItemStack extraerComidaDeMochilaOMochilas() {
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

    public void organizarInventarioAutomaticamente() {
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
        List<ItemStack> lista = new ArrayList<ItemStack>();
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty()) lista.add(st);
            mochila.setInventorySlotContents(i, ItemStack.EMPTY);
        }
        Collections.sort(lista, new Comparator<ItemStack>() {
            @Override
            public int compare(ItemStack s1, ItemStack s2) {
                return Integer.compare(EquipmentScanner.prioridadOrden(s1), EquipmentScanner.prioridadOrden(s2));
            }
        });
        for (int i = 0; i < lista.size(); i++) {
            mochila.setInventorySlotContents(i, lista.get(i));
        }
    }

    private void gestionarSuenoConDueno(EntityPlayer dueno) {
        if (dueno.isPlayerSleeping()) {
            if (!estaDurmiendo()) {
                yendoADormirPorDueno = true;
                BlockPos cama = obtenerOCrearCamaDestino();
                if (cama != null) {
                    if (this.getDistanceSq(cama) <= 6.25D) {
                        acostarseEnCama(cama);
                    } else {
                        this.getNavigator().tryMoveToXYZ(cama.getX() + 0.5D, cama.getY(), cama.getZ() + 0.5D, 1.15D);
                    }
                }
            }
        } else if (estaDurmiendo() && yendoADormirPorDueno) {
            despertar();
        }
    }

    private void procesarComidaYDescanso() {
        if (ticksComiendo > 0) {
            this.motionX = 0;
            this.motionZ = 0;
            if (ticksComiendo % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
                this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.8F, 1.0F);
            }
            if (ticksComiendo == 1 && slotComidaActual >= 0) {
                ItemStack comida = mochila.getStackInSlot(slotComidaActual);
                if (!comida.isEmpty() && comida.getItem() instanceof ItemFood) {
                    ItemFood food = (ItemFood) comida.getItem();
                    this.heal(Math.max(2.0F, food.getHealAmount(comida)));
                    comida.shrink(1);
                    if (comida.isEmpty()) mochila.setInventorySlotContents(slotComidaActual, ItemStack.EMPTY);
                }
                equipo.setInventorySlotContents(4, armaPreviaComida);
                sincronizarEquipoVisible();
                slotComidaActual = -1;
                cooldownComida = 40;
            }
            return;
        }

        if (yendoADormirPorCuracion) {
            BlockPos camaDestino = obtenerOCrearCamaDestino();
            if (this.getHealth() >= this.getMaxHealth()) {
                despertar();
                return;
            }
            if (camaDestino == null) {
                yendoADormirPorCuracion = false;
                return;
            }
            if (!estaDurmiendo()) {
                if (this.getDistanceSq(camaDestino) <= 6.25D) {
                    acostarseEnCama(camaDestino);
                } else {
                    this.getNavigator().tryMoveToXYZ(camaDestino.getX() + 0.5D, camaDestino.getY(), camaDestino.getZ() + 0.5D, 1.15D);
                    if (++ticksBuscandoCama > 200) {
                        yendoADormirPorCuracion = false;
                        ticksBuscandoCama = 0;
                    }
                }
            }
        }
    }

    private void acostarseEnCama(BlockPos cama) {
        this.getNavigator().clearPath();
        IBlockState state = world.getBlockState(cama);
        float angulo = 0.0F;
        if (state.getBlock() instanceof BlockBed) {
            EnumFacing facing = state.getValue(BlockBed.FACING);
            angulo = facing.getHorizontalAngle();
        }
        this.dataManager.set(ANGULO_SUENO, angulo);
        setDurmiendo(true, cama);
    }

    public void despertar() {
        BlockPos cama = getCamaPosSync();
        yendoADormirPorCuracion = false;
        yendoADormirPorDueno = false;
        ticksBuscandoCama = 0;
        setDurmiendo(false, cama);
    }

    private BlockPos obtenerOCrearCamaDestino() {
        if (camaHogar != null && world.getBlockState(camaHogar).getBlock() instanceof BlockBed) {
            return camaHogar;
        }
        BlockPos libre = HogarScanner.buscarCamaEnHogar(this.world, this.getPosition(), 20);
        if (libre != null) {
            this.camaHogar = libre;
            return libre;
        }
        return null;
    }

    private void intentarComerParaCurarse() {
        if (cooldownComida > 0 || ticksComiendo > 0) return;
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                armaPreviaComida = equipo.getStackInSlot(4).copy();
                equipo.setInventorySlotContents(4, st.copy());
                sincronizarEquipoVisible();
                slotComidaActual = i;
                ticksComiendo = 24;
                return;
            }
        }
        ItemStack deMochila = UsefulBackpacksScanner.extraerComidaDeMochilas(this);
        if (!deMochila.isEmpty()) {
            guardarEnMochila(deMochila);
            intentarComerParaCurarse();
            return;
        }
        if (!yendoADormirPorCuracion && isContratado()) {
            EntityPlayer dueno = getDueno();
            String idioma = LangHelper.getLang(dueno);
            if (dueno != null) {
                dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "no_food_sleep", this.getCustomNameTag())));
            }
            yendoADormirPorCuracion = true;
            ticksBuscandoCama = 0;
        }
    }

    public void iniciarMineria(EntityPlayer player) {
        String idioma = LangHelper.getLang(player);
        if (!EquipmentScanner.equiparMejorPicoParaBloque(this, null)) {
            player.sendMessage(new TextComponentString(LangHelper.msg(idioma, "no_pickaxe", this.getCustomNameTag())));
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.progresoPicado = 0;
        setModo(4);
        player.sendMessage(new TextComponentString(LangHelper.msg(idioma, "mining_start", this.getCustomNameTag())));
    }

    public void iniciarTala(EntityPlayer player) {
        String idioma = LangHelper.getLang(player);
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            player.sendMessage(new TextComponentString(LangHelper.msg(idioma, "no_axe", this.getCustomNameTag())));
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.progresoPicado = 0;
        setModo(5);
        player.sendMessage(new TextComponentString(LangHelper.msg(idioma, "chopping_start", this.getCustomNameTag())));
    }

    private void ejecutarMineria() {
        EntityPlayer dueno = getDueno();
        String idioma = LangHelper.getLang(dueno);
        if (cooldownTrabajo > 0) { cooldownTrabajo--; return; }

        if (objetivoBloque == null || !ModBlockScanner.esMineral(world, objetivoBloque)) {
            objetivoBloque = buscarMineralCercanoPrimero();
            if (objetivoBloque == null) {
                objetivoBloque = buscarBloqueCercano(true, 50);
            }
            progresoPicado = 0;
            if (objetivoBloque == null) {
                if (dueno != null) dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "no_more_ores", this.getCustomNameTag())));
                setModo(0);
                return;
            }
        }

        if (!EquipmentScanner.equiparMejorPicoParaBloque(this, world.getBlockState(objetivoBloque))) {
            if (dueno != null) dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "no_pickaxe", this.getCustomNameTag())));
            setModo(0);
            return;
        }

        if (this.getDistanceSq(objetivoBloque) > 12.25D) {
            progresoPicado = 0;
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            if (progresoPicado % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
                mostrarParticulasBloque(objetivoBloque);
            }
            int tiempoNecesario = EquipmentScanner.obtenerTicksPicado(this, world, objetivoBloque);
            progresoPicado++;
            if (progresoPicado >= tiempoNecesario) {
                world.destroyBlock(objetivoBloque, true);
                equipo.getStackInSlot(4).damageItem(1, this);
                objetivoBloque = null;
                progresoPicado = 0;
                cooldownTrabajo = 4;
            }
        }
    }

    private void ejecutarTala() {
        EntityPlayer dueno = getDueno();
        String idioma = LangHelper.getLang(dueno);
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            if (dueno != null) dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "no_axe", this.getCustomNameTag())));
            setModo(0);
            return;
        }
        if (cooldownTrabajo > 0) { cooldownTrabajo--; return; }

        if (objetivoBloque == null || !ModBlockScanner.esTroncoNatural(world, objetivoBloque)) {
            BlockPos encontrado = buscarTroncoCercanoPrimero();
            if (encontrado == null) {
                encontrado = buscarBloqueCercano(false, 35);
            }
            objetivoBloque = encontrado != null ? ModBlockScanner.obtenerTroncoBase(world, encontrado) : null;
            progresoPicado = 0;
            if (objetivoBloque == null) {
                if (dueno != null) dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "no_more_trees", this.getCustomNameTag())));
                setModo(0);
                return;
            }
        }

        if (this.getDistanceSq(objetivoBloque) > 12.25D) {
            progresoPicado = 0;
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            if (progresoPicado % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
                mostrarParticulasBloque(objetivoBloque);
            }
            progresoPicado++;
            if (progresoPicado >= 14) {
                derribarArbolCompletoDesdeBase(objetivoBloque);
                objetivoBloque = null;
                progresoPicado = 0;
                cooldownTrabajo = 6;
            }
        }
    }

    private void mostrarParticulasBloque(BlockPos pos) {
        if (this.world instanceof WorldServer) {
            IBlockState state = world.getBlockState(pos);
            ((WorldServer) this.world).spawnParticle(EnumParticleTypes.BLOCK_CRACK, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 4, 0.25D, 0.25D, 0.25D, 0.05D, net.minecraft.block.Block.getStateId(state));
        }
    }

    private void derribarArbolCompletoDesdeBase(BlockPos base) {
        Queue<BlockPos> cola = new LinkedList<BlockPos>();
        Set<BlockPos> visitados = new HashSet<BlockPos>();
        cola.add(base);
        visitados.add(base);
        int rotos = 0;

        while (!cola.isEmpty() && rotos < 260) {
            BlockPos actual = cola.poll();
            boolean esTronco = ModBlockScanner.esTroncoNatural(world, actual);
            boolean esHoja = ModBlockScanner.esHojaArbol(world, actual);

            if (esTronco || esHoja) {
                world.destroyBlock(actual, true);
                if (esTronco) {
                    equipo.getStackInSlot(4).damageItem(1, this);
                }
                rotos++;
                int radio = esTronco ? 2 : 1;
                for (int dx = -radio; dx <= radio; dx++) {
                    for (int dy = -1; dy <= 2; dy++) {
                        for (int dz = -radio; dz <= radio; dz++) {
                            BlockPos vecino = actual.add(dx, dy, dz);
                            if (!visitados.contains(vecino) && (ModBlockScanner.esTroncoNatural(world, vecino) || ModBlockScanner.esHojaArbol(world, vecino))) {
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
        BlockPos centro = this.getPosition();
        BlockPos mejor = null;
        double mejorDist = Double.MAX_VALUE;
        for (int dx = -6; dx <= 6; dx++) {
            for (int dy = -4; dy <= 5; dy++) {
                for (int dz = -6; dz <= 6; dz++) {
                    BlockPos pos = centro.add(dx, dy, dz);
                    if (ModBlockScanner.esMineral(world, pos)) {
                        double d = this.getDistanceSq(pos);
                        if (d < mejorDist) { mejorDist = d; mejor = pos; }
                    }
                }
            }
        }
        return mejor;
    }

    private BlockPos buscarTroncoCercanoPrimero() {
        BlockPos centro = this.getPosition();
        BlockPos mejor = null;
        double mejorDist = Double.MAX_VALUE;
        for (int dx = -12; dx <= 12; dx++) {
            for (int dy = -3; dy <= 8; dy++) {
                for (int dz = -12; dz <= 12; dz++) {
                    BlockPos pos = centro.add(dx, dy, dz);
                    if (ModBlockScanner.esTroncoNatural(world, pos)) {
                        double d = this.getDistanceSq(pos);
                        if (d < mejorDist) { mejorDist = d; mejor = pos; }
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
                    boolean coincide = buscarMineral ? ModBlockScanner.esMineral(world, pos) : ModBlockScanner.esTroncoNatural(world, pos);
                    if (coincide) {
                        double d = this.getDistanceSq(pos);
                        if (d < mejorDist) { mejorDist = d; mejor = pos; }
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
                    if (stack.isEmpty()) return ItemStack.EMPTY;
                }
            }
        }

        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            if (mochila.getStackInSlot(i).isEmpty()) {
                mochila.setInventorySlotContents(i, stack.copy());
                avisoMochilaLlenaEnviado = false;
                return ItemStack.EMPTY;
            }
        }

        EntityPlayer dueno = getDueno();
        String idioma = LangHelper.getLang(dueno);
        if (UsefulBackpacksScanner.tieneMochilasEnInventario(this)) {
            if (!avisoMochilaLlenaEnviado && dueno != null) {
                dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "using_backpack", this.getCustomNameTag())));
                avisoMochilaLlenaEnviado = true;
            }
            ItemStack sobrante = UsefulBackpacksScanner.guardarEnMochilas(this, stack);
            if (!sobrante.isEmpty() && dueno != null) {
                dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "all_backpacks_full", this.getCustomNameTag())));
            }
            return sobrante;
        }

        if (!avisoMochilaLlenaEnviado && dueno != null) {
            dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "inv_full", this.getCustomNameTag())));
            avisoMochilaLlenaEnviado = true;
        }
        return stack;
    }

    public void asignarHogar(EntityPlayer player) {
        String idioma = LangHelper.getLang(player);
        BlockPos encontrada = HogarScanner.buscarCamaEnHogar(this.world, this.getPosition(), 20);
        if (encontrada != null) {
            this.camaHogar = encontrada;
            this.puntoBase = encontrada;
            setModo(3);
            player.sendMessage(new TextComponentString(LangHelper.msg(idioma, "home_set", this.getCustomNameTag(), encontrada.getX(), encontrada.getY(), encontrada.getZ())));
        } else {
            player.sendMessage(new TextComponentString(LangHelper.msg(idioma, "home_not_found", this.getCustomNameTag())));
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
            String idioma = LangHelper.getLang(dueno);
            if (dueno != null && !world.isRemote) {
                dueno.sendMessage(new TextComponentString(LangHelper.msg(idioma, "level_up", this.getCustomNameTag(), String.valueOf(nuevoNivel))));
            }
        }
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (hand == EnumHand.MAIN_HAND) {
            if (estaRecuperando()) return true;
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
                    player.sendMessage(new TextComponentString(LangHelper.msg(LangHelper.getLang(player), "not_yours")));
                }
                return true;
            }
            if (player.isSneaking()) {
                if (!world.isRemote) {
                    int siguienteModo = (getModo() + 1) % 3;
                    setModo(siguienteModo);
                    String idioma = LangHelper.getLang(player);
                    String nombreModo = siguienteModo == 0 ? LangHelper.msg(idioma, "mode_follow") : (siguienteModo == 1 ? LangHelper.msg(idioma, "mode_stay") : LangHelper.msg(idioma, "mode_patrol"));
                    player.sendMessage(new TextComponentString(this.getCustomNameTag() + ": " + nombreModo));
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
    public void setBloqueando(boolean bloq) { this.dataManager.set(BLOQUEANDO_SYNC, bloq); }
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
        if (modo == 1 || modo == 2) this.puntoBase = this.getPosition();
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
        String nombre = getDuenoNombre();
        if (nombre != null && !nombre.isEmpty()) compound.setString("DuenoNombre", nombre);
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
        if (compound.hasUniqueId("Dueno")) this.dataManager.set(DUENO_UUID, Optional.of(compound.getUniqueId("Dueno")));
        if (compound.hasKey("DuenoNombre")) this.dataManager.set(DUENO_NOMBRE, compound.getString("DuenoNombre"));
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
            if (slot < inv.getSizeInventory()) inv.setInventorySlotContents(slot, new ItemStack(tag));
        }
    }
}
