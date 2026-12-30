package com.seguidorpro.mod.entity;

import com.seguidorpro.mod.client.SkinManagerSeguidor;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.util.ResourceLocation;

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
    public void doRender(EntitySeguidor entity, double x, double y, double z, float entityYaw, float partialTicks) {
        this.mainModel = entity.isSlim() ? this.modeloSlim : this.modeloDefault;
        if (entity.estaMuerto()) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y + 0.2D, z);
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            super.doRender(entity, 0, 0, 0, entityYaw, partialTicks);
            GlStateManager.popMatrix();
            return;
        }
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntitySeguidor entity) {
        return SkinManagerSeguidor.getSkin(entity.getUniqueID());
    }
}
