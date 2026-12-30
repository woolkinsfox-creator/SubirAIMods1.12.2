package com.colonospro.mod.client;
import com.colonospro.mod.entity.EntityColono;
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
    protected void applyRotations(EntityColono e, float age, float yaw, float pt) {
        if (e.isDurmiendo()) {
            GlStateManager.translate(0.0F, 0.15F, 0.0F);
            GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
        } else {
            super.applyRotations(e, age, yaw, pt);
        }
    }
    @Override
    protected ResourceLocation getEntityTexture(EntityColono e) {
        return SkinManagerColono.getSkin(e.getUniqueID());
    }
}
