package com.colonospro.mod.client;
import com.colonospro.mod.entity.EntityColono;
import net.minecraft.block.BlockBed;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

public class RenderColono extends RenderBiped<EntityColono> {
    public RenderColono(RenderManager m) { super(m, new ModelPlayer(0.0F, false), 0.5F); addLayer(new LayerHeldItem(this)); addLayer(new LayerBipedArmor(this)); }
    @Override protected void applyRotations(EntityColono e, float age, float yaw, float pt) {
        if (e.isDurmiendo()) {
            float ang = 0.0F;
            if (e.getCamaPos() != null) {
                IBlockState st = e.world.getBlockState(e.getCamaPos());
                if (st.getBlock() instanceof BlockBed) {
                    EnumFacing f = st.getValue(BlockBed.FACING);
                    ang = f.getHorizontalAngle();
                }
            }
            GlStateManager.rotate(180.0F - ang, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.translate(0.0F, -1.0F, 0.12F);
        } else {
            super.applyRotations(e, age, yaw, pt);
        }
    }
    @Override protected ResourceLocation getEntityTexture(EntityColono e) { return SkinManagerColono.getSkin(e.getUniqueID()); }
}
