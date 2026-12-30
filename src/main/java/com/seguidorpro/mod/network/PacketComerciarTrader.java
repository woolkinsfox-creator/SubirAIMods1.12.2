package com.seguidorpro.mod.network;

import com.seguidorpro.mod.entity.EntityColono;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketComerciarTrader implements IMessage {
    private int id, of;
    public PacketComerciarTrader() {}
    public PacketComerciarTrader(int id, int of) { this.id = id; this.of = of; }
    @Override public void fromBytes(ByteBuf b) { id = b.readInt(); of = b.readInt(); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(id); b.writeInt(of); }
    public static class Handler implements IMessageHandler<PacketComerciarTrader, IMessage> {
        @Override public IMessage onMessage(PacketComerciarTrader m, MessageContext c) {
            EntityPlayerMP p = c.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> {
                Entity e = p.world.getEntityByID(m.id);
                if (!(e instanceof EntityColono)) return;
                ItemStack cs = ItemStack.EMPTY, rc = ItemStack.EMPTY;
                switch (m.of) {
                    case 1: cs = new ItemStack(Items.IRON_INGOT, 8); rc = new ItemStack(Items.EMERALD, 2); break;
                    case 2: cs = new ItemStack(Items.EMERALD, 5); rc = new ItemStack(Items.DIAMOND_SWORD, 1); break;
                    case 3: cs = new ItemStack(Items.PAPER, 16); rc = new ItemStack(Items.EMERALD, 1); break;
                    case 4: cs = new ItemStack(Items.EMERALD, 4); rc = new ItemStack(Blocks.BOOKSHELF, 3); break;
                    case 5: cs = new ItemStack(Items.EMERALD, 2); rc = PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.STRONG_HEALING); break;
                    case 6: cs = new ItemStack(Items.EMERALD, 3); rc = PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.STRENGTH); break;
                    case 7: cs = new ItemStack(Items.WHEAT, 20); rc = new ItemStack(Items.EMERALD, 1); break;
                    case 8: cs = new ItemStack(Items.EMERALD, 1); rc = new ItemStack(Items.BREAD, 6); break;
                }
                if (!cs.isEmpty() && cons(p, cs.getItem(), cs.getCount())) {
                    if (!p.inventory.addItemStackToInventory(rc)) p.dropItem(rc, false);
                    ((EntityColono) e).ganarExperiencia(15);
                }
            });
            return null;
        }
        private boolean cons(EntityPlayerMP p, Item it, int q) {
            int t = 0; for (ItemStack s : p.inventory.mainInventory) if (s.getItem() == it) t += s.getCount();
            if (t < q) return false;
            int r = q; for (ItemStack s : p.inventory.mainInventory) if (s.getItem() == it) { int d = Math.min(r, s.getCount()); s.shrink(d); r -= d; if (r <= 0) break; }
            return true;
        }
    }
}
