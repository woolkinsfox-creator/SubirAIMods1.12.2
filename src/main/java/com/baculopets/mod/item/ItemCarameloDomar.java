package com.baculopets.mod.item;

import com.baculopets.mod.logic.GestorSeguidores;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber
public class ItemCarameloDomar extends Item {
    public ItemCarameloDomar() {
        setUnlocalizedName("caramelo_domar");
        setRegistryName("caramelo_domar");
        setCreativeTab(CreativeTabs.MISC);
    }

    @SubscribeEvent
    public static void onInteractEntity(PlayerInteractEvent.EntityInteract event) {
        EntityPlayer pl = event.getEntityPlayer();
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof ItemCarameloDomar)) return;
        event.setCanceled(true);
        if (event.getHand() != EnumHand.MAIN_HAND || !(event.getTarget() instanceof EntityLiving)) return;

        EntityLiving mob = (EntityLiving) event.getTarget();
        if (!mob.isNonBoss()) {
            if (!pl.world.isRemote) pl.sendMessage(new TextComponentString(TextFormatting.RED + "No puedes domar a un Jefe!"));
            return;
        }

        if (pl.world.isRemote) {
            for (int i = 0; i < 10; i++) {
                pl.world.spawnParticle(EnumParticleTypes.HEART, mob.posX + (pl.world.rand.nextDouble() - 0.5), mob.posY + mob.height, mob.posZ + (pl.world.rand.nextDouble() - 0.5), 0, 0.1, 0);
            }
            return;
        }

        if (GestorSeguidores.esSeguidorDe(mob, pl)) {
            pl.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Esta criatura ya es tu seguidor."));
            return;
        }

        GestorSeguidores.domarMob(mob, pl);
        mob.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.8F, 1.4F);
        if (!pl.capabilities.isCreativeMode) stack.shrink(1);
        pl.sendMessage(new TextComponentString(TextFormatting.LIGHT_PURPLE + "Has domado a " + TextFormatting.AQUA + mob.getName() + TextFormatting.LIGHT_PURPLE + "!"));
    }
}
