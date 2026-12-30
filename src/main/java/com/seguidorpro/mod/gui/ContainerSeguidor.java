/*    */ package com.seguidorpro.mod.gui;
/*    */ 
/*    */ import com.seguidorpro.mod.compat.BaublesScanner;
/*    */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*    */ import net.minecraft.entity.Entity;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.entity.player.InventoryPlayer;
/*    */ import net.minecraft.inventory.Container;
/*    */ import net.minecraft.inventory.EntityEquipmentSlot;
/*    */ import net.minecraft.inventory.IInventory;
/*    */ import net.minecraft.inventory.Slot;
/*    */ import net.minecraft.item.ItemArmor;
/*    */ import net.minecraft.item.ItemStack;
/*    */ 
/*    */ public class ContainerSeguidor extends Container {
/*    */   public ContainerSeguidor(InventoryPlayer playerInv, EntitySeguidor seguidor) {
/* 17 */     this.seguidor = seguidor;
/*    */     
/* 19 */     EntityEquipmentSlot[] slotsArmadura = { EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET };
/*    */ 
/*    */ 
/*    */     
/* 23 */     for (int i = 0; i < 4; i++) {
/* 24 */       final EntityEquipmentSlot eq = slotsArmadura[i];
/* 25 */       func_75146_a(new Slot((IInventory)seguidor.equipo, i, 8, 8 + i * 18) {
/*    */             public int func_75219_a() {
/* 27 */               return 1;
/*    */             }
/*    */             public boolean func_75214_a(ItemStack stack) {
/* 30 */               return (stack.func_77973_b() instanceof ItemArmor && ((ItemArmor)stack.func_77973_b()).field_77881_a == eq);
/*    */             }
/*    */           });
/*    */     } 
/*    */ 
/*    */     
/* 36 */     func_75146_a(new Slot((IInventory)seguidor.equipo, 4, 77, 44));
/* 37 */     func_75146_a(new Slot((IInventory)seguidor.equipo, 5, 77, 62));
/*    */ 
/*    */     
/* 40 */     if (BaublesScanner.isBaublesLoaded()) {
/* 41 */       for (int b = 0; b < 7; b++) {
/* 42 */         int bx = 98 + b % 2 * 18;
/* 43 */         int by = 8 + b / 2 * 18;
/* 44 */         func_75146_a(new Slot((IInventory)seguidor.baublesInv, b, bx, by));
/*    */       } 
/*    */     }
/*    */ 
/*    */     
/* 49 */     for (int k = 0; k < 3; k++) {
/* 50 */       for (int m = 0; m < 9; m++) {
/* 51 */         func_75146_a(new Slot((IInventory)seguidor.mochila, m + k * 9 + 9, 8 + m * 18, 84 + k * 18));
/*    */       }
/*    */     } 
/*    */ 
/*    */     
/* 56 */     for (int j = 0; j < 9; j++) {
/* 57 */       func_75146_a(new Slot((IInventory)seguidor.mochila, j, 8 + j * 18, 142));
/*    */     }
/*    */ 
/*    */     
/* 61 */     for (int row = 0; row < 3; row++) {
/* 62 */       for (int m = 0; m < 9; m++) {
/* 63 */         func_75146_a(new Slot((IInventory)playerInv, m + row * 9 + 9, 8 + m * 18, 174 + row * 18));
/*    */       }
/*    */     } 
/* 66 */     for (int col = 0; col < 9; col++)
/* 67 */       func_75146_a(new Slot((IInventory)playerInv, col, 8 + col * 18, 232)); 
/*    */   }
/*    */   
/*    */   private final EntitySeguidor seguidor;
/*    */   
/*    */   public boolean func_75145_c(EntityPlayer playerIn) {
/* 73 */     return (this.seguidor.func_70089_S() && this.seguidor.esDueno(playerIn) && this.seguidor.func_70068_e((Entity)playerIn) <= 64.0D);
/*    */   }
/*    */ 
/*    */   
/*    */   public ItemStack func_82846_b(EntityPlayer playerIn, int index) {
/* 78 */     ItemStack copy = ItemStack.field_190927_a;
/* 79 */     Slot slot = this.field_75151_b.get(index);
/* 80 */     if (slot != null && slot.func_75216_d()) {
/* 81 */       ItemStack current = slot.func_75211_c();
/* 82 */       copy = current.func_77946_l();
/* 83 */       int totalSeguidor = BaublesScanner.isBaublesLoaded() ? 49 : 42;
/* 84 */       if (index < totalSeguidor) {
/* 85 */         if (!func_75135_a(current, totalSeguidor, this.field_75151_b.size(), true)) {
/* 86 */           return ItemStack.field_190927_a;
/*    */         }
/* 88 */       } else if (!func_75135_a(current, 0, totalSeguidor, false)) {
/* 89 */         return ItemStack.field_190927_a;
/*    */       } 
/* 91 */       if (current.func_190926_b()) { slot.func_75215_d(ItemStack.field_190927_a); }
/* 92 */       else { slot.func_75218_e(); }
/*    */     
/* 94 */     }  return copy;
/*    */   }
/*    */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\gui\ContainerSeguidor.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */