/*     */ package com.seguidorpro.mod.compat;
/*     */ 
/*     */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import net.minecraft.inventory.InventoryBasic;
/*     */ import net.minecraft.item.ItemFood;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.nbt.NBTTagList;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraftforge.items.CapabilityItemHandler;
/*     */ import net.minecraftforge.items.IItemHandler;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class UsefulBackpacksScanner
/*     */ {
/*     */   public static boolean esMochilaUseful(ItemStack stack) {
/*  23 */     if (stack.func_190926_b()) return false; 
/*  24 */     ResourceLocation reg = stack.func_77973_b().getRegistryName();
/*  25 */     if (reg != null) {
/*  26 */       String modid = reg.func_110624_b().toLowerCase();
/*  27 */       String path = reg.func_110623_a().toLowerCase();
/*  28 */       if ((modid.equals("usefulbackpacks") || modid.contains("backpack")) && path.contains("backpack")) {
/*  29 */         return true;
/*     */       }
/*     */     } 
/*  32 */     return stack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
/*     */   }
/*     */   
/*     */   public static int obtenerCapacidadMochila(ItemStack backpack) {
/*  36 */     ResourceLocation reg = backpack.func_77973_b().getRegistryName();
/*  37 */     if (reg != null) {
/*  38 */       String path = reg.func_110623_a().toLowerCase();
/*  39 */       if (path.contains("large")) return 117; 
/*  40 */       if (path.contains("medium")) return 54; 
/*  41 */       if (path.contains("small")) return 27; 
/*     */     } 
/*  43 */     return 54;
/*     */   }
/*     */   
/*     */   public static boolean tieneItemEnMochilas(EntitySeguidor seg, Class<?> claseItem) {
/*  47 */     InventoryBasic[] invs = { seg.baublesInv, seg.equipo, seg.mochila };
/*  48 */     for (InventoryBasic inv : invs) {
/*  49 */       for (int i = 0; i < inv.func_70302_i_(); i++) {
/*  50 */         ItemStack bp = inv.func_70301_a(i);
/*  51 */         if (esMochilaUseful(bp))
/*  52 */           for (ItemStack it : obtenerContenidoMochila(bp)) {
/*  53 */             if (claseItem.isInstance(it.func_77973_b())) return true;
/*     */           
/*     */           }  
/*     */       } 
/*     */     } 
/*  58 */     return false;
/*     */   }
/*     */   
/*     */   public static ItemStack extraerUnItemPorClase(EntitySeguidor seg, final Class<?> claseItem) {
/*  62 */     return extraerMejorItemDeMochilas(seg, new ItemScorer()
/*     */         {
/*     */           public double score(ItemStack st) {
/*  65 */             return claseItem.isInstance(st.func_77973_b()) ? 1.0D : -1.0D;
/*     */           }
/*     */         },  0.0D, true);
/*     */   }
/*     */   
/*     */   public static ItemStack extraerMejorItemDeMochilas(EntitySeguidor seg, ItemScorer scorer, double minScore) {
/*  71 */     return extraerMejorItemDeMochilas(seg, scorer, minScore, false);
/*     */   } public static interface ItemScorer {
/*     */     double score(ItemStack param1ItemStack); }
/*     */   public static ItemStack extraerMejorItemDeMochilas(EntitySeguidor seg, ItemScorer scorer, double minScore, boolean soloUno) {
/*  75 */     InventoryBasic[] invs = { seg.baublesInv, seg.equipo, seg.mochila };
/*  76 */     ItemStack mejorMochila = ItemStack.field_190927_a;
/*  77 */     InventoryBasic mejorInv = null;
/*  78 */     int mejorSlot = -1;
/*  79 */     double mejorScore = minScore;
/*     */     
/*  81 */     for (InventoryBasic inv : invs) {
/*  82 */       for (int i = 0; i < inv.func_70302_i_(); i++) {
/*  83 */         ItemStack bp = inv.func_70301_a(i);
/*  84 */         if (esMochilaUseful(bp)) {
/*  85 */           int cap = obtenerCapacidadMochila(bp);
/*  86 */           ItemStack[] slots = leerSlotsNBT(bp, cap);
/*  87 */           for (int s = 0; s < cap; s++) {
/*  88 */             if (!slots[s].func_190926_b()) {
/*  89 */               double sc = scorer.score(slots[s]);
/*  90 */               if (sc > mejorScore) {
/*  91 */                 mejorScore = sc;
/*  92 */                 mejorMochila = bp;
/*  93 */                 mejorInv = inv;
/*  94 */                 mejorSlot = s;
/*     */               } 
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 102 */     if (!mejorMochila.func_190926_b() && mejorSlot >= 0) {
/* 103 */       ItemStack extraido; int cap = obtenerCapacidadMochila(mejorMochila);
/* 104 */       ItemStack[] slots = leerSlotsNBT(mejorMochila, cap);
/*     */       
/* 106 */       if (soloUno) {
/* 107 */         extraido = slots[mejorSlot].func_77979_a(1);
/* 108 */         if (slots[mejorSlot].func_190926_b()) slots[mejorSlot] = ItemStack.field_190927_a; 
/*     */       } else {
/* 110 */         extraido = slots[mejorSlot].func_77946_l();
/* 111 */         slots[mejorSlot] = ItemStack.field_190927_a;
/*     */       } 
/* 113 */       escribirSlotsNBT(mejorMochila, slots);
/* 114 */       if (mejorInv != null) mejorInv.func_70296_d(); 
/* 115 */       return extraido;
/*     */     } 
/* 117 */     return ItemStack.field_190927_a;
/*     */   }
/*     */   
/*     */   public static ItemStack guardarEnMochilasUseful(EntitySeguidor seg, ItemStack stack) {
/* 121 */     if (stack.func_190926_b()) return ItemStack.field_190927_a; 
/* 122 */     ItemStack restante = stack.func_77946_l();
/*     */     
/* 124 */     restante = buscarYGuardarEnInventario(seg.baublesInv, restante);
/* 125 */     if (restante.func_190926_b()) return ItemStack.field_190927_a;
/*     */     
/* 127 */     ItemStack off = seg.equipo.func_70301_a(5);
/* 128 */     if (esMochilaUseful(off)) {
/* 129 */       restante = insertarEnUnaMochila(off, restante);
/* 130 */       seg.equipo.func_70296_d();
/* 131 */       if (restante.func_190926_b()) return ItemStack.field_190927_a;
/*     */     
/*     */     } 
/* 134 */     restante = buscarYGuardarEnInventario(seg.mochila, restante);
/* 135 */     return restante;
/*     */   }
/*     */   
/*     */   private static ItemStack buscarYGuardarEnInventario(InventoryBasic inv, ItemStack stack) {
/* 139 */     ItemStack rem = stack;
/* 140 */     for (int i = 0; i < inv.func_70302_i_(); i++) {
/* 141 */       ItemStack itemMochila = inv.func_70301_a(i);
/* 142 */       if (esMochilaUseful(itemMochila)) {
/* 143 */         rem = insertarEnUnaMochila(itemMochila, rem);
/* 144 */         inv.func_70296_d();
/* 145 */         if (rem.func_190926_b()) return ItemStack.field_190927_a; 
/*     */       } 
/*     */     } 
/* 148 */     return rem;
/*     */   }
/*     */   
/*     */   public static ItemStack extraerComidaDeMochilas(EntitySeguidor seg) {
/* 152 */     return extraerUnItemPorClase(seg, ItemFood.class);
/*     */   }
/*     */   
/*     */   private static void escribirHandlerEnNBTUseful(ItemStack backpack, IItemHandler handler) {
/* 156 */     int maxSlots = handler.getSlots();
/* 157 */     ItemStack[] slots = new ItemStack[maxSlots];
/* 158 */     for (int i = 0; i < maxSlots; i++) {
/* 159 */       slots[i] = handler.getStackInSlot(i);
/*     */     }
/* 161 */     escribirSlotsNBT(backpack, slots);
/*     */   }
/*     */   
/*     */   private static ItemStack insertarEnUnaMochila(ItemStack backpack, ItemStack stackToInsert) {
/* 165 */     if (backpack.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
/* 166 */       IItemHandler handler = (IItemHandler)backpack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
/* 167 */       if (handler != null) {
/* 168 */         ItemStack itemStack = stackToInsert.func_77946_l();
/* 169 */         for (int slot = 0; slot < handler.getSlots(); slot++) {
/* 170 */           itemStack = handler.insertItem(slot, itemStack, false);
/* 171 */           if (itemStack.func_190926_b())
/*     */             break; 
/* 173 */         }  escribirHandlerEnNBTUseful(backpack, handler);
/* 174 */         return itemStack;
/*     */       } 
/*     */     } 
/*     */     
/* 178 */     int maxSlots = obtenerCapacidadMochila(backpack);
/* 179 */     ItemStack[] slots = leerSlotsNBT(backpack, maxSlots);
/* 180 */     ItemStack rem = stackToInsert.func_77946_l();
/*     */     int s;
/* 182 */     for (s = 0; s < maxSlots; s++) {
/* 183 */       if (!slots[s].func_190926_b() && slots[s].func_77969_a(rem) && ItemStack.func_77970_a(slots[s], rem)) {
/* 184 */         int space = slots[s].func_77976_d() - slots[s].func_190916_E();
/* 185 */         if (space > 0) {
/* 186 */           int move = Math.min(space, rem.func_190916_E());
/* 187 */           slots[s].func_190917_f(move);
/* 188 */           rem.func_190918_g(move);
/* 189 */           if (rem.func_190926_b())
/*     */             break; 
/*     */         } 
/*     */       } 
/*     */     } 
/* 194 */     if (!rem.func_190926_b()) {
/* 195 */       for (s = 0; s < maxSlots; s++) {
/* 196 */         if (slots[s].func_190926_b()) {
/* 197 */           slots[s] = rem.func_77946_l();
/* 198 */           rem = ItemStack.field_190927_a;
/*     */           
/*     */           break;
/*     */         } 
/*     */       } 
/*     */     }
/* 204 */     escribirSlotsNBT(backpack, slots);
/* 205 */     return rem;
/*     */   }
/*     */   
/*     */   private static ItemStack[] leerSlotsNBT(ItemStack backpack, int maxSlots) {
/* 209 */     ItemStack[] slots = new ItemStack[maxSlots];
/* 210 */     for (int s = 0; s < maxSlots; ) { slots[s] = ItemStack.field_190927_a; s++; }
/* 211 */      NBTTagCompound root = backpack.func_77978_p();
/* 212 */     if (root == null) return slots;
/*     */     
/* 214 */     NBTTagList list = null;
/* 215 */     if (root.func_150297_b("Inventory", 10)) {
/* 216 */       NBTTagCompound inv = root.func_74775_l("Inventory");
/* 217 */       if (inv.func_150297_b("Items", 9)) {
/* 218 */         list = inv.func_150295_c("Items", 10);
/*     */       }
/* 220 */     } else if (root.func_150297_b("Items", 9)) {
/* 221 */       list = root.func_150295_c("Items", 10);
/*     */     } 
/*     */     
/* 224 */     if (list != null) {
/* 225 */       for (int j = 0; j < list.func_74745_c(); j++) {
/* 226 */         NBTTagCompound itemTag = list.func_150305_b(j);
/* 227 */         int slot = itemTag.func_150297_b("Slot", 3) ? itemTag.func_74762_e("Slot") : (itemTag.func_74771_c("Slot") & 0xFF);
/* 228 */         if (slot >= 0 && slot < maxSlots) {
/* 229 */           slots[slot] = new ItemStack(itemTag);
/*     */         }
/*     */       } 
/*     */     }
/* 233 */     return slots;
/*     */   }
/*     */   
/*     */   private static void escribirSlotsNBT(ItemStack backpack, ItemStack[] slots) {
/* 237 */     NBTTagCompound root = backpack.func_77978_p();
/* 238 */     if (root == null) {
/* 239 */       root = new NBTTagCompound();
/* 240 */       backpack.func_77982_d(root);
/*     */     } 
/* 242 */     NBTTagList list = new NBTTagList();
/* 243 */     for (int s = 0; s < slots.length; s++) {
/* 244 */       if (!slots[s].func_190926_b()) {
/* 245 */         NBTTagCompound itemTag = new NBTTagCompound();
/* 246 */         itemTag.func_74768_a("Slot", s);
/* 247 */         itemTag.func_74774_a("slot", (byte)s);
/* 248 */         slots[s].func_77955_b(itemTag);
/* 249 */         list.func_74742_a((NBTBase)itemTag);
/*     */       } 
/*     */     } 
/*     */     
/* 253 */     NBTTagCompound invTag = root.func_150297_b("Inventory", 10) ? root.func_74775_l("Inventory") : new NBTTagCompound();
/*     */     
/* 255 */     invTag.func_74768_a("Size", slots.length);
/* 256 */     invTag.func_74782_a("Items", (NBTBase)list);
/* 257 */     root.func_74782_a("Inventory", (NBTBase)invTag);
/* 258 */     root.func_74782_a("Items", (NBTBase)list.func_74737_b());
/*     */   }
/*     */   
/*     */   public static List<ItemStack> obtenerContenidoMochila(ItemStack backpack) {
/* 262 */     List<ItemStack> lista = new ArrayList<>();
/* 263 */     if (!esMochilaUseful(backpack)) return lista; 
/* 264 */     int maxSlots = obtenerCapacidadMochila(backpack);
/* 265 */     ItemStack[] slots = leerSlotsNBT(backpack, maxSlots);
/* 266 */     for (ItemStack st : slots) {
/* 267 */       if (!st.func_190926_b()) lista.add(st); 
/*     */     } 
/* 269 */     return lista;
/*     */   }
/*     */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\compat\UsefulBackpacksScanner.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */