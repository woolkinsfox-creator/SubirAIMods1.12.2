package com.colonospro.mod.entity;
import com.colonospro.mod.SeguidorMod;
import com.colonospro.mod.entity.ai.*;
import com.colonospro.mod.gui.GuiHandler;
import com.colonospro.mod.item.ItemBastonOrdenes;
import com.colonospro.mod.world.AlmacenAldeaData;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.block.BlockBed;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.*;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.network.datasync.*;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

public class EntityColono extends EntityCreature implements IRangedAttackMob {
    public enum Profesion { NINGUNA("Desempleado"), FARMER("Granjero"), TRADER("Comerciante"), GUARDIA("Guardia"), CRAFTEO("Artesano"), MINERO("Minero"), TALAR("Lenador"); public final String titulo; Profesion(String t) { titulo = t; } }
    private static final DataParameter<Integer> NIVEL = EntityDataManager.createKey(EntityColono.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> PROF = EntityDataManager.createKey(EntityColono.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> EXP = EntityDataManager.createKey(EntityColono.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> PAT = EntityDataManager.createKey(EntityColono.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> TRADER = EntityDataManager.createKey(EntityColono.class, DataSerializers.VARINT);
    private static final DataParameter<String> NOM = EntityDataManager.createKey(EntityColono.class, DataSerializers.STRING);
    private static final DataParameter<Boolean> DORM = EntityDataManager.createKey(EntityColono.class, DataSerializers.BOOLEAN);
    public final InventoryBasic inventarioExtra = new InventoryBasic("Inv", false, 5);
    private final List<ItemStack> botinPendiente = new ArrayList<>();
    private UUID ownerId; private BlockPos camaPos, trabajoPos; private int xp = 0, ticksExp = 0, tipoExp = 0, cdFood = 0;
    public EntityColono(World w) { super(w); setSize(0.6F, 1.95F); enablePersistence(); ((PathNavigateGround) getNavigator()).setBreakDoors(true); ((PathNavigateGround) getNavigator()).setEnterDoors(true); actualizarNombreVisible(); }
    @Override protected void entityInit() { super.entityInit(); dataManager.register(NIVEL, 1); dataManager.register(PROF, 0); dataManager.register(EXP, false); dataManager.register(PAT, true); dataManager.register(TRADER, 0); dataManager.register(NOM, "Colono"); dataManager.register(DORM, false); }
    @Override protected void initEntityAI() { tasks.addTask(0, new EntityAISwimming(this)); tasks.addTask(1, new EntityAIOpenDoor(this, true)); tasks.addTask(2, new EntityAIGuardia(this)); tasks.addTask(3, new EntityAIDormirCasa(this)); tasks.addTask(4, new EntityAIFarmer(this)); tasks.addTask(5, new EntityAICrafteo(this)); tasks.addTask(7, new EntityAIWanderAvoidWater(this, 0.75D)); tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F)); tasks.addTask(9, new EntityAILookIdle(this)); }
    @Override protected void applyEntityAttributes() { super.applyEntityAttributes(); getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D); getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.32D); getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48.0D); getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0D); }
    @Override public void onLivingUpdate() {
        super.onLivingUpdate(); if (world.isRemote) return;
        if (isEnExpedicion()) { setInvisible(true); motionX = motionZ = 0; if (--ticksExp <= 0) finExp(); return; }
        if (!botinPendiente.isEmpty()) {
            AlmacenAldeaData al = AlmacenAldeaData.get(world); BlockPos cf = al.getCofreMasCercano(new BlockPos(this));
            if (cf != null) {
                if (getDistanceSq(cf) > 5.0D) getNavigator().tryMoveToXYZ(cf.getX() + 0.5, cf.getY() + 0.5, cf.getZ() + 0.5, 1.1D);
                else { getNavigator().clearPath(); swingArm(EnumHand.MAIN_HAND); for (ItemStack s : botinPendiente) { ItemStack sb = al.depositarItem(world, s); if (!sb.isEmpty()) InventoryHelper.spawnItemStack(world, posX, posY, posZ, sb); } botinPendiente.clear(); }
            } else { for (ItemStack s : botinPendiente) InventoryHelper.spawnItemStack(world, posX, posY, posZ, s); botinPendiente.clear(); }
        }
        BlockPos est = AlmacenAldeaData.get(world).getEstandartePos(); if (est != null && this.getDistanceSq(est) > 784.0D) { this.getNavigator().tryMoveToXYZ(est.getX()+0.5, est.getY(), est.getZ()+0.5, 1.15D); } if (cdFood > 0) cdFood--; if (getHealth() < getMaxHealth() * 0.65F && cdFood == 0) { comer(); cdFood = 60; }
    }
    private void comer() {
        for (int i = 0; i < 5; i++) { ItemStack s = inventarioExtra.getStackInSlot(i); if (s.getItem() instanceof ItemFood) { heal(((ItemFood) s.getItem()).getHealAmount(s)); s.shrink(1); return; } if (s.getItem() instanceof ItemPotion) { for (PotionEffect ef : PotionUtils.getEffectsFromStack(s)) addPotionEffect(new PotionEffect(ef)); inventarioExtra.setInventorySlotContents(i, new ItemStack(Items.GLASS_BOTTLE)); return; } }
        ItemStack c = AlmacenAldeaData.get(world).extraerComida(world); if (c.getItem() instanceof ItemFood) heal(((ItemFood) c.getItem()).getHealAmount(c));
    }
    @Override public boolean attackEntityAsMob(Entity e) {
        float d = (float) getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue() + (getHeldItemMainhand().isEmpty() ? 0 : 4);
        if (rand.nextInt(100) < Math.min(75, 10 + getNivel() * 4)) { d *= 1.5F; playSound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1.0F, 1.0F); }
        boolean h = e.attackEntityFrom(DamageSource.causeMobDamage(this), d); if (h) { swingArm(EnumHand.MAIN_HAND); if (!e.isEntityAlive()) ganarExperiencia(15); } return h;
    }
    @Override public void attackEntityWithRangedAttack(EntityLivingBase t, float f) {
        if (!tieneFlechas()) return; for (int i = 0; i < 5; i++) if (inventarioExtra.getStackInSlot(i).getItem() == Items.ARROW) { inventarioExtra.getStackInSlot(i).shrink(1); break; }
        EntityTippedArrow a = new EntityTippedArrow(world, this); double dx = t.posX - posX, dy = t.getEntityBoundingBox().minY + t.height / 3.0F - a.posY, dz = t.posZ - posZ;
        a.shoot(dx, dy + MathHelper.sqrt(dx * dx + dz * dz) * 0.2D, dz, 1.6F, 4.0F); a.setDamage(2.5D + getNivel() * 0.5D); world.spawnEntity(a); swingArm(EnumHand.MAIN_HAND);
    }
    @Override public void setSwingingArms(boolean s) {}
    public boolean tieneArco() { return getHeldItemMainhand().getItem() instanceof ItemBow; }
    public boolean tieneFlechas() { for (int i = 0; i < 5; i++) if (inventarioExtra.getStackInSlot(i).getItem() == Items.ARROW) return true; return false; }
    public void iniciarExpedicion(int t) { tipoExp = t; ticksExp = 1200; dataManager.set(EXP, true); setInvisible(true); }
    private void finExp() {
        dataManager.set(EXP, false); setInvisible(false); int m = 1 + getNivelFortuna(); botinPendiente.clear();
        if (tipoExp == 1) { botinPendiente.add(new ItemStack(Items.COAL, 8 * m)); botinPendiente.add(new ItemStack(Blocks.IRON_ORE, 5 * m)); botinPendiente.add(new ItemStack(Blocks.GOLD_ORE, 3 * m)); if (rand.nextInt(100) < 30 + getNivel() * 5) botinPendiente.add(new ItemStack(Items.DIAMOND, m)); }
        else if (tipoExp == 2) { botinPendiente.add(new ItemStack(Blocks.COBBLESTONE, 32 * m)); botinPendiente.add(new ItemStack(Blocks.OBSIDIAN, 3 * m)); }
        else if (tipoExp == 3) botinPendiente.add(new ItemStack(Blocks.LOG, 20 * m));
        else if (tipoExp == 4) { botinPendiente.add(new ItemStack(Blocks.SAPLING, 10 * m)); botinPendiente.add(new ItemStack(Items.APPLE, 4 * m)); }
        ItemStack herr = getHeldItemMainhand(); if (!herr.isEmpty() && herr.isItemStackDamageable()) { herr.damageItem(18 + rand.nextInt(15), this); if (herr.isEmpty()) { playSound(SoundEvents.ENTITY_ITEM_BREAK, 1.0F, 1.0F); setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY); } } ganarExperiencia(35);
    }
    public void ganarExperiencia(int x) { xp += x; if (xp >= getNivel() * 50) { xp -= getNivel() * 50; setNivel(getNivel() + 1); } }
    public void setNivel(int n) { dataManager.set(NIVEL, n); getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D + (n - 1) * 3.0D); setHealth(getMaxHealth()); getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(4.0D + (n - 1) * 1.0D); actualizarNombreVisible(); }
    public int getNivel() { return dataManager.get(NIVEL); }
    public int getNivelFortuna() { return Math.min(5, getNivel() / 3); }
    public void setProfesion(Profesion p) { dataManager.set(PROF, p.ordinal()); actualizarNombreVisible(); }
    public Profesion getProfesion() { return Profesion.values()[dataManager.get(PROF)]; }
    public void setNombreColono(String n) { dataManager.set(NOM, n); actualizarNombreVisible(); }
    public String getNombreColono() { return dataManager.get(NOM); }
    public void setDurmiendo(boolean d) { dataManager.set(DORM, d); }
    public boolean isDurmiendo() { return dataManager.get(DORM); }
    public void actualizarNombreVisible() {
        String ex = getProfesion() == Profesion.GUARDIA ? (isModoPatrulla() ? TextFormatting.GREEN + " [Patrulla]" : TextFormatting.RED + " [Quieto]") : "";
        setCustomNameTag(TextFormatting.GOLD + "[Niv." + getNivel() + "] " + TextFormatting.AQUA + getNombreColono() + TextFormatting.WHITE + " ^(" + getProfesion().titulo + "^)" + ex);
        setAlwaysRenderNameTag(true);
    }
    public boolean puedeAlcanzarBloque(BlockPos p) { return this.getDistanceSq(p) <= 9.0D; }
    public boolean tieneCamaValida() { return camaPos != null && world.getBlockState(camaPos).getBlock() instanceof BlockBed; }
    public boolean puedeTrabajar() { return tieneCamaValida() && world.isDaytime() && !isEnExpedicion() && !AlmacenAldeaData.get(world).isModoDescanso(); }
    public boolean isEnExpedicion() { return dataManager.get(EXP); }
    public void setCamaPos(BlockPos p) { camaPos = p; } public BlockPos getCamaPos() { return camaPos; }
    public void setTrabajoPos(BlockPos p) { trabajoPos = p; } public BlockPos getTrabajoPos() { return trabajoPos; }
    public void setModoPatrulla(boolean v) { dataManager.set(PAT, v); actualizarNombreVisible(); } public boolean isModoPatrulla() { return dataManager.get(PAT); }
    public void setTipoTrader(int t) { dataManager.set(TRADER, t); } public int getTipoTrader() { return dataManager.get(TRADER); }
    public void setOwnerId(@Nullable UUID u) { ownerId = u; }
    @Override public boolean processInteract(EntityPlayer pl, EnumHand h) {
        if (pl.getHeldItemMainhand().getItem() instanceof ItemBastonOrdenes || pl.getHeldItemOffhand().getItem() instanceof ItemBastonOrdenes) return true;
        if (world.isRemote) {
            Profesion p = getProfesion(); int id = GuiHandler.GUI_EDITAR;
            if (!pl.isSneaking()) { if (p == Profesion.GUARDIA) id = GuiHandler.GUI_GUARDIA; else if (p == Profesion.MINERO || p == Profesion.TALAR) id = GuiHandler.GUI_EXP; else if (p == Profesion.TRADER) id = GuiHandler.GUI_TRADER; }
            pl.openGui(SeguidorMod.instance, id, world, getEntityId(), 0, 0);
        }
        return true;
    }
    @Override public void writeEntityToNBT(NBTTagCompound c) { super.writeEntityToNBT(c); c.setInteger("N", getNivel()); c.setInteger("X", xp); c.setInteger("P", getProfesion().ordinal()); c.setBoolean("Pat", isModoPatrulla()); c.setInteger("Tr", getTipoTrader()); c.setString("Nom", getNombreColono()); if (camaPos != null) c.setTag("Cama", NBTUtil.createPosTag(camaPos)); if (trabajoPos != null) c.setTag("Trab", NBTUtil.createPosTag(trabajoPos)); NBTTagList l = new NBTTagList(); for (int i = 0; i < 5; i++) if (!inventarioExtra.getStackInSlot(i).isEmpty()) { NBTTagCompound t = new NBTTagCompound(); t.setByte("S", (byte) i); inventarioExtra.getStackInSlot(i).writeToNBT(t); l.appendTag(t); } c.setTag("Inv", l); }
    @Override public void readEntityFromNBT(NBTTagCompound c) { super.readEntityFromNBT(c); setNivel(Math.max(1, c.getInteger("N"))); xp = c.getInteger("X"); setProfesion(Profesion.values()[c.getInteger("P")]); setModoPatrulla(c.getBoolean("Pat")); setTipoTrader(c.getInteger("Tr")); if (c.hasKey("Nom")) setNombreColono(c.getString("Nom")); if (c.hasKey("Cama")) camaPos = NBTUtil.getPosFromTag(c.getCompoundTag("Cama")); if (c.hasKey("Trab")) trabajoPos = NBTUtil.getPosFromTag(c.getCompoundTag("Trab")); NBTTagList l = c.getTagList("Inv", Constants.NBT.TAG_COMPOUND); for (int i = 0; i < l.tagCount(); i++) { NBTTagCompound t = l.getCompoundTagAt(i); inventarioExtra.setInventorySlotContents(t.getByte("S"), new ItemStack(t)); } }
}
