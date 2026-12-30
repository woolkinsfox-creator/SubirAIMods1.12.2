package com.seguidorpro.mod.client;

import com.seguidorpro.mod.entity.EntityColono;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.util.ResourceLocation;

public class RenderColono extends RenderBiped<EntityColono> {
    public RenderColono(RenderManager m) {
        super(m, new ModelPlayer(0.0F, false), 0.5F);
        addLayer(new LayerHeldItem(this));
        addLayer(new LayerBipedArmor(this));
    }

    @Override
    protected void applyRotations(EntityColono entity, float ageInTicks, float rotationYaw, float partialTicks) {
        if (entity.isDurmiendo()) {
            GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translate(0.0F, -1.0F, 0.0F);
        } else {
            super.applyRotations(entity, ageInTicks, rotationYaw, partialTicks);
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityColono e) {
        return SkinManagerColono.getSkin(e.getUniqueID());
    }
}
