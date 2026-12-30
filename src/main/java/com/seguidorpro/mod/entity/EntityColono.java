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
        Profesion(String t) { titulo = t; }
    }

    private static final DataParameter<Integer> NIVEL = EntityDataManager.createKey(EntityColono.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> PROF = EntityDataManager.createKey(EntityColono.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> EXP = EntityDataManager.createKey(EntityColono.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> PAT = EntityDataManager.createKey(EntityColono.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> TRADER = EntityDataManager.createKey(EntityColono.class, DataSerializers.VARINT);
    private static final DataParameter<String> NOM = EntityDataManager.createKey(EntityColono.class, DataSerializers.STRING);

    public final InventoryBasic inventarioExtra = new InventoryBasic("Inv", false, 5);
    private UUID ownerId;
    private BlockPos camaPos, trabajoPos;
    private int xp = 0, ticksExp = 0, tipoExp = 0, cdFood = 0;

    public EntityColono(World w) {
        super(w);
        setSize(0.6F, 1.95F);
        enablePersistence();
        actualizarNombreVisible();
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(NIVEL, 1);
        dataManager.register(PROF, 0);
        dataManager.register(EXP, false);
        dataManager.register(PAT, true);
        dataManager.register(TRADER, 0);
        dataManager.register(NOM, "Colono");
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIGuardia(this));
        tasks.addTask(2, new EntityAIDormirCasa(this));
        tasks.addTask(3, new EntityAIFarmer(this));
        tasks.addTask(4, new EntityAICrafteo(this));
        tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(9, new EntityAILookIdle(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.32D);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (world.isRemote) return;
        if (isEnExpedicion()) {
            setInvisible(true);
            motionX = 0;
            motionZ = 0;
            ticksExp--;
            if (ticksExp <= 0) finExp();
            return;
        }
        if (cdFood > 0) cdFood--;
        if (getHealth() < getMaxHealth() * 0.65F && cdFood == 0) {
            comer();
            cdFood = 60;
        }
    }

    private void comer() {
        for (int i = 0; i < 5; i++) {
            ItemStack s = inventarioExtra.getStackInSlot(i);
            if (s.getItem() instanceof ItemFood) {
                heal(((ItemFood) s.getItem()).getHealAmount(s));
                s.shrink(1);
                return;
            }
            if (s.getItem() instanceof ItemPotion) {
                for (PotionEffect ef : PotionUtils.getEffectsFromStack(s)) addPotionEffect(new PotionEffect(ef));
                inventarioExtra.setInventorySlotContents(i, new ItemStack(Items.GLASS_BOTTLE));
                return;
            }
        }
        ItemStack c = AlmacenAldeaData.get(world).extraerComida(world);
        if (c.getItem() instanceof ItemFood) heal(((ItemFood) c.getItem()).getHealAmount(c));
    }

    @Override
    public boolean attackEntityAsMob(Entity e) {
        float d = (float) getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue() + (getHeldItemMainhand().isEmpty() ? 0 : 4);
        if (rand.nextInt(100) < Math.min(75, 10 + getNivel() * 4)) {
            d *= 1.5F;
            playSound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1.0F, 1.0F);
        }
        boolean h = e.attackEntityFrom(DamageSource.causeMobDamage(this), d);
        if (h) {
            swingArm(EnumHand.MAIN_HAND);
            if (!e.isEntityAlive()) ganarExperiencia(15);
        }
        return h;
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase t, float f) {
        if (!tieneFlechas()) return;
        for (int i = 0; i < 5; i++) {
            if (inventarioExtra.getStackInSlot(i).getItem() == Items.ARROW) {
                inventarioExtra.getStackInSlot(i).shrink(1);
                break;
            }
        }
        EntityTippedArrow a = new EntityTippedArrow(world, this);
        double dx = t.posX - posX;
        double dy = t.getEntityBoundingBox().minY + t.height / 3.0F - a.posY;
        double dz = t.posZ - posZ;
        a.shoot(dx, dy + MathHelper.sqrt(dx * dx + dz * dz) * 0.2D, dz, 1.6F, 4.0F);
        a.setDamage(2.5D + getNivel() * 0.5D);
        world.spawnEntity(a);
        swingArm(EnumHand.MAIN_HAND);
    }

    @Override public void setSwingingArms(boolean s) {}
    public boolean tieneArco() { return getHeldItemMainhand().getItem() instanceof ItemBow; }
    public boolean tieneFlechas() { for (int i = 0; i < 5; i++) if (inventarioExtra.getStackInSlot(i).getItem() == Items.ARROW) return true; return false; }

    public void iniciarExpedicion(int t) {
        tipoExp = t;
        ticksExp = 1200;
        dataManager.set(EXP, true);
        setInvisible(true);
    }

    private void finExp() {
        dataManager.set(EXP, false);
        setInvisible(false);
        int m = 1 + getNivelFortuna();
        List<ItemStack> b = new ArrayList<>();
        if (tipoExp == 1) {
            b.add(new ItemStack(Items.COAL, 8 * m));
            b.add(new ItemStack(Blocks.IRON_ORE, 5 * m));
            b.add(new ItemStack(Blocks.GOLD_ORE, 3 * m));
            if (rand.nextInt(100) < 30 + getNivel() * 5) b.add(new ItemStack(Items.DIAMOND, m));
        } else if (tipoExp == 2) {
            b.add(new ItemStack(Blocks.COBBLESTONE, 32 * m));
            b.add(new ItemStack(Blocks.OBSIDIAN, 3 * m));
        } else if (tipoExp == 3) {
            b.add(new ItemStack(Blocks.LOG, 20 * m));
        } else if (tipoExp == 4) {
            b.add(new ItemStack(Blocks.SAPLING, 10 * m));
            b.add(new ItemStack(Items.APPLE, 4 * m));
        }
        for (ItemStack s : b) {
            ItemStack r = AlmacenAldeaData.get(world).depositarItem(world, s);
            if (!r.isEmpty()) InventoryHelper.spawnItemStack(world, posX, posY, posZ, r);
        }
        ganarExperiencia(35);
    }

    public void ganarExperiencia(int x) { xp += x; if (xp >= getNivel() * 50) { xp -= getNivel() * 50; setNivel(getNivel() + 1); } }
    public void setNivel(int n) { dataManager.set(NIVEL, n); getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D + (n - 1) * 3.0D); setHealth(getMaxHealth()); getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0D + (n - 1) * 1.0D); actualizarNombreVisible(); }
    public int getNivel() { return dataManager.get(NIVEL); }
    public int getNivelFortuna() { return Math.min(5, getNivel() / 3); }
    public void setProfesion(Profesion p) { dataManager.set(PROF, p.ordinal()); actualizarNombreVisible(); }
    public Profesion getProfesion() { return Profesion.values()[dataManager.get(PROF)]; }
    public void setNombreColono(String n) { dataManager.set(NOM, n); actualizarNombreVisible(); }
    public String getNombreColono() { return dataManager.get(NOM); }

    public void actualizarNombreVisible() {
        String ex = getProfesion() == Profesion.GUARDIA ? (isModoPatrulla() ? TextFormatting.GREEN + " [Patrulla]" : TextFormatting.RED + " [Quieto]") : "";
        setCustomNameTag(TextFormatting.GOLD + "[Niv." + getNivel() + "] " + TextFormatting.AQUA + getNombreColono() + TextFormatting.WHITE + " ^(" + getProfesion().titulo + "^)" + ex);
        setAlwaysRenderNameTag(true);
    }

    public boolean tieneCamaValida() { return camaPos != null && world.getBlockState(camaPos).getBlock() instanceof BlockBed; }
    public boolean puedeTrabajar() { return tieneCamaValida() && world.isDaytime() && !isEnExpedicion(); }
    public boolean isEnExpedicion() { return dataManager.get(EXP); }
    public void setCamaPos(BlockPos p) { camaPos = p; }
    public BlockPos getCamaPos() { return camaPos; }
    public void setTrabajoPos(BlockPos p) { trabajoPos = p; }
    public BlockPos getTrabajoPos() { return trabajoPos; }
    public void setModoPatrulla(boolean v) { dataManager.set(PAT, v); actualizarNombreVisible(); }
    public boolean isModoPatrulla() { return dataManager.get(PAT); }
    public void setTipoTrader(int t) { dataManager.set(TRADER, t); }
    public int getTipoTrader() { return dataManager.get(TRADER); }
    public void setOwnerId(@Nullable UUID u) { ownerId = u; }

    @Override
    public boolean processInteract(EntityPlayer pl, EnumHand h) {
        if (pl.getHeldItem(h).getItem() instanceof ItemBastonOrdenes) return false;
        if (world.isRemote) {
            Profesion p = getProfesion();
            int id = GuiHandler.GUI_EDITAR;
            if (!pl.isSneaking()) {
                if (p == Profesion.GUARDIA) id = GuiHandler.GUI_GUARDIA;
                else if (p == Profesion.MINERO || p == Profesion.TALAR) id = GuiHandler.GUI_EXP;
                else if (p == Profesion.TRADER) id = GuiHandler.GUI_TRADER;
            }
            pl.openGui(SeguidorMod.instance, id, world, getEntityId(), 0, 0);
        }
        return true;
    }

    @Override public void writeEntityToNBT(NBTTagCompound c) { super.writeEntityToNBT(c); c.setInteger("N", getNivel()); c.setInteger("X", xp); c.setInteger("P", getProfesion().ordinal()); c.setBoolean("Pat", isModoPatrulla()); c.setInteger("Tr", getTipoTrader()); c.setString("Nom", getNombreColono()); if (camaPos != null) c.setTag("Cama", NBTUtil.createPosTag(camaPos)); if (trabajoPos != null) c.setTag("Trab", NBTUtil.createPosTag(trabajoPos)); NBTTagList l = new NBTTagList(); for (int i = 0; i < 5; i++) if (!inventarioExtra.getStackInSlot(i).isEmpty()) { NBTTagCompound t = new NBTTagCompound(); t.setByte("S", (byte) i); inventarioExtra.getStackInSlot(i).writeToNBT(t); l.appendTag(t); } c.setTag("Inv", l); }
    @Override public void readEntityFromNBT(NBTTagCompound c) { super.readEntityFromNBT(c); setNivel(Math.max(1, c.getInteger("N"))); xp = c.getInteger("X"); setProfesion(Profesion.values()[c.getInteger("P")]); setModoPatrulla(c.getBoolean("Pat")); setTipoTrader(c.getInteger("Tr")); if (c.hasKey("Nom")) setNombreColono(c.getString("Nom")); if (c.hasKey("Cama")) camaPos = NBTUtil.getPosFromTag(c.getCompoundTag("Cama")); if (c.hasKey("Trab")) trabajoPos = NBTUtil.getPosFromTag(c.getCompoundTag("Trab")); NBTTagList l = c.getTagList("Inv", Constants.NBT.TAG_COMPOUND); for (int i = 0; i < l.tagCount(); i++) { NBTTagCompound t = l.getCompoundTagAt(i); inventarioExtra.setInventorySlotContents(t.getByte("S"), new ItemStack(t)); } }
}
