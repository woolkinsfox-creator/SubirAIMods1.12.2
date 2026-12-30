package com.seguidorpro.mod.entity;

import com.google.common.base.Optional;
import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.compat.BaublesScanner;
import com.seguidorpro.mod.compat.MascotaScanner;
import com.seguidorpro.mod.compat.ModBlockScanner;
import net.minecraft.block.BlockBed;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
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
    private static final DataParameter<Integer> NIVEL_XP = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> RECUPERANDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> AGACHADO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> DURMIENDO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Optional<BlockPos>> CAMA_SYNC = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.OPTIONAL_BLOCK_POS);

    public final InventoryBasic mochila = new InventoryBasic("Mochila", false, 36);
    public final InventoryBasic equipo = new InventoryBasic("Equipo", false, 6);
    public final InventoryBasic baublesInv = new InventoryBasic("Baubles", false, 7);

    private BlockPos puntoBase;
    private BlockPos camaHogar;
    private BlockPos objetivoBloque;
    private int xpAcumulada = 0;
    private int cooldownTrabajo = 0;

    private int ticksComiendo = 0;
    private int slotComidaActual = -1;
    private ItemStack itemManoRespaldo = ItemStack.EMPTY;

    private boolean yendoADormirPorCuracion = false;
    private boolean yendoADormirPorDueno = false;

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
        this.swingArm(EnumHand.MAIN_HAND);
        float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        return entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
    }

    @Override
    public void setAttackTarget(EntityLivingBase entitylivingbaseIn) {
        if (estaRecuperando() || getModo() == 1 || estaDurmiendo() || entitylivingbaseIn instanceof EntityPlayer || entitylivingbaseIn instanceof EntitySeguidor) return;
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
        if (this.getHealth() - amount <= 1.0F) {
            this.setHealth(1.0F);
            this.dataManager.set(RECUPERANDO, true);
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            EntityPlayer dueno = getDueno();
            if (dueno != null && !world.isRemote) {
                dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + " llego a 1 de vida y se esta regenerando progresivamente."));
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
                        dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + " ha terminado de regenerar toda su vida."));
                    }
                }
            }
            return;
        }

        // Procesar comida o ir a dormir si no tiene comida para curarse
        procesarComidaYDescanso();

        // Recoger XP y objetos del suelo si no esta durmiendo
        if (!estaDurmiendo()) {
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
        }

        UUID duenoId = getDuenoUUID();
        if (isContratado() && duenoId != null) {
            if (this.ticksExisted % 20 == 0 && !estaDurmiendo()) {
                MascotaScanner.revisarMascotas(this);
            }

            EntityPlayer dueno = this.world.getPlayerEntityByUUID(duenoId);

            // Sincronizar sueno cuando el dueno duerme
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

    private void gestionarSueno(EntityPlayer dueno) {
        BlockPos camaDestino = obtenerCamaParaDormir(dueno);
        if (camaDestino == null) {
            if (yendoADormirPorCuracion && this.ticksExisted % 20 == 0) {
                // Si no hay cama disponible pero necesita curarse sin comida, descansa en el suelo recuperando vida lentamente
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
                    dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + ": No tengo comida, me voy a dormir para curarme."));
                }
            }
        }
    }

    private boolean equiparHerramienta(Class<?> claseHerramienta) {
        if (ticksComiendo > 0) return true;
        ItemStack mano = equipo.getStackInSlot(4);
        if (claseHerramienta.isInstance(mano.getItem())) return true;
        for (int i = 0; i < mochila.getSizeInventory(); i++) {
            ItemStack st = mochila.getStackInSlot(i);
            if (!st.isEmpty() && claseHerramienta.isInstance(st.getItem())) {
                mochila.setInventorySlotContents(i, mano);
                equipo.setInventorySlotContents(4, st);
                sincronizarEquipoVisible();
                return true;
            }
        }
        return false;
    }

    public void iniciarMineria(EntityPlayer player) {
        if (!equiparHerramienta(ItemPickaxe.class)) {
            player.sendMessage(new TextComponentString(this.getCustomNameTag() + ": No tengo pico."));
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        setModo(4);
        player.sendMessage(new TextComponentString(this.getCustomNameTag() + ": Escaneando minerales cercanos y en 100x100..."));
    }

    public void iniciarTala(EntityPlayer player) {
        if (!equiparHerramienta(ItemAxe.class)) {
            player.sendMessage(new TextComponentString(this.getCustomNameTag() + ": No tengo hacha."));
            return;
        }
        this.puntoBase = this.getPosition();
        this.objetivoBloque = null;
        setModo(5);
        String extra = ModBlockScanner.isFallingTreeLoaded() ? " (usando FallingTree)" : "";
        player.sendMessage(new TextComponentString(this.getCustomNameTag() + ": Buscando arboles naturales para talar" + extra + "..."));
    }

    private void ejecutarMineria() {
        if (!equiparHerramienta(ItemPickaxe.class)) {
            EntityPlayer dueno = getDueno();
            if (dueno != null) dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + ": No tengo pico."));
            setModo(0);
            return;
        }

        if (cooldownTrabajo > 0) {
            cooldownTrabajo--;
            return;
        }

        if (objetivoBloque == null || !ModBlockScanner.esMineral(world, objetivoBloque)) {
            objetivoBloque = buscarBloqueExactoCercano(true, 6);
            if (objetivoBloque == null) {
                objetivoBloque = buscarBloqueCercano(true, 50);
            }
            if (objetivoBloque == null) {
                EntityPlayer dueno = getDueno();
                if (dueno != null) dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + ": No encontre mas minerales en el rango 100x100."));
                setModo(0);
                return;
            }
        }

        if (this.getDistanceSq(objetivoBloque) > 20.0D) {
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            this.swingArm(EnumHand.MAIN_HAND);
            world.destroyBlock(objetivoBloque, true);
            equipo.getStackInSlot(4).damageItem(1, this);
            objetivoBloque = null;
            cooldownTrabajo = 10;
        }
    }

    private void ejecutarTala() {
        if (!equiparHerramienta(ItemAxe.class)) {
            EntityPlayer dueno = getDueno();
            if (dueno != null) dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + ": No tengo hacha."));
            setModo(0);
            return;
        }

        if (cooldownTrabajo > 0) {
            cooldownTrabajo--;
            return;
        }

        if (objetivoBloque == null || !ModBlockScanner.esArbolReal(world, objetivoBloque)) {
            objetivoBloque = buscarBloqueCercano(false, 35);
            if (objetivoBloque == null) {
                EntityPlayer dueno = getDueno();
                if (dueno != null) dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + ": No encontre mas arboles cercanos."));
                setModo(0);
                return;
            }
        }

        if (this.getDistanceSq(objetivoBloque) > 16.0D) {
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.getLookHelper().setLookPosition(objetivoBloque.getX() + 0.5D, objetivoBloque.getY() + 0.5D, objetivoBloque.getZ() + 0.5D, 30.0F, 30.0F);
            this.swingArm(EnumHand.MAIN_HAND);
            if (ModBlockScanner.isFallingTreeLoaded()) {
                talarArbolCompleto(objetivoBloque);
            } else {
                world.destroyBlock(objetivoBloque, true);
                equipo.getStackInSlot(4).damageItem(1, this);
            }
            objetivoBloque = null;
            cooldownTrabajo = 12;
        }
    }

    private void talarArbolCompleto(BlockPos inicio) {
        Queue<BlockPos> cola = new LinkedList<BlockPos>();
        Set<BlockPos> visitados = new HashSet<BlockPos>();
        cola.add(inicio);
        visitados.add(inicio);
        int talados = 0;

        while (!cola.isEmpty() && talados < 120) {
            BlockPos actual = cola.poll();
            if (ModBlockScanner.esTroncoNatural(world, actual)) {
                world.destroyBlock(actual, true);
                equipo.getStackInSlot(4).damageItem(1, this);
                talados++;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = 0; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            BlockPos vecino = actual.add(dx, dy, dz);
                            if (!visitados.contains(vecino) && ModBlockScanner.esTroncoNatural(world, vecino)) {
                                visitados.add(vecino);
                                cola.add(vecino);
                            }
                        }
                    }
                }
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
        return stack;
    }

    public void asignarHogar(EntityPlayer player) {
        BlockPos encontrada = HogarScanner.buscarCamaEnHogar(this.world, this.getPosition(), 20);
        if (encontrada != null) {
            this.camaHogar = encontrada;
            this.puntoBase = encontrada;
            setModo(3);
            player.sendMessage(new TextComponentString(this.getCustomNameTag() + ": Hogar asignado en la cama (" + encontrada.getX() + ", " + encontrada.getY() + ", " + encontrada.getZ() + ")."));
        } else {
            player.sendMessage(new TextComponentString(this.getCustomNameTag() + ": No encontre ninguna cama libre dentro de una habitacion con puerta."));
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
                dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + " subio al nivel " + nuevoNivel + "."));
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
                    player.sendMessage(new TextComponentString("Este seguidor pertenece a otro jugador."));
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
                    String nombreModo = siguienteModo == 0 ? "Seguirte" : (siguienteModo == 1 ? "Quieto" : "Patrullar");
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
