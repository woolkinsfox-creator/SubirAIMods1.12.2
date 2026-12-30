package com.seguidorpro.mod.entity;

import com.seguidorpro.mod.client.SkinManagerSeguidor;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderSeguidor extends RenderBiped<EntitySeguidor> {
    private final ModelPlayer modelDefault;
    private final ModelPlayer modelSlim;

    public RenderSeguidor(RenderManager rendermanagerIn) {
        super(rendermanagerIn, new ModelPlayer(0.0F, false), 0.5F);
        this.modelDefault = (ModelPlayer) this.mainModel;
        this.modelSlim = new ModelPlayer(0.0F, true);
        this.addLayer(new LayerBipedArmor(this));
        this.addLayer(new LayerHeldItem(this));
    }

    @Override
    protected void preRenderCallback(EntitySeguidor entity, float partialTickTime) {
        float scale = 0.9375F;
        GlStateManager.scale(scale, scale, scale);
    }

    @Override
    public void doRender(EntitySeguidor entity, double x, double y, double z, float entityYaw, float partialTicks) {
        ModelPlayer activo = entity.isSlim() ? this.modelSlim : this.modelDefault;
        this.mainModel = activo;

        activo.isSneak = entity.isSneaking();
        activo.rightArmPose = ModelBiped.ArmPose.EMPTY;
        activo.leftArmPose = ModelBiped.ArmPose.EMPTY;

        ItemStack main = entity.getHeldItemMainhand();
        ItemStack off = entity.getHeldItemOffhand();

        if (!main.isEmpty()) {
            if (main.getItem() instanceof ItemBow && entity.isHandActive()) {
                activo.rightArmPose = ModelBiped.ArmPose.BOW_AND_ARROW;
            } else if (main.getItem() instanceof ItemShield) {
                activo.rightArmPose = ModelBiped.ArmPose.BLOCK;
            } else if (main.getItemUseAction() == EnumAction.EAT && entity.isHandActive()) {
                activo.rightArmPose = ModelBiped.ArmPose.ITEM;
            } else {
                activo.rightArmPose = ModelBiped.ArmPose.ITEM;
            }
        }

        if (!off.isEmpty()) {
            if (off.getItem() instanceof ItemShield) {
                activo.leftArmPose = ModelBiped.ArmPose.BLOCK;
            } else {
                activo.leftArmPose = ModelBiped.ArmPose.ITEM;
            }
        }

        if (entity.getPrimaryHand() == EnumHandSide.LEFT) {
            ModelBiped.ArmPose tmp = activo.rightArmPose;
            activo.rightArmPose = activo.leftArmPose;
            activo.leftArmPose = tmp;
        }

        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntitySeguidor entity) {
        return SkinManagerSeguidor.getSkin(entity.getUniqueID());
    }
}
