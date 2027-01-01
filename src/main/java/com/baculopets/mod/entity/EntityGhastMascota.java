package com.baculopets.mod.entity;

import com.baculopets.mod.BaculoMod;
import com.baculopets.mod.logic.GestorSeguidores;
import com.baculopets.mod.network.GuiHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EntityGhastMascota extends EntityGhast {

    private static final DataParameter<Boolean> TIENE_MONTURA = EntityDataManager.createKey(EntityGhastMascota.class, DataSerializers.BOOLEAN);
    private ItemStack monturaStack = ItemStack.EMPTY;

    // 4 posiciones encima del Ghast (estilo Happy Ghast: delante-izq, delante-der, detrás-izq, detrás-der)
    private static final double[][] POSICIONES_PASAJEROS = new double[][] {
        {  0.9D,  1.1D }, // Pasajero 0 (Piloto)
        { -0.9D,  1.1D }, // Pasajero 1
        {  0.9D, -1.1D }, // Pasajero 2
        { -0.9D, -1.1D }  // Pasajero 3
    };

    public EntityGhastMascota(World worldIn) {
        super(worldIn);
        this.setSize(4.0F, 4.0F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(TIENE_MONTURA, Boolean.FALSE);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(40.0D);
    }

    @Override
    protected void initEntityAI() {
        // Desactiva la IA hostil del Ghast para que no ataque ni huya solo
    }

    public boolean tieneMontura() {
        return this.dataManager.get(TIENE_MONTURA);
    }

    public ItemStack getMonturaStack() {
        return this.monturaStack;
    }

    public void setMonturaStack(ItemStack stack) {
        this.monturaStack = stack;
        this.dataManager.set(TIENE_MONTURA, !stack.isEmpty() && stack.getItem() == Items.SADDLE);
        if (!this.tieneMontura()) {
            this.removePassengers();
        }
    }

    @Override
    public boolean canBeLeashedTo(EntityPlayer player) {
        return GestorSeguidores.esSeguidorDe(this, player) && !this.getLeashed();
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack item = player.getHeldItem(hand);

        // Permitir atarlo con una rienda (cuerda)
        if (item.getItem() == Items.LEAD && this.canBeLeashedTo(player)) {
            this.setLeashHolder(player, true);
            if (!player.capabilities.isCreativeMode) {
                item.shrink(1);
            }
            return true;
        }

        if (!GestorSeguidores.esSeguidorDe(this, player)) {
            return super.processInteract(player, hand);
        }

        // Agachado + Clic derecho (sin báculo ni caramelo): abre inventario de montura (1 slot)
        if (player.isSneaking() && item.getItem() != BaculoMod.BACULO && item.getItem() != BaculoMod.CARAMELO) {
            if (!this.world.isRemote) {
                player.openGui(BaculoMod.instance, GuiHandler.GUI_GHAST_ID, this.world, this.getEntityId(), 0, 0);
            }
            return true;
        }

        // Clic derecho normal: montarse si tiene montura y hay sitio (máx. 4 jugadores)
        if (!player.isSneaking() && item.getItem() != BaculoMod.BACULO && item.getItem() != BaculoMod.CARAMELO) {
            if (this.tieneMontura() && this.getPassengers().size() < 4) {
                if (!this.world.isRemote) {
                    player.startRiding(this);
                }
                return true;
            }
        }

        return super.processInteract(player, hand);
    }

    @Override
    protected boolean canFitPassenger(Entity passenger) {
        return this.getPassengers().size() < 4 && passenger instanceof EntityPlayer;
    }

    @Override
    public void updatePassenger(Entity passenger) {
        if (!this.isPassenger(passenger)) return;

        int index = this.getPassengers().indexOf(passenger);
        if (index < 0 || index >= 4) index = 0;

        double offsetX = POSICIONES_PASAJEROS[index][0];
        double offsetZ = POSICIONES_PASAJEROS[index][1];

        float rad = this.rotationYaw * 0.017453292F;
        double rotX = offsetX * MathHelper.cos(rad) - offsetZ * MathHelper.sin(rad);
        double rotZ = offsetX * MathHelper.sin(rad) + offsetZ * MathHelper.cos(rad);

        passenger.setPosition(
            this.posX + rotX,
            this.posY + this.height - 0.15D,
            this.posZ + rotZ
        );
    }

    @Override
    public Entity getControllingPassenger() {
        return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
    }

    @Override
    public boolean canBeSteered() {
        return this.getControllingPassenger() instanceof EntityPlayer && this.tieneMontura();
    }

    @Override
    public void onLivingUpdate() {
        // Si está atado con cuerda a una valla o jugador, se queda completamente quieto en el sitio
        if (this.getLeashed()) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            this.getNavigator().clearPath();
        }
        super.onLivingUpdate();
    }

    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (this.getLeashed()) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            return;
        }

        Entity piloto = this.getControllingPassenger();
        if (this.isBeingRidden() && piloto instanceof EntityPlayer && this.tieneMontura()) {
            EntityPlayer player = (EntityPlayer) piloto;
            this.rotationYaw = player.rotationYaw;
            this.prevRotationYaw = this.rotationYaw;
            this.rotationPitch = player.rotationPitch * 0.5F;
            this.setRotation(this.rotationYaw, this.rotationPitch);
            this.renderYawOffset = this.rotationYaw;
            this.rotationYawHead = this.rotationYaw;

            float fStrafe = player.moveStrafing * 0.5F;
            float fForward = player.moveForward;
            if (fForward <= 0.0F) fForward *= 0.5F;

            // Subir con Espacio (jump) o bajar mirando hacia abajo mientras avanzas
            double subiendo = 0.0D;
            if (player.isJumping) {
                subiendo = 0.35D;
            } else if (fForward > 0.0F) {
                subiendo = -Math.sin(player.rotationPitch * 0.017453292F) * 0.35D;
            }

            this.motionY = subiendo;
            this.jumpMovementFactor = 0.08F;
            super.travel(fStrafe, 0.0F, fForward);
            this.motionX *= 0.91D;
            this.motionY *= 0.91D;
            this.motionZ *= 0.91D;
            return;
        }

        // Si no hay nadie montado, flota quieto sin caer ni irse lejos
        this.motionX *= 0.8D;
        this.motionY *= 0.8D;
        this.motionZ *= 0.8D;
    }

    public void dispararHaciaMirilla(EntityPlayer piloto) {
        if (this.world.isRemote || !this.tieneMontura()) return;

        Vec3d mirada = piloto.getLookVec();
        double spawnX = this.posX + mirada.x * 3.0D;
        double spawnY = this.posY + (this.height * 0.5D) + mirada.y * 2.0D;
        double spawnZ = this.posZ + mirada.z * 3.0D;

        this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_GHAST_SHOOT, this.getSoundCategory(), 2.0F, 1.0F);

        EntityLargeFireball bola = new EntityLargeFireball(this.world, this, mirada.x * 2.0D, mirada.y * 2.0D, mirada.z * 2.0D);
        bola.explosionPower = 1;
        bola.posX = spawnX;
        bola.posY = spawnY;
        bola.posZ = spawnZ;
        this.world.spawnEntity(bola);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        if (!this.monturaStack.isEmpty()) {
            compound.setTag("MonturaGhast", this.monturaStack.writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        if (compound.hasKey("MonturaGhast")) {
            this.setMonturaStack(new ItemStack(compound.getCompoundTag("MonturaGhast")));
        }
    }
}
