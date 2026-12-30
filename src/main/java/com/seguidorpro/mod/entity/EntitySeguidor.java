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
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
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
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.*;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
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
    private static final DataParameter<Integer> TICKS_MUERTO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> DURMIENDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);

    public final InventoryBasic mochila = new InventoryBasic("Mochila", false, 36);
    public final InventoryBasic equipo = new InventoryBasic("Equipo", false, 6);
    public final InventoryBasic baublesInv = new InventoryBasic("Baubles", false, 7);

    private BlockPos puntoBase;
    private BlockPos camaHogar;
    private BlockPos objetivoBloque;
    private int xpAcumulada = 0;
    private int ticksPicando = 0;
    private int ticksNecesariosPicado = 20;
    private int cooldownComer = 0;
    private int cooldownAlimentarDueno = 0;
    private int ticksBloqueando = 0;
    private int cooldownArco = 0;
    private int ticksAtascado = 0;
    private double ultimaPosX = 0;
    private double ultimaPosZ = 0;
    private boolean avisoMochilaUsada = false;
    private boolean avisoMochilasLlenas = false;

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
        this.dataManager.register(DURMIENDO, false);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.2D, false) {
            @Override
            public boolean shouldExecute() {
                if (estaMuerto() || isDurmiendo() || getModo() == 1) return false;
                EntityLivingBase target = EntitySeguidor.this.getAttackTarget();
                if (target != null && debeUsarArcoContra(target)) return false;
                return super.shouldExecute();
            }
        });
        this.tasks.addTask(3, new EntityAIWanderAvoidWater(this, 0.8D) {
            @Override
            public boolean shouldExecute() {
                if (estaMuerto() || isDurmiendo() || getModo() == 1 || getModo() == 4 || getModo() == 5) return false;
                return super.shouldExecute();
            }
        });
        this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F) {
            @Override
            public boolean shouldExecute() {
                if (estaMuerto() || isDurmiendo() || getModo() == 1) return false;
                return super.shouldExecute();
            }
        });
        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityLiving>(this, EntityLiving.class, true) {
            @Override
            public boolean shouldExecute() {
                if (estaMuerto() || isDurmiendo() || getModo() == 1) return false;
                return super.shouldExecute();
            }

            @Override
            protected boolean isSuitableTarget(EntityLivingBase target, boolean includeInvincibles) {
                if (target == null || estaMuerto() || isDurmiendo() || getModo() == 1) return false;
                if (!(target instanceof IMob)) return false;
                if (target instanceof EntityPlayer || target instanceof EntitySeguidor) return false;
                return super.isSuitableTarget(target, includeInvincibles);
            }
        });
    }

    private boolean debeUsarArcoContra(EntityLivingBase target) {
        if (target == null) return false;
        double distSq = this.getDistanceSq(target);
        boolean lejosOVolando = distSq > 36.0D || !target.onGround || (target.posY - this.posY) > 2.5D;
        return lejosOVolando && EquipmentScanner.tieneFlechasDisponibles(this);
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        if (estaMuerto() || isDurmiendo() || getModo() == 1) return false;
        EquipmentScanner.equiparMejorArmaYEscudo(this);
        this.swingArm(EnumHand.MAIN_HAND);
        float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        ItemStack mano = equipo.getStackInSlot(4);
        if (mano.getItem() instanceof ItemSword) {
            dmg += ((ItemSword) mano.getItem()).getAttackDamage() + 3.0F;
        } else if (mano.getItem() instanceof ItemAxe) {
            dmg += 5.0F;
        }
        boolean golpe = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
        if (golpe && !mano.isEmpty()) {
            mano.damageItem(1, this);
        }
        return golpe;
    }

    @Override
    public void setAttackTarget(EntityLivingBase entitylivingbaseIn) {
        if (estaMuerto() || isDurmiendo() || getModo() == 1 || entitylivingbaseIn instanceof EntityPlayer || entitylivingbaseIn instanceof EntitySeguidor) {
            super.setAttackTarget(null);
            return;
        }
        super.setAttackTarget(entitylivingbaseIn);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (estaMuerto()) return false;
        if (isDurmiendo()) setDurmiendo(false);
        if (source.getTrueSource() instanceof EntityPlayer && esDueno((EntityPlayer) source.getTrueSource())) {
            return false;
        }

        if (tieneEscudoEquipado() && source.getImmediateSource() != null) {
            boolean esFlecha = source.getImmediateSource() instanceof EntityArrow;
            if (esFlecha || this.rand.nextFloat() < 0.65F) {
                this.ticksBloqueando = 18;
                this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.0F, 0.9F + this.rand.nextFloat() * 0.2F);
                if (source.getTrueSource() instanceof EntityLivingBase) {
                    EntityLivingBase atacante = (EntityLivingBase) source.getTrueSource();
                    double dx = atacante.posX - this.posX;
                    double dz = atacante.posZ - this.posZ;
                    atacante.knockBack(this, 0.45F, -dx, -dz);
                    float lado = this.rand.nextBoolean() ? 0.55F : -0.55F;
                    this.getMoveHelper().strafe(-0.35F, lado);
                }
                ItemStack off = equipo.getStackInSlot(5);
                if (off.getItem() instanceof ItemShield) {
                    off.damageItem(1, this);
                }
                return false;
            }
        }

        if (this.getHealth() - amount <= 1.0F && isContratado()) {
            this.setHealth(1.0F);
            this.dataManager.set(TICKS_MUERTO, 200);
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            enviarMensaje("msg.seguidorpro.recovering");
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    public boolean tieneEscudoEquipado() {
        return equipo.getStackInSlot(5).getItem() instanceof ItemShield || equipo.getStackInSlot(4).getItem() instanceof ItemShield;
    }

    public boolean estaBloqueando() {
        return ticksBloqueando > 0 && tieneEscudoEquipado();
    }

    public boolean estaApuntandoArco() {
        return equipo.getStackInSlot(4).getItem() instanceof ItemBow && this.getAttackTarget() != null && debeUsarArcoContra(this.getAttackTarget());
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote) return;

        if (ticksBloqueando > 0) ticksBloqueando--;
        if (cooldownComer > 0) cooldownComer--;
        if (cooldownAlimentarDueno > 0) cooldownAlimentarDueno--;
        if (cooldownArco > 0) cooldownArco--;

        sincronizarEquipoVisible();
        BaublesScanner.actualizarEfectosBaubles(this);

        int recup = getTicksMuerto();
        if (recup > 0) {
            this.motionX = 0;
            this.motionZ = 0;
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            this.dataManager.set(TICKS_MUERTO, recup - 1);
            if (recup % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(Math.max(1.0F, this.getMaxHealth() / 10.0F));
                if (this.world instanceof WorldServer) {
                    ((WorldServer) this.world).spawnParticle(EnumParticleTypes.HEART, this.posX, this.posY + 1.8D, this.posZ, 3, 0.3D, 0.2D, 0.3D, 0.0D);
                }
            }
            if (recup - 1 == 0) {
                this.setHealth(this.getMaxHealth());
                enviarMensaje("msg.seguidorpro.recovered");
            }
            return;
        }

        if (this.ticksExisted % 30 == 0) {
            EquipmentScanner.equiparMejorArmadura(this);
            organizarInventario();
        }

        if (this.ticksExisted % 25 == 0 && isContratado()) {
            WolfCompanionScanner.actualizarLobos(this);
        }

        EntityLivingBase objetivo = this.getAttackTarget();
        if (objetivo != null && objetivo.isEntityAlive() && getModo() != 1) {
            if (debeUsarArcoContra(objetivo) && EquipmentScanner.equiparMejorArco(this)) {
                this.getNavigator().clearPath();
                this.getLookHelper().setLookPositionWithEntity(objetivo, 30.0F, 30.0F);
                if (cooldownArco <= 0 && this.canEntityBeSeen(objetivo)) {
                    dispararFlechaA(objetivo);
                    cooldownArco = 28;
                }
            } else {
                EquipmentScanner.equiparMejorArmaYEscudo(this);
            }
        }

        if (this.getHealth() < this.getMaxHealth() * 0.75F && cooldownComer <= 0) {
            if (!intentarComerParaCurarse()) {
                if (camaHogar != null && !isDurmiendo() && this.getAttackTarget() == null) {
                    setDurmiendo(true);
                    enviarMensaje("msg.seguidorpro.no_food_sleep");
                }
            }
        }

        EntityPlayer dueno = getDueno();
        if (isContratado() && dueno != null) {
            this.setSneaking(dueno.isSneaking());

            if (dueno.getFoodStats().getFoodLevel() <= 14 && cooldownAlimentarDueno <= 0) {
                alimentarDuenoSiTieneHambre(dueno);
            }

            if (dueno.isPlayerSleeping()) {
                if (camaHogar == null) {
                    BlockPos camaCercana = HogarScanner.buscarCamaEnHogar(this.world, this.getPosition(), 20);
                    if (camaCercana != null) camaHogar = camaCercana;
                }
                if (camaHogar != null && !isDurmiendo()) {
                    setDurmiendo(true);
                }
            } else if (isDurmiendo() && this.getHealth() >= this.getMaxHealth() * 0.9F) {
                setDurmiendo(false);
            }
        }

        if (isDurmiendo()) {
            gestionarSuenoEnCama();
            return;
        }

        recogerItemsYOrbes(dueno);

        if (isContratado() && dueno != null) {
            if (this.ticksExisted % 20 == 0) {
                MascotaScanner.revisarMascotas(this);
            }

            int modo = getModo();
            if (modo == 1) {
                this.setAttackTarget(null);
                this.getNavigator().clearPath();
                this.motionX = 0;
                this.motionZ = 0;
            } else if (modo == 0) {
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
        if (dist > 576.0D) {
            this.setPositionAndUpdate(dueno.posX, dueno.posY, dueno.posZ);
            ticksAtascado = 0;
            return;
        }
        if (dist > 16.0D && this.getAttackTarget() == null) {
            this.getNavigator().tryMoveToEntityLiving(dueno, 1.25D);
            double mov = Math.abs(this.posX - ultimaPosX) + Math.abs(this.posZ - ultimaPosZ);
            if (mov < 0.05D) {
                ticksAtascado++;
            } else {
                ticksAtascado = 0;
            }
            ultimaPosX = this.posX;
            ultimaPosZ = this.posZ;

            if (ticksAtascado >= 35) {
                BlockPos obstaculo = buscarObstaculoEscapeLocal(dueno);
                if (obstaculo != null && !world.isAirBlock(obstaculo)) {
                    IBlockState st = world.getBlockState(obstaculo);
                    if (st.getBlockHardness(world, obstaculo) >= 0.0F) {
                        EquipmentScanner.equiparMejorPicoParaBloque(this, st);
                        this.swingArm(EnumHand.MAIN_HAND);
                        world.destroyBlock(obstaculo, true);
                        ticksAtascado = 15;
                    }
                }
            }
        } else {
            ticksAtascado = 0;
        }
    }

    private BlockPos buscarObstaculoEscapeLocal(EntityPlayer dueno) {
        double dx = dueno.posX - this.posX;
        double dz = dueno.posZ - this.posZ;
        int stepX = Math.abs(dx) >= Math.abs(dz) ? (dx >= 0 ? 1 : -1) : 0;
        int stepZ = Math.abs(dz) > Math.abs(dx) ? (dz >= 0 ? 1 : -1) : 0;
        BlockPos base = this.getPosition();
        BlockPos frenteOjos = base.add(stepX, 1, stepZ);
        if (!world.isAirBlock(frenteOjos)) return frenteOjos;
        BlockPos frentePies = base.add(stepX, 0, stepZ);
        if (!world.isAirBlock(frentePies)) return frentePies;
        BlockPos arriba = base.up(2);
        if (!world.isAirBlock(arriba)) return arriba;
        return null;
    }

    private void dispararFlechaA(EntityLivingBase target) {
        ItemStack arco = equipo.getStackInSlot(4);
        if (!(arco.getItem() instanceof ItemBow)) return;
        if (!EquipmentScanner.consumirUnaFlecha(this, arco)) return;

        EntityArrow arrow = EquipmentScanner.crearFlechaEncantada(this.world, this, arco);
        double dx = target.posX - this.posX;
        double dy = target.getEntityBoundingBox().minY + (double)(target.height / 3.0F) - arrow.posY;
        double dz = target.posZ - this.posZ;
        double dist = (double) MathHelper.sqrt(dx * dx + dz * dz);
        arrow.shoot(dx, dy + dist * 0.20000000298023224D, dz, 1.6F, 4.0F);
        this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.4F + 0.8F));
        this.swingArm(EnumHand.MAIN_HAND);
        this.world.spawnEntity(arrow);
        arco.damageItem(1, this);
    }

    private void recogerItemsYOrbes(EntityPlayer dueno) {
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

        if (this.getAttackTarget() == null && getModo() != 1 && this.ticksExisted % 15 == 0) {
            EntityItem cercano = buscarItemEnRango10x10(this.getPosition());
            if (cercano == null && dueno != null) {
                cercano = buscarItemEnRango10x10(dueno.getPosition());
            }
            if (cercano != null && this.getDistanceSq(cercano) > 4.0D) {
                this.getNavigator().tryMoveToEntityLiving(cercano, 1.15D);
            }
        }
    }

    private EntityItem buscarItemEnRango10x10(BlockPos centro) {
        AxisAlignedBB box = new AxisAlignedBB(centro.add(-5, -3, -5), centro.add(5, 3, 5));
        List<EntityItem> lista = this.world.getEntitiesWithinAABB(EntityItem.class, box);
        EntityItem mejor = null;
        double mejorDist = Double.MAX_VALUE;
        for (EntityItem it : lista) {
            if (!it.isDead && !it.cannotPickup()) {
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
        ItemStack comida = extraerComidaDisponible();
        if (!comida.isEmpty()) {
            this.swingArm(EnumHand.MAIN_HAND);
            EntityItem drop = new EntityItem(this.world, this.posX, this.posY + 1.3D, this.posZ, comida);
            double dx = dueno.posX - this.posX;
            double dy = (dueno.posY + 1.0D) - (this.posY + 1.3D);
            double dz = dueno.posZ - this.posZ;
            double dist = Math.max(0.1D, MathHelper.sqrt(dx * dx + dz * dz));
            drop.motionX = (dx / dist) * 0.35D;
            drop.motionY = Math.max(0.2D, (dy / dist) * 0.25D + 0.15D);
            drop.motionZ = (dz / dist) * 0.35D;
            drop.setPickupDelay(10);
            this.world.spawnEntity(drop);
            cooldownAlimentarDueno = 120;
            enviarMensaje("msg.seguidorpro.gave_food");
        }
    }

    private ItemStack extraerComidaDisponible() {
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty() && st.getItem() instanceof ItemFood) {
                ItemStack una = st.copy();
                una.setCount(1);
                st.shrink(1);
                if (st.isEmpty()) mochila.setInventorySlotContents(i, ItemStack.EMPTY);
                return una;
            }
        }
        return UsefulBackpacksScanner.extraerComidaDeMochilas(this);
    }

    private boolean intentarComerParaCurarse() {
        ItemStack comida = extraerComidaDisponible();
        if (!comida.isEmpty() && comida.getItem() instanceof ItemFood) {
            ItemFood food = (ItemFood) comida.getItem();
            this.swingArm(EnumHand.MAIN_HAND);
            this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 0.9F, 1.0F);
            if (this.world instanceof WorldServer) {
                ((WorldServer) this.world).spawnParticle(EnumParticleTypes.ITEM_CRACK, this.posX, this.posY + 1.4D, this.posZ, 6, 0.2D, 0.2D, 0.2D, 0.05D, Item.getIdFromItem(food));
            }
            this.heal(Math.max(2.0F, (float) food.getHealAmount(comida)));
            cooldownComer = 35;
            return true;
        }
        return false;
    }

    private void gestionarSuenoEnCama() {
        if (camaHogar == null) {
            setDurmiendo(false);
            return;
        }
        double dist = this.getDistanceSq(camaHogar);
        if (dist > 4.0D) {
            this.getNavigator().tryMoveToXYZ(camaHogar.getX() + 0.5D, camaHogar.getY(), camaHogar.getZ() + 0.5D, 1.0D);
        } else {
            this.getNavigator().clearPath();
            this.motionX = 0;
            this.motionZ = 0;
            if (this.ticksExisted % 30 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(1.0F);
            }
        }
    }

    public void organizarInventario() {
        List<ItemStack> lista = new ArrayList<ItemStack>();
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty()) {
                boolean apilado = false;
                for (ItemStack ex : lista) {
                    if (ex.isItemEqual(st) && ItemStack.areItemStackTagsEqual(ex, st) && ex.getCount() < ex.getMaxStackSize()) {
                        int mover = Math.min(ex.getMaxStackSize() - ex.getCount(), st.getCount());
                        ex.grow(mover);
                        st.shrink(mover);
                        if (st.isEmpty()) {
                            apilado = true;
                            break;
                        }
                    }
                }
                if (!apilado && !st.isEmpty()) {
                    lista.add(st.copy());
                }
            }
        }
        Collections.sort(lista, new Comparator<ItemStack>() {
            @Override
            public int compare(ItemStack a, ItemStack b) {
                return Integer.compare(EquipmentScanner.prioridadOrden(a), EquipmentScanner.prioridadOrden(b));
            }
        });
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            mochila.setInventorySlotContents(i, i < lista.size() ? lista.get(i) : ItemStack.EMPTY);
        }
    }

    public void iniciarMineria(EntityPlayer player) {
        if (!EquipmentScanner.tienePicoEnInventario(this)) {
            enviarMensaje("msg.seguidorpro.no_pickaxe");
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.ticksPicando = 0;
        setModo(4);
        enviarMensaje("msg.seguidorpro.mining_start");
    }

    public void iniciarTala(EntityPlayer player) {
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            enviarMensaje("msg.seguidorpro.no_axe");
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        this.ticksPicando = 0;
        setModo(5);
        enviarMensaje(ModBlockScanner.isFallingTreeLoaded() ? "msg.seguidorpro.chopping_ft" : "msg.seguidorpro.chopping_start");
    }

    private void ejecutarMineria() {
        if (!EquipmentScanner.tienePicoEnInventario(this)) {
            enviarMensaje("msg.seguidorpro.no_pickaxe");
            setModo(0);
            return;
        }

        if (objetivoBloque == null || !ModBlockScanner.esMineral(world, objetivoBloque)) {
            objetivoBloque = buscarMineralCercanoPrimero();
            ticksPicando = 0;
            if (objetivoBloque == null) {
                enviarMensaje("msg.seguidorpro.no_ores");
                setModo(0);
                return;
            }
        }

        IBlockState st = world.getBlockState(objetivoBloque);
        EquipmentScanner.equiparMejorPicoParaBloque(this, st);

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
                    ((WorldServer) this.world).spawnParticle(EnumParticleTypes.BLOCK_CRACK, objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 4, 0.25D, 0.25D, 0.25D, 0.05D, Block.getStateId(st));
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

    private BlockPos buscarMineralCercanoPrimero() {
        BlockPos posActual = this.getPosition();
        BlockPos mejorCercano = null;
        double distCercana = Double.MAX_VALUE;
        for (int x = -6; x <= 6; x++) {
            for (int y = -5; y <= 5; y++) {
                for (int z = -6; z <= 6; z++) {
                    BlockPos p = posActual.add(x, y, z);
                    if (ModBlockScanner.esMineral(world, p)) {
                        double d = this.getDistanceSq(p);
                        if (d < distCercana) {
                            distCercana = d;
                            mejorCercano = p;
                        }
                    }
                }
            }
        }
        if (mejorCercano != null) return mejorCercano;
        return buscarBloqueEnRango(true, 50);
    }

    private void ejecutarTala() {
        if (!EquipmentScanner.equiparMejorHacha(this)) {
            enviarMensaje("msg.seguidorpro.no_axe");
            setModo(0);
            return;
        }

        if (objetivoBloque == null || !ModBlockScanner.esTroncoNatural(world, objetivoBloque)) {
            BlockPos tronco = buscarTroncoCercanoOEnRango();
            ticksPicando = 0;
            if (tronco == null) {
                enviarMensaje("msg.seguidorpro.no_trees");
                setModo(0);
                return;
            }
            objetivoBloque = ModBlockScanner.obtenerTroncoBase(world, tronco);
        }

        if (this.getDistanceSq(objetivoBloque) > 12.25D) {
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getNavigator().clearPath();
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            ticksPicando++;
            if (ticksPicando % 4 == 0) {
                this.swingArm(EnumHand.MAIN_HAND);
                IBlockState st = world.getBlockState(objetivoBloque);
                if (this.world instanceof WorldServer) {
                    ((WorldServer) this.world).spawnParticle(EnumParticleTypes.BLOCK_CRACK, objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 4, 0.25D, 0.25D, 0.25D, 0.05D, Block.getStateId(st));
                }
            }
            if (ticksPicando >= 14) {
                talarArbolCompletoDesdeBase(objetivoBloque);
                objetivoBloque = null;
                ticksPicando = 0;
            }
        }
    }

    private BlockPos buscarTroncoCercanoOEnRango() {
        BlockPos posActual = this.getPosition();
        BlockPos mejor = null;
        double mejorDist = Double.MAX_VALUE;
        for (int x = -12; x <= 12; x++) {
            for (int y = -4; y <= 14; y++) {
                for (int z = -12; z <= 12; z++) {
                    BlockPos p = posActual.add(x, y, z);
                    if (esArbolValidoLocal(world, p)) {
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
        return buscarBloqueEnRango(false, 35);
    }

    private boolean esArbolValidoLocal(World w, BlockPos pos) {
        if (!ModBlockScanner.esTroncoNatural(w, pos)) return false;
        boolean tieneHojas = false;
        for (int dy = 0; dy <= 16; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos p = pos.add(dx, dy, dz);
                    IBlockState st = w.getBlockState(p);
                    Block b = st.getBlock();
                    if (b instanceof BlockPlanks || b instanceof BlockDoor) return false;
                    if (b instanceof BlockLeaves || b.isLeaves(st, w, p)) {
                        tieneHojas = true;
                    }
                }
            }
        }
        return tieneHojas;
    }

    private void talarArbolCompletoDesdeBase(BlockPos inicio) {
        Queue<BlockPos> cola = new LinkedList<BlockPos>();
        Set<BlockPos> visitados = new HashSet<BlockPos>();
        cola.add(inicio);
        visitados.add(inicio);
        int talados = 0;

        while (!cola.isEmpty() && talados < 320) {
            BlockPos actual = cola.poll();
            if (ModBlockScanner.esParteDeArbol(world, actual)) {
                boolean eraTronco = ModBlockScanner.esTroncoNatural(world, actual);
                world.destroyBlock(actual, true);
                if (eraTronco) {
                    equipo.getStackInSlot(4).damageItem(1, this);
                }
                talados++;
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

    private BlockPos buscarBloqueEnRango(boolean buscarMineral, int radioHorizontal) {
        BlockPos origen = puntoBase != null ? puntoBase : this.getPosition();
        BlockPos mejor = null;
        double mejorDist = Double.MAX_VALUE;
        int minY = buscarMineral ? Math.max(1, origen.getY() - 35) : Math.max(1, origen.getY() - 5);
        int maxY = buscarMineral ? Math.min(255, origen.getY() + 20) : Math.min(255, origen.getY() + 25);

        for (int x = -radioHorizontal; x <= radioHorizontal; x += 2) {
            for (int z = -radioHorizontal; z <= radioHorizontal; z += 2) {
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(origen.getX() + x, y, origen.getZ() + z);
                    boolean coincide = buscarMineral ? ModBlockScanner.esMineral(world, pos) : esArbolValidoLocal(world, pos);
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

        if (tieneMochilaLocal()) {
            if (!avisoMochilaUsada) {
                avisoMochilaUsada = true;
                enviarMensaje("msg.seguidorpro.using_backpack");
            }
            ItemStack sobrante = guardarEnMochilasLocal(stack);
            if (!sobrante.isEmpty() && !avisoMochilasLlenas) {
                avisoMochilasLlenas = true;
                enviarMensaje("msg.seguidorpro.backpacks_full");
            }
            return sobrante;
        }
        return stack;
    }

    private boolean esItemMochilaLocal(ItemStack st) {
        if (st == null || st.isEmpty()) return false;
        ResourceLocation reg = st.getItem().getRegistryName();
        if (reg != null) {
            String dom = reg.getResourceDomain().toLowerCase();
            String path = reg.getResourcePath().toLowerCase();
            if (dom.equals("usefulbackpacks") || path.contains("backpack") || path.contains("mochila")) return true;
        }
        return st.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
    }

    private boolean tieneMochilaLocal() {
        for (int i = 0; i < equipo.getSizeInventory(); i++) if (esItemMochilaLocal(equipo.getStackInSlot(i))) return true;
        for (int i = 0; i < baublesInv.getSizeInventory(); i++) if (esItemMochilaLocal(baublesInv.getStackInSlot(i))) return true;
        for (int i = 0; i < mochila.getSizeInventory(); i++) if (esItemMochilaLocal(mochila.getStackInSlot(i))) return true;
        return false;
    }

    private ItemStack guardarEnMochilasLocal(ItemStack stack) {
        ItemStack restante = stack.copy();
        List<ItemStack> mochilas = new ArrayList<ItemStack>();
        for (int i = 0; i < equipo.getSizeInventory(); i++) if (esItemMochilaLocal(equipo.getStackInSlot(i))) mochilas.add(equipo.getStackInSlot(i));
        for (int i = 0; i < baublesInv.getSizeInventory(); i++) if (esItemMochilaLocal(baublesInv.getStackInSlot(i))) mochilas.add(baublesInv.getStackInSlot(i));
        for (int i = 0; i < mochila.getSizeInventory(); i++) if (esItemMochilaLocal(mochila.getStackInSlot(i))) mochilas.add(mochila.getStackInSlot(i));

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
                        NBTTagCompound itTag = new NBTTagCompound();
                        itTag.setByte("Slot", (byte) s);
                        it.writeToNBT(itTag);
                        lista.appendTag(itTag);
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

    public void asignarHogar(EntityPlayer player) {
        BlockPos encontrada = HogarScanner.buscarCamaEnHogar(this.world, this.getPosition(), 20);
        if (encontrada != null) {
            this.camaHogar = encontrada;
            this.puntoBase = encontrada;
            setModo(3);
            enviarMensaje("msg.seguidorpro.home_set");
        } else {
            enviarMensaje("msg.seguidorpro.no_bed");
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
            enviarMensaje("msg.seguidorpro.level_up", nuevoNivel);
        }
    }

    public void enviarMensaje(String key, Object... args) {
        EntityPlayer dueno = getDueno();
        if (dueno != null && !world.isRemote) {
            String base = LangHelper.tr(key);
            String texto = args.length > 0 ? String.format(base, args) : base;
            dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + ": " + texto));
        }
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (hand == EnumHand.MAIN_HAND) {
            if (estaMuerto()) return true;
            if (isDurmiendo()) {
                setDurmiendo(false);
                return true;
            }
            if (!isContratado()) {
                player.openGui(SeguidorMod.instance, 0, world, this.getEntityId(), 0, 0);
                return true;
            }
            if (!esDueno(player)) {
                if (!world.isRemote) {
                    player.sendMessage(new TextComponentString(LangHelper.tr("msg.seguidorpro.other_owner")));
                }
                return true;
            }
            if (player.isSneaking()) {
                if (!world.isRemote) {
                    int siguienteModo = (getModo() + 1) % 3;
                    setModo(siguienteModo);
                    String k = siguienteModo == 0 ? "msg.seguidorpro.mode_follow" : (siguienteModo == 1 ? "msg.seguidorpro.mode_stay" : "msg.seguidorpro.mode_patrol");
                    enviarMensaje(k);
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
    public boolean isDurmiendo() { return this.dataManager.get(DURMIENDO); }
    public void setDurmiendo(boolean val) { this.dataManager.set(DURMIENDO, val); }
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
            this.motionX = 0;
            this.motionZ = 0;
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
        compound.setInteger("TicksMuerto", getTicksMuerto());
        compound.setBoolean("Durmiendo", isDurmiendo());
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
        this.dataManager.set(TICKS_MUERTO, compound.getInteger("TicksMuerto"));
        this.dataManager.set(DURMIENDO, compound.getBoolean("Durmiendo"));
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
