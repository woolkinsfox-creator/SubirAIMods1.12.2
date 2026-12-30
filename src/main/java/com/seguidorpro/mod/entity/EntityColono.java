package com.seguidorpro.mod.entity;

import com.seguidorpro.mod.SeguidorMod;
import com.seguidorpro.mod.entity.ai.EntityAICrafteo;
import com.seguidorpro.mod.entity.ai.EntityAIDormirCasa;
import com.seguidorpro.mod.entity.ai.EntityAIFarmer;
import com.seguidorpro.mod.entity.ai.EntityAIGuardia;
import com.seguidorpro.mod.gui.GuiHandler;
import com.seguidorpro.mod.item.ItemBastonOrdenes;
import com.seguidorpro.mod.world.AlmacenAldeaData;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.BlockBed;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

public class EntityColono extends EntityCreature implements IRangedAttackMob {
    public enum Profesion {
        NINGUNA("Desempleado"), FARMER("Granjero"), TRADER("Comerciante"),
        GUARDIA("Guardia"), CRAFTEO("Artesano"), MINERO("Minero"), TALAR("Lenador");
        public final String titulo;
        Profesion(String titulo) { this.titulo = titulo; }
    }

    private static final DataParameter<Integer> NIVEL = EntityDataManager.createKey(EntityColono.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> PROFESION = EntityDataManager.createKey(EntityColono.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> DURMIENDO = EntityDataManager.createKey(EntityColono.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> EN_EXPEDICION = EntityDataManager.createKey(EntityColono.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> MODO_PATRULLA = EntityDataManager.createKey(EntityColono.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> TIPO_TRADER = EntityDataManager.createKey(EntityColono.class, DataSerializers.VARINT);
    private static final DataParameter<String> NOMBRE_COLONO = EntityDataManager.createKey(EntityColono.class, DataSerializers.STRING);

    public final InventoryBasic inventarioExtra = new InventoryBasic("InventarioExtra", false, 5);
    private UUID ownerId;
    private BlockPos camaPos;
    private BlockPos trabajoPos;
    private int experiencia = 0;
    private int ticksExpedicion = 0;
    private int tipoExpedicion = 0;
    private int cooldownConsumibles = 0;

    public EntityColono(World worldIn) {
        super(worldIn);
        this.setSize(0.6F, 1.95F);
        this.enablePersistence();
        actualizarNombreVisible();
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(NIVEL, 1);
        this.dataManager.register(PROFESION, 0);
        this.dataManager.register(DURMIENDO, false);
        this.dataManager.register(EN_EXPEDICION, false);
        this.dataManager.register(MODO_PATRULLA, true);
        this.dataManager.register(TIPO_TRADER, 0);
        this.dataManager.register(NOMBRE_COLONO, "Colono");
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIGuardia(this));
        this.tasks.addTask(2, new EntityAIDormirCasa(this));
        this.tasks.addTask(3, new EntityAIFarmer(this));
        this.tasks.addTask(4, new EntityAICrafteo(this));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(9, new EntityAILookIdle(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.32D);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote) return;
        if (isEnExpedicion()) {
            this.setInvisible(true);
            this.motionX = 0;
            this.motionZ = 0;
            ticksExpedicion--;
            if (ticksExpedicion <= 0) finalizarExpedicion();
            return;
        }
        if (cooldownConsumibles > 0) cooldownConsumibles--;
        if (this.getHealth() < this.getMaxHealth() * 0.65F && cooldownConsumibles == 0) {
            usarConsumiblesGuardia();
            cooldownConsumibles = 60;
        }
    }

    private void usarConsumiblesGuardia() {
        for (int i = 0; i < inventarioExtra.getSizeInventory(); i++) {
            ItemStack s = inventarioExtra.getStackInSlot(i);
            if (s.isEmpty()) continue;
            if (s.getItem() instanceof ItemFood) {
                this.heal(((ItemFood) s.getItem()).getHealAmount(s));
                s.shrink(1);
                this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.0F, 1.0F);
                return;
            } else if (s.getItem() instanceof ItemPotion) {
                for (PotionEffect ef : PotionUtils.getEffectsFromStack(s)) this.addPotionEffect(new PotionEffect(ef));
                inventarioExtra.setInventorySlotContents(i, new ItemStack(Items.GLASS_BOTTLE));
                this.playSound(SoundEvents.ENTITY_GENERIC_DRINK, 1.0F, 1.0F);
                return;
            }
        }
        ItemStack comidaAlmacen = AlmacenAldeaData.get(world).extraerComida(world);
        if (!comidaAlmacen.isEmpty() && comidaAlmacen.getItem() instanceof ItemFood) {
            this.heal(((ItemFood) comidaAlmacen.getItem()).getHealAmount(comidaAlmacen));
            this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        float dano = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        if (!this.getHeldItemMainhand().isEmpty()) dano += 4.0F;
        int probCritico = Math.min(75, 10 + getNivel() * 4);
        if (rand.nextInt(100) < probCritico) {
            dano *= 1.5F;
            this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1.0F, 1.0F);
        }
        boolean hit = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dano);
        if (hit) {
            this.swingArm(EnumHand.MAIN_HAND);
            if (!entityIn.isEntityAlive()) ganarExperiencia(15);
        }
        return hit;
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
        if (!tieneFlechas()) return;
        consumirFlecha();
        EntityTippedArrow arrow = new EntityTippedArrow(this.world, this);
        double d0 = target.posX - this.posX;
        double d1 = target.getEntityBoundingBox().minY + (double)(target.height / 3.0F) - arrow.posY;
        double d2 = target.posZ - this.posZ;
        double d3 = (double) MathHelper.sqrt(d0 * d0 + d2 * d2);
        arrow.shoot(d0, d1 + d3 * 0.20000000298023224D, d2, 1.6F, 4.0F);
        arrow.setDamage(2.5D + getNivel() * 0.5D);
        this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F);
        this.world.spawnEntity(arrow);
        this.swingArm(EnumHand.MAIN_HAND);
    }

    @Override public void setSwingingArms(boolean swingingArms) {}
    public boolean tieneArco() { return this.getHeldItemMainhand().getItem() instanceof ItemBow; }

    public boolean tieneFlechas() {
        for (int i = 0; i < inventarioExtra.getSizeInventory(); i++) {
            if (inventarioExtra.getStackInSlot(i).getItem() == Items.ARROW) return true;
        }
        return false;
    }

    private void consumirFlecha() {
        for (int i = 0; i < inventarioExtra.getSizeInventory(); i++) {
            ItemStack s = inventarioExtra.getStackInSlot(i);
            if (s.getItem() == Items.ARROW) { s.shrink(1); return; }
        }
    }

    public void iniciarExpedicion(int tipo) {
        this.tipoExpedicion = tipo;
        this.ticksExpedicion = 1200;
        this.dataManager.set(EN_EXPEDICION, true);
        this.setInvisible(true);
    }

    private void finalizarExpedicion() {
        this.dataManager.set(EN_EXPEDICION, false);
        this.setInvisible(false);
        int mult = 1 + getNivelFortuna();
        List<ItemStack> botin = new ArrayList<>();
        if (tipoExpedicion == 1) {
            botin.add(new ItemStack(Items.COAL, (6 + rand.nextInt(8)) * mult));
            botin.add(new ItemStack(Blocks.IRON_ORE, (4 + rand.nextInt(6)) * mult));
            botin.add(new ItemStack(Blocks.GOLD_ORE, (2 + rand.nextInt(4)) * mult));
            botin.add(new ItemStack(Items.REDSTONE, (5 + rand.nextInt(8)) * mult));
            if (rand.nextInt(100) < 25 + getNivel() * 5) botin.add(new ItemStack(Items.DIAMOND, (1 + rand.nextInt(2)) * mult));
        } else if (tipoExpedicion == 2) {
            botin.add(new ItemStack(Blocks.COBBLESTONE, (24 + rand.nextInt(24)) * mult));
            botin.add(new ItemStack(Blocks.STONE, (12 + rand.nextInt(16)) * mult));
            botin.add(new ItemStack(Blocks.OBSIDIAN, (2 + rand.nextInt(4)) * mult));
        } else if (tipoExpedicion == 3) {
            botin.add(new ItemStack(Blocks.LOG, (16 + rand.nextInt(16)) * mult, rand.nextInt(4)));
        } else if (tipoExpedicion == 4) {
            botin.add(new ItemStack(Blocks.SAPLING, (8 + rand.nextInt(10)) * mult, rand.nextInt(4)));
            botin.add(new ItemStack(Items.APPLE, (3 + rand.nextInt(5)) * mult));
        }
        AlmacenAldeaData almacen = AlmacenAldeaData.get(world);
        for (ItemStack stack : botin) {
            ItemStack sobrante = almacen.depositarItem(world, stack);
            if (!sobrante.isEmpty()) InventoryHelper.spawnItemStack(world, posX, posY, posZ, sobrante);
        }
        ganarExperiencia(35);
    }

    public void ganarExperiencia(int xp) {
        this.experiencia += xp;
        int nivelActual = getNivel();
        if (this.experiencia >= nivelActual * 50) {
            this.experiencia -= nivelActual * 50;
            setNivel(nivelActual + 1);
        }
    }

    public void setNivel(int nivel) {
        this.dataManager.set(NIVEL, nivel);
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D + (nivel - 1) * 3.0D);
        this.setHealth(this.getMaxHealth());
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0D + (nivel - 1) * 1.0D);
        actualizarNombreVisible();
    }

    public int getNivel() { return this.dataManager.get(NIVEL); }
    public int getNivelFortuna() { return Math.min(5, getNivel() / 3); }
    public void setProfesion(Profesion prof) { this.dataManager.set(PROFESION, prof.ordinal()); actualizarNombreVisible(); }
    public Profesion getProfesion() { Profesion[] vals = Profesion.values(); return vals[this.dataManager.get(PROFESION) % vals.length]; }
    public void setNombreColono(String nombre) { this.dataManager.set(NOMBRE_COLONO, nombre); actualizarNombreVisible(); }
    public String getNombreColono() { return this.dataManager.get(NOMBRE_COLONO); }

    public void actualizarNombreVisible() {
        String extra = "";
        if (getProfesion() == Profesion.GUARDIA) extra = isModoPatrulla() ? TextFormatting.GREEN + " [Patrulla]" : TextFormatting.RED + " [Quieto]";
        this.setCustomNameTag(TextFormatting.GOLD + "[Niv." + getNivel() + "] " + TextFormatting.AQUA + getNombreColono() + TextFormatting.WHITE + " ^(" + getProfesion().titulo + "^)" + extra);
        this.setAlwaysRenderNameTag(true);
    }

    public boolean tieneCamaValida() { return camaPos != null && world.getBlockState(camaPos).getBlock() instanceof BlockBed; }
    public boolean puedeTrabajar() { return tieneCamaValida() && world.isDaytime() && !isEnExpedicion(); }
    public boolean isEnExpedicion() { return this.dataManager.get(EN_EXPEDICION); }
    public void setCamaPos(BlockPos pos) { this.camaPos = pos; }
    public BlockPos getCamaPos() { return this.camaPos; }
    public void setTrabajoPos(BlockPos pos) { this.trabajoPos = pos; }
    public BlockPos getTrabajoPos() { return this.trabajoPos; }
    public void setDurmiendo(boolean val) { this.dataManager.set(DURMIENDO, val); }
    public boolean isDurmiendo() { return this.dataManager.get(DURMIENDO); }
    public void setModoPatrulla(boolean val) { this.dataManager.set(MODO_PATRULLA, val); actualizarNombreVisible(); }
    public boolean isModoPatrulla() { return this.dataManager.get(MODO_PATRULLA); }
    public void setTipoTrader(int tipo) { this.dataManager.set(TIPO_TRADER, tipo); }
    public int getTipoTrader() { return this.dataManager.get(TIPO_TRADER); }
    public void setOwnerId(@Nullable UUID id) { this.ownerId = id; }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (player.getHeldItem(hand).getItem() instanceof ItemBastonOrdenes) return false;
        Profesion prof = getProfesion();
        if (player.isSneaking()) {
            if (world.isRemote) player.openGui(SeguidorMod.instance, GuiHandler.GUI_EDITAR_COLONO, world, this.getEntityId(), 0, 0);
            return true;
        }
        if (prof == Profesion.GUARDIA) {
            if (world.isRemote) player.openGui(SeguidorMod.instance, GuiHandler.GUI_MENU_GUARDIA, world, this.getEntityId(), 0, 0);
            return true;
        }
        if (prof == Profesion.MINERO || prof == Profesion.TALAR) {
            if (world.isRemote) player.openGui(SeguidorMod.instance, GuiHandler.GUI_EXPEDICION, world, this.getEntityId(), 0, 0);
            return true;
        }
        if (prof == Profesion.TRADER) {
            if (world.isRemote) player.openGui(SeguidorMod.instance, GuiHandler.GUI_TRADER, world, this.getEntityId(), 0, 0);
            return true;
        }
        if (world.isRemote) player.openGui(SeguidorMod.instance, GuiHandler.GUI_EDITAR_COLONO, world, this.getEntityId(), 0, 0);
        return true;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("Nivel", getNivel());
        compound.setInteger("XP", experiencia);
        compound.setInteger("Profesion", getProfesion().ordinal());
        compound.setBoolean("EnExpedicion", isEnExpedicion());
        compound.setInteger("TicksExp", ticksExpedicion);
        compound.setInteger("TipoExp", tipoExpedicion);
        compound.setBoolean("ModoPatrulla", isModoPatrulla());
        compound.setInteger("TipoTrader", getTipoTrader());
        compound.setString("NombreColono", getNombreColono());
        if (ownerId != null) compound.setUniqueId("Owner", ownerId);
        if (camaPos != null) compound.setTag("CamaPos", NBTUtil.createPosTag(camaPos));
        if (trabajoPos != null) compound.setTag("TrabajoPos", NBTUtil.createPosTag(trabajoPos));
        NBTTagList invList = new NBTTagList();
        for (int i = 0; i < inventarioExtra.getSizeInventory(); i++) {
            ItemStack s = inventarioExtra.getStackInSlot(i);
            if (!s.isEmpty()) {
                NBTTagCompound slotTag = new NBTTagCompound();
                slotTag.setByte("Slot", (byte) i);
                s.writeToNBT(slotTag);
                invList.appendTag(slotTag);
            }
        }
        compound.setTag("InvExtra", invList);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        setNivel(Math.max(1, compound.getInteger("Nivel")));
        this.experiencia = compound.getInteger("XP");
        setProfesion(Profesion.values()[compound.getInteger("Profesion")]);
        this.dataManager.set(EN_EXPEDICION, compound.getBoolean("EnExpedicion"));
        this.ticksExpedicion = compound.getInteger("TicksExp");
        this.tipoExpedicion = compound.getInteger("TipoExp");
        setModoPatrulla(compound.getBoolean("ModoPatrulla"));
        setTipoTrader(compound.getInteger("TipoTrader"));
        if (compound.hasKey("NombreColono")) setNombreColono(compound.getString("NombreColono"));
        if (compound.hasUniqueId("Owner")) this.ownerId = compound.getUniqueId("Owner");
        if (compound.hasKey("CamaPos")) this.camaPos = NBTUtil.getPosFromTag(compound.getCompoundTag("CamaPos"));
        if (compound.hasKey("TrabajoPos")) this.trabajoPos = NBTUtil.getPosFromTag(compound.getCompoundTag("TrabajoPos"));
        NBTTagList invList = compound.getTagList("InvExtra", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < invList.tagCount(); i++) {
            NBTTagCompound slotTag = invList.getCompoundTagAt(i);
            int slot = slotTag.getByte("Slot") & 255;
            if (slot < inventarioExtra.getSizeInventory()) inventarioExtra.setInventorySlotContents(slot, new ItemStack(slotTag));
        }
    }
}
