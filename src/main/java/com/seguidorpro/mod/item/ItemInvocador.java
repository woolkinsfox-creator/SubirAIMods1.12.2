/*    */ package com.seguidorpro.mod.item;
/*    */ import com.seguidorpro.mod.compat.LangHelper;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import com.seguidorpro.mod.network.PacketAbrirSkinAlInvocar;
/*    */ import net.minecraft.creativetab.CreativeTabs;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.EntityLivingBase;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.item.Item;
/*    */ import net.minecraft.item.ItemStack;
/*    */ import net.minecraft.util.EnumActionResult;
/*    */ import net.minecraft.util.EnumFacing;
/*    */ import net.minecraft.util.EnumHand;
/*    */ import net.minecraft.util.math.BlockPos;
/*    */ import net.minecraft.world.World;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
/*    */ 
/*    */ public class ItemInvocador extends Item {
/*    */   public ItemInvocador() {
/* 20 */     setRegistryName("seguidorpro", "invocador_seguidor");
/* 21 */     func_77655_b("invocador_seguidor");
/* 22 */     func_77637_a(CreativeTabs.field_78026_f);
/* 23 */     func_77625_d(1);
/* 24 */     func_77656_e(5);
/*    */   }
/*    */ 
/*    */   
/*    */   public String func_77653_i(ItemStack stack) {
/* 29 */     String lang = LangHelper.getLangCode();
/* 30 */     if (lang.startsWith("en")) return "Follower Summoner (5 Uses)"; 
/* 31 */     if (lang.startsWith("pt")) return "Invocador de Seguidor (5 Usos)"; 
/* 32 */     if (lang.startsWith("ja")) return "Follower Summoner (5)"; 
/* 33 */     return "Invocador de Seguidor (5 Usos)";
/*    */   }
/*    */ 
/*    */   
/*    */   public EnumActionResult func_180614_a(EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
/* 38 */     ItemStack stack = player.func_184586_b(hand);
/* 39 */     if (!worldIn.field_72995_K) {
/* 40 */       BlockPos spawnPos = pos.func_177972_a(facing);
/* 41 */       EntitySeguidor seg = new EntitySeguidor(worldIn);
/* 42 */       seg.func_70107_b(spawnPos.func_177958_n() + 0.5D, spawnPos.func_177956_o(), spawnPos.func_177952_p() + 0.5D);
/* 43 */       worldIn.func_72838_d((Entity)seg);
/* 44 */       stack.func_77972_a(1, (EntityLivingBase)player);
/* 45 */       if (player instanceof EntityPlayerMP) {
/* 46 */         SeguidorMod.network.sendTo((IMessage)new PacketAbrirSkinAlInvocar(seg.func_110124_au()), (EntityPlayerMP)player);
/*    */       }
/*    */     } 
/* 49 */     return EnumActionResult.SUCCESS;
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\item\ItemInvocador.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */