package com.seguidorpro.mod.entity;

import com.seguidorpro.mod.client.SkinManagerSeguidor;
import net.minecraft.block.BlockBed;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

public class RenderSeguidor extends RenderBiped<EntitySeguidor> {
    private final ModelPlayer modeloDefault;
    private final ModelPlayer modeloSlim;

    public RenderSeguidor(RenderManager renderManagerIn) {
        super(renderManagerIn, new ModelPlayer(0.0F, false), 0.5F);
        this.modeloDefault = (ModelPlayer) this.mainModel;
        this.modeloSlim = new ModelPlayer(0.0F, true);
        this.addLayer(new LayerBipedArmor(this) {
            @Override
            protected void initArmor() {
                this.modelLeggings = new ModelBiped(0.5F);
                this.modelArmor = new ModelBiped(1.0F);
            }
        });
    }

    @Override
    protected void preRenderCallback(EntitySeguidor entitylivingbaseIn, float partialTickTime) {
        float scale = 0.9375F;
        GlStateManager.scale(scale, scale, scale);
    }

    @Override
    protected void applyRotations(EntitySeguidor entityLiving, float p_77043_2_, float rotationYaw, float partialTicks) {
        if (entityLiving.estaDurmiendo()) {
            float dirYaw = 0.0F;
            BlockPos cama = entityLiving.getCamaActual();
            if (cama != null && entityLiving.world.isBlockLoaded(cama)) {
                IBlockState st = entityLiving.world.getBlockState(cama);
                if (st.getBlock() instanceof BlockBed) {
                    EnumFacing facing = st.getValue(BlockBed.FACING);
                    dirYaw = facing.getHorizontalAngle();
                }
            }
            GlStateManager.rotate(dirYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(270.0F, 0.0F, 1.0F, 0.0F);
            return;
        }
        super.applyRotations(entityLiving, p_77043_2_, rotationYaw, partialTicks);
    }

    @Override
    public void doRender(EntitySeguidor entity, double x, double y, double z, float entityYaw, float partialTicks) {
        ModelPlayer activo = entity.isSlim() ? this.modeloSlim : this.modeloDefault;
        this.mainModel = activo;

        ItemStack mainHand = entity.getHeldItemMainhand();
        ItemStack offHand = entity.getHeldItemOffhand();

        ModelBiped.ArmPose poseDerecha = ModelBiped.ArmPose.EMPTY;
        ModelBiped.ArmPose poseIzquierda = ModelBiped.ArmPose.EMPTY;

        if (!mainHand.isEmpty()) {
            if (entity.estaTensandoArco() && mainHand.getItem() instanceof ItemBow) {
                poseDerecha = ModelBiped.ArmPose.BOW_AND_ARROW;
            } else if (entity.estaBloqueando() && mainHand.getItem() instanceof ItemShield) {
                poseDerecha = ModelBiped.ArmPose.BLOCK;
            } else {
                poseDerecha = ModelBiped.ArmPose.ITEM;
            }
        }

        if (!offHand.isEmpty()) {
            if (entity.estaBloqueando() && offHand.getItem() instanceof ItemShield) {
                poseIzquierda = ModelBiped.ArmPose.BLOCK;
            } else {
                poseIzquierda = ModelBiped.ArmPose.ITEM;
            }
        }

        activo.rightArmPose = poseDerecha;
        activo.leftArmPose = poseIzquierda;
        activo.isSneak = entity.isSneaking();

        double renderY = entity.estaDurmiendo() ? (y - 0.55D) : y;
        super.doRender(entity, x, renderY, z, entityYaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntitySeguidor entity) {
        return SkinManagerSeguidor.getSkin(entity.getUniqueID());
    }
}
