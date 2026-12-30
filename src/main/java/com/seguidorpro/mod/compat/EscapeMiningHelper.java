package com.seguidorpro.mod.compat;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;

public class EscapeMiningHelper {
    public static BlockPos encontrarBloqueEscape(EntitySeguidor s, EntityPlayer dueno) {
        if (dueno == null) return null;
        double dx = dueno.posX - s.posX;
        double dz = dueno.posZ - s.posZ;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0D) return null;
        int stepX = (int) Math.round(dx / len);
        int stepZ = (int) Math.round(dz / len);
        BlockPos frente = s.getPosition().add(stepX, 0, stepZ);
        if (!s.world.isAirBlock(frente.up()) && s.world.getBlockState(frente.up()).getBlockHardness(s.world, frente.up()) >= 0) {
            return frente.up();
        }
        if (!s.world.isAirBlock(frente) && s.world.getBlockState(frente).getBlockHardness(s.world, frente) >= 0) {
            return frente;
        }
        return null;
    }
}
