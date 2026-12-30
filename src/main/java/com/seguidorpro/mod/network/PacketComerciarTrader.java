package com.seguidorpro.mod.network;

import com.seguidorpro.mod.entity.EntityColono;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketComerciarTrader implements IMessage {
    private int entityId, ofertaId;
    public PacketComerciarTrader() {}
    public PacketComerciarTrader(int entityId, int ofertaId) { this.entityId = entityId; this.ofertaId = ofertaId; }
    @Override public void fromBytes(ByteBuf buf) { this.entityId = buf.readInt(); this.ofertaId = buf.readInt(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(this.entityId); buf.writeInt(this.ofertaId); }
    public static class Handler implements IMessageHandler<PacketComerciarTrader, IMessage> {
        @Override
        public IMessage onMessage(PacketComerciarTrader message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                Entity ent = player.world.getEntityByID(message.entityId);
                if (!(ent instanceof EntityColono)) return;
                EntityColono trader = (EntityColono) ent;
                if (!trader.tieneCamaValida()) return;
                ItemStack costo = ItemStack.EMPTY, recompensa = ItemStack.EMPTY;
                switch (message.ofertaId) {
                    case 1: costo = new ItemStack(Items.IRON_INGOT, 8); recompensa = new ItemStack(Items.EMERALD, 2); break;
                    case 2: costo = new ItemStack(Items.EMERALD, 5); recompensa = new ItemStack(Items.DIAMOND_SWORD, 1); break;
                    case 3: costo = new ItemStack(Items.PAPER, 16); recompensa = new ItemStack(Items.EMERALD, 1); break;
                    case 4: costo = new ItemStack(Items.EMERALD, 4); recompensa = new ItemStack(Blocks.BOOKSHELF, 3); break;
                    case 5: costo = new ItemStack(Items.EMERALD, 3); recompensa = new ItemStack(Items.ENDER_PEARL, 1); break;
                    case 6: costo = new ItemStack(Items.EMERALD, 2); recompensa = new ItemStack(Items.EXPERIENCE_BOTTLE, 4); break;
                    case 7: costo = new ItemStack(Items.WHEAT, 20); recompensa = new ItemStack(Items.EMERALD, 1); break;
                    case 8: costo = new ItemStack(Items.EMERALD, 1); recompensa = new ItemStack(Items.BREAD, 6); break;
                }
                if (!costo.isEmpty() && consumirDelJugador(player, costo.getItem(), costo.getCount())) {
                    if (!player.inventory.addItemStackToInventory(recompensa)) player.dropItem(recompensa, false);
                    trader.ganarExperiencia(15);
                }
            });
            return null;
        }
        private boolean consumirDelJugador(EntityPlayerMP player, Item item, int cantidad) {
            int total = 0;
            for (ItemStack s : player.inventory.mainInventory) if (s.getItem() == item) total += s.getCount();
            if (total < cantidad) return false;
            int restante = cantidad;
            for (ItemStack s : player.inventory.mainInventory) {
                if (s.getItem() == item) {
                    int quitar = Math.min(restante, s.getCount());
                    s.shrink(quitar); restante -= quitar;
                    if (restante <= 0) break;
                }
            }
            return true;
        }
    }
}
