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
        this.addLayer(new LayerBipedArmor(this));
    }

    @Override
    protected void preRenderCallback(EntitySeguidor entitylivingbaseIn, float partialTickTime) {
        GlStateManager.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    protected void applyRotations(EntitySeguidor entity, float p_77043_2_, float rotationYaw, float partialTicks) {
        if (entity.estaDurmiendo()) {
            float angulo = 0.0F;
            BlockPos cama = entity.getCamaActual();
            if (cama != null && entity.world.isBlockLoaded(cama)) {
                IBlockState st = entity.world.getBlockState(cama);
                if (st.getBlock() instanceof BlockBed) {
                    EnumFacing facing = st.getValue(BlockBed.FACING);
                    angulo = facing.getHorizontalAngle();
                }
            }
            GlStateManager.translate(0.0F, 0.25F, 0.0F);
            GlStateManager.rotate(angulo + 90.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(270.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, -0.75F, 0.0F);
            return;
        }
        super.applyRotations(entity, p_77043_2_, rotationYaw, partialTicks);
    }

    @Override
    public void doRender(EntitySeguidor entity, double x, double y, double z, float entityYaw, float partialTicks) {
        ModelPlayer activo = entity.isSlim() ? this.modeloSlim : this.modeloDefault;
        activo.isSneak = !entity.estaDurmiendo() && entity.isSneaking();

        ItemStack mainHand = entity.getHeldItemMainhand();
        ItemStack offHand = entity.getHeldItemOffhand();

        activo.rightArmPose = mainHand.isEmpty() ? ModelBiped.ArmPose.EMPTY : ModelBiped.ArmPose.ITEM;
        activo.leftArmPose = offHand.isEmpty() ? ModelBiped.ArmPose.EMPTY : ModelBiped.ArmPose.ITEM;

        if (entity.estaBloqueando()) {
            if (!offHand.isEmpty() && offHand.getItem() instanceof ItemShield) {
                activo.leftArmPose = ModelBiped.ArmPose.BLOCK;
            } else if (!mainHand.isEmpty() && mainHand.getItem() instanceof ItemShield) {
                activo.rightArmPose = ModelBiped.ArmPose.BLOCK;
            }
        }

        this.mainModel = activo;
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntitySeguidor entity) {
        return SkinManagerSeguidor.getSkin(entity.getUniqueID());
    }
}
