package com.seguidorpro.mod.entity;

import com.google.common.base.Optional;
import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.compat.BaublesScanner;
import com.seguidorpro.mod.compat.MascotaScanner;
import com.seguidorpro.mod.compat.ModBlockScanner;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.*;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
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
    private static final DataParameter<Integer> TICKS_MUERTO = EntityDataManager.createKey(EntitySeguidor.class, DataSerializers.VARINT);

    public final InventoryBasic mochila = new InventoryBasic("Mochila", false, 36);
    public final InventoryBasic equipo = new InventoryBasic("Equipo", false, 6);
    public final InventoryBasic baublesInv = new InventoryBasic("Baubles", false, 7);

    private BlockPos puntoBase;
    private BlockPos camaHogar;
    private BlockPos objetivoBloque;
    private int xpAcumulada = 0;
    private int cooldownTrabajo = 0;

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
        this.dataManager.register(NIVEL_XP, 1);
        this.dataManager.register(TICKS_MUERTO, 0);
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
                if (target == null || estaMuerto()) return false;
                if (!(target instanceof IMob)) return false;
                if (target instanceof EntityPlayer || target instanceof EntitySeguidor) return false;
                return super.isSuitableTarget(target, includeInvincibles);
            }
        });
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        if (estaMuerto()) return false;
        float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        return entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
    }

    @Override
    public void setAttackTarget(EntityLivingBase entitylivingbaseIn) {
        if (estaMuerto() || entitylivingbaseIn instanceof EntityPlayer || entitylivingbaseIn instanceof EntitySeguidor) return;
        super.setAttackTarget(entitylivingbaseIn);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (estaMuerto()) return false;
        if (source.getTrueSource() instanceof EntityPlayer && esDueno((EntityPlayer) source.getTrueSource())) {
            return false;
        }
        if (this.getHealth() - amount <= 0.0F && isContratado()) {
            this.setHealth(1.0F);
            this.dataManager.set(TICKS_MUERTO, 6000);
            this.setAttackTarget(null);
            this.getNavigator().clearPath();
            EntityPlayer dueno = getDueno();
            if (dueno != null && !world.isRemote) {
                dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + " ha caido y resucitara en 5 minutos."));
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

        int muertos = getTicksMuerto();
        if (muertos > 0) {
            this.motionX = 0;
            this.motionZ = 0;
            this.setAttackTarget(null);
            this.dataManager.set(TICKS_MUERTO, muertos - 1);
            if (muertos - 1 == 0) {
                this.setHealth(this.getMaxHealth());
                EntityPlayer dueno = getDueno();
                if (camaHogar != null) {
                    this.setPositionAndUpdate(camaHogar.getX() + 0.5D, camaHogar.getY() + 1.0D, camaHogar.getZ() + 0.5D);
                } else if (dueno != null) {
                    this.setPositionAndUpdate(dueno.posX, dueno.posY, dueno.posZ);
                }
                if (dueno != null) {
                    dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + " ha resucitado."));
                }
            }
            return;
        }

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

        UUID duenoId = getDuenoUUID();
        if (isContratado() && duenoId != null) {
            if (this.ticksExisted % 20 == 0) {
                MascotaScanner.revisarMascotas(this);
            }

            EntityPlayer dueno = this.world.getPlayerEntityByUUID(duenoId);
            int modo = getModo();

            if (modo == 0 && dueno != null) {
                double dist = this.getDistanceSq(dueno);
                if (dist > 400.0D) {
                    this.setPositionAndUpdate(dueno.posX, dueno.posY, dueno.posZ);
                } else if (dist > 16.0D && this.getAttackTarget() == null) {
                    this.getNavigator().tryMoveToEntityLiving(dueno, 1.25D);
                }
            } else if (modo == 1 && puntoBase != null && this.getAttackTarget() == null) {
                if (this.getDistanceSq(puntoBase) > 4.0D) {
                    this.getNavigator().tryMoveToXYZ(puntoBase.getX(), puntoBase.getY(), puntoBase.getZ(), 1.0D);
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

    private boolean equiparHerramienta(Class<?> claseHerramienta) {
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
        player.sendMessage(new TextComponentString(this.getCustomNameTag() + ": Escaneando minerales en 100x100..."));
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
        player.sendMessage(new TextComponentString(this.getCustomNameTag() + ": Buscando arboles para talar" + extra + "..."));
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
            objetivoBloque = buscarBloqueCercano(true, 50);
            if (objetivoBloque == null) {
                EntityPlayer dueno = getDueno();
                if (dueno != null) dueno.sendMessage(new TextComponentString(this.getCustomNameTag() + ": No encontre mas minerales en el rango 100x100."));
                setModo(0);
                return;
            }
        }

        if (this.getDistanceSq(objetivoBloque) > 16.0D) {
            this.getNavigator().tryMoveToXYZ(objetivoBloque.getX() + 0.5D, objetivoBloque.getY(), objetivoBloque.getZ() + 0.5D, 1.2D);
        } else {
            this.swingArm(EnumHand.MAIN_HAND);
            world.destroyBlock(objetivoBloque, true);
            equipo.getStackInSlot(4).damageItem(1, this);
            objetivoBloque = null;
            cooldownTrabajo = 12;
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

        if (objetivoBloque == null || !ModBlockScanner.esTronco(world, objetivoBloque)) {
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
            if (ModBlockScanner.esTronco(world, actual)) {
                world.destroyBlock(actual, true);
                equipo.getStackInSlot(4).damageItem(1, this);
                talados++;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = 0; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            BlockPos vecino = actual.add(dx, dy, dz);
                            if (!visitados.contains(vecino) && ModBlockScanner.esTronco(world, vecino)) {
                                visitados.add(vecino);
                                cola.add(vecino);
                            }
                        }
                    }
                }
            }
        }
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
                    boolean coincide = buscarMineral ? ModBlockScanner.esMineral(world, pos) : ModBlockScanner.esTronco(world, pos);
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
            if (estaMuerto()) return true;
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

    public boolean estaMuerto() { return getTicksMuerto() > 0; }
    public int getTicksMuerto() { return this.dataManager.get(TICKS_MUERTO); }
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
