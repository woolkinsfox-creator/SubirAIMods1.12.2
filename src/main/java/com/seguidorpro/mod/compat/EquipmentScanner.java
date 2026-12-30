/*     */ package com.seguidorpro.mod.compat;
/*     */ import com.google.common.collect.Multimap;
/*     */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*     */ import java.util.Collection;
/*     */ import java.util.Map;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.enchantment.Enchantment;
/*     */ import net.minecraft.enchantment.EnchantmentHelper;
/*     */ import net.minecraft.entity.SharedMonsterAttributes;
/*     */ import net.minecraft.entity.ai.attributes.AttributeModifier;
/*     */ import net.minecraft.init.Blocks;
/*     */ import net.minecraft.init.Enchantments;
/*     */ import net.minecraft.inventory.EntityEquipmentSlot;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemArmor;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.world.World;
/*     */ 
/*     */ public class EquipmentScanner {
/*     */   public static void equiparMejorArmadura(EntitySeguidor seg) {
/*  22 */     EntityEquipmentSlot[] armorSlots = { EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET };
/*     */ 
/*     */ 
/*     */     
/*  26 */     for (int idx = 0; idx < 4; idx++) {
/*  27 */       EntityEquipmentSlot slotTipo = armorSlots[idx];
/*  28 */       ItemStack actual = seg.equipo.func_70301_a(idx);
/*     */       
/*  30 */       if (actual.func_190926_b() || !EnchantmentHelper.func_190938_b(actual)) {
/*     */ 
/*     */ 
/*     */         
/*  34 */         double mejorPuntaje = obtenerPuntajeArmadura(actual, slotTipo);
/*  35 */         int mejorSlotMochila = -1;
/*     */         
/*  37 */         for (int i = 0; i < seg.mochila.func_70302_i_(); i++) {
/*  38 */           ItemStack st = seg.mochila.func_70301_a(i);
/*  39 */           if (!st.func_190926_b() && esArmaduraParaSlot(st, slotTipo) && !EnchantmentHelper.func_190938_b(st)) {
/*  40 */             double p = obtenerPuntajeArmadura(st, slotTipo);
/*  41 */             if (p > mejorPuntaje) {
/*  42 */               mejorPuntaje = p;
/*  43 */               mejorSlotMochila = i;
/*     */             } 
/*     */           } 
/*     */         } 
/*     */         
/*  48 */         if (mejorSlotMochila >= 0) {
/*  49 */           ItemStack nueva = seg.mochila.func_70301_a(mejorSlotMochila);
/*  50 */           seg.equipo.func_70299_a(idx, nueva);
/*  51 */           seg.mochila.func_70299_a(mejorSlotMochila, actual);
/*  52 */           seg.sincronizarEquipoVisible();
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */   private static boolean esArmaduraParaSlot(ItemStack st, EntityEquipmentSlot slotTipo) {
/*  58 */     if (st.func_77973_b() instanceof ItemArmor) {
/*  59 */       return (((ItemArmor)st.func_77973_b()).field_77881_a == slotTipo);
/*     */     }
/*  61 */     return st.func_77973_b().isValidArmor(st, slotTipo, null);
/*     */   }
/*     */   
/*     */   private static double obtenerPuntajeArmadura(ItemStack st, EntityEquipmentSlot slotTipo) {
/*  65 */     if (st.func_190926_b() || !esArmaduraParaSlot(st, slotTipo)) return -1.0D; 
/*  66 */     double puntaje = 0.0D;
/*  67 */     if (st.func_77973_b() instanceof ItemArmor) {
/*  68 */       ItemArmor armor = (ItemArmor)st.func_77973_b();
/*  69 */       puntaje += armor.field_77879_b * 4.0D;
/*  70 */       puntaje += armor.field_189415_e * 2.0D;
/*     */     } 
/*  72 */     Multimap<String, AttributeModifier> map = st.func_111283_C(slotTipo);
/*  73 */     Collection<AttributeModifier> mods = map.get(SharedMonsterAttributes.field_188791_g.func_111108_a());
/*  74 */     if (mods != null)
/*  75 */       for (AttributeModifier m : mods) {
/*  76 */         if (m.func_111169_c() == 0) puntaje += m.func_111164_d() * 4.0D;
/*     */       
/*     */       }  
/*  79 */     Map<Enchantment, Integer> enchants = EnchantmentHelper.func_82781_a(st);
/*  80 */     for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
/*  81 */       Enchantment ench = entry.getKey();
/*  82 */       int lvl = ((Integer)entry.getValue()).intValue();
/*  83 */       if (ench == Enchantments.field_190941_k || ench == Enchantments.field_190940_C)
/*  84 */         continue;  if (ench == Enchantments.field_180310_c) { puntaje += lvl * 3.5D; continue; }
/*  85 */        if (ench == Enchantments.field_180308_g || ench == Enchantments.field_77329_d || ench == Enchantments.field_185297_d) { puntaje += lvl * 2.0D; continue; }
/*  86 */        if (ench == Enchantments.field_185307_s || ench == Enchantments.field_185296_A) { puntaje += lvl * 2.5D; continue; }
/*  87 */        puntaje += lvl * 1.5D;
/*     */     } 
/*  89 */     return puntaje;
/*     */   }
/*     */   
/*     */   public static boolean tieneFlechas(EntitySeguidor seg) {
/*  93 */     if (seg.equipo.func_70301_a(5).func_77973_b() instanceof ItemArrow) return true; 
/*  94 */     for (int i = 0; i < seg.mochila.func_70302_i_(); i++) {
/*  95 */       ItemStack st = seg.mochila.func_70301_a(i);
/*  96 */       if (!st.func_190926_b() && st.func_77973_b() instanceof ItemArrow) return true; 
/*     */     } 
/*  98 */     return UsefulBackpacksScanner.tieneItemEnMochilas(seg, ItemArrow.class);
/*     */   }
/*     */   
/*     */   public static ItemStack consumirFlecha(EntitySeguidor seg) {
/* 102 */     ItemStack off = seg.equipo.func_70301_a(5);
/* 103 */     if (!off.func_190926_b() && off.func_77973_b() instanceof ItemArrow) {
/* 104 */       ItemStack f = off.func_77979_a(1);
/* 105 */       if (off.func_190926_b()) seg.equipo.func_70299_a(5, ItemStack.field_190927_a); 
/* 106 */       return f;
/*     */     } 
/* 108 */     for (int i = 0; i < seg.mochila.func_70302_i_(); i++) {
/* 109 */       ItemStack st = seg.mochila.func_70301_a(i);
/* 110 */       if (!st.func_190926_b() && st.func_77973_b() instanceof ItemArrow) {
/* 111 */         ItemStack f = st.func_77979_a(1);
/* 112 */         if (st.func_190926_b()) seg.mochila.func_70299_a(i, ItemStack.field_190927_a); 
/* 113 */         return f;
/*     */       } 
/*     */     } 
/* 116 */     return UsefulBackpacksScanner.extraerUnItemPorClase(seg, ItemArrow.class);
/*     */   }
/*     */   
/*     */   public static boolean equiparMejorArco(EntitySeguidor seg) {
/* 120 */     if (!tieneFlechas(seg)) return false;
/*     */     
/* 122 */     ItemStack actual = seg.equipo.func_70301_a(4);
/* 123 */     double mejorPuntaje = (actual.func_77973_b() instanceof net.minecraft.item.ItemBow) ? obtenerPuntajeArco(actual) : -1.0D;
/* 124 */     int mejorSlot = -1;
/*     */     
/* 126 */     for (int i = 0; i < seg.mochila.func_70302_i_(); i++) {
/* 127 */       ItemStack st = seg.mochila.func_70301_a(i);
/* 128 */       if (!st.func_190926_b() && st.func_77973_b() instanceof net.minecraft.item.ItemBow) {
/* 129 */         double p = obtenerPuntajeArco(st);
/* 130 */         if (p > mejorPuntaje) {
/* 131 */           mejorPuntaje = p;
/* 132 */           mejorSlot = i;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 137 */     if (mejorSlot < 0) {
/* 138 */       ItemStack deBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer()
/*     */           {
/*     */             public double score(ItemStack st) {
/* 141 */               return (st.func_77973_b() instanceof net.minecraft.item.ItemBow) ? EquipmentScanner.obtenerPuntajeArco(st) : -1.0D;
/*     */             }
/*     */           },  mejorPuntaje);
/* 144 */       if (!deBp.func_190926_b()) {
/* 145 */         seg.equipo.func_70299_a(4, deBp);
/* 146 */         if (!actual.func_190926_b()) seg.guardarEnMochila(actual); 
/* 147 */         seg.sincronizarEquipoVisible();
/* 148 */         return true;
/*     */       } 
/*     */     } 
/*     */     
/* 152 */     if (mejorSlot >= 0) {
/* 153 */       seg.equipo.func_70299_a(4, seg.mochila.func_70301_a(mejorSlot));
/* 154 */       seg.mochila.func_70299_a(mejorSlot, actual);
/* 155 */       seg.sincronizarEquipoVisible();
/* 156 */       return true;
/*     */     } 
/* 158 */     return (mejorPuntaje > 0.0D);
/*     */   }
/*     */   
/*     */   private static double obtenerPuntajeArco(ItemStack arco) {
/* 162 */     double puntaje = 10.0D;
/* 163 */     Map<Enchantment, Integer> enchants = EnchantmentHelper.func_82781_a(arco);
/* 164 */     for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
/* 165 */       Enchantment ench = entry.getKey();
/* 166 */       int lvl = ((Integer)entry.getValue()).intValue();
/* 167 */       if (ench == Enchantments.field_185309_u) { puntaje += lvl * 5.0D; continue; }
/* 168 */        if (ench == Enchantments.field_185311_w) { puntaje += 4.0D; continue; }
/* 169 */        if (ench == Enchantments.field_185310_v) { puntaje += lvl * 2.0D; continue; }
/* 170 */        if (ench == Enchantments.field_185312_x) { puntaje += 6.0D; continue; }
/* 171 */        puntaje += lvl * 1.5D;
/*     */     } 
/* 173 */     return puntaje;
/*     */   }
/*     */   
/*     */   public static void equiparMejorCombate(EntitySeguidor seg) {
/* 177 */     int mejorSlotArma = -1;
/* 178 */     ItemStack manoActual = seg.equipo.func_70301_a(4);
/* 179 */     double mejorDano = (manoActual.func_77973_b() instanceof net.minecraft.item.ItemBow) ? 0.0D : obtenerDanoArma(manoActual);
/*     */     
/* 181 */     for (int i = 0; i < seg.mochila.func_70302_i_(); i++) {
/* 182 */       ItemStack st = seg.mochila.func_70301_a(i);
/* 183 */       if (!st.func_190926_b() && !(st.func_77973_b() instanceof net.minecraft.item.ItemShield) && !(st.func_77973_b() instanceof net.minecraft.item.ItemBow)) {
/* 184 */         double d = obtenerDanoArma(st);
/* 185 */         if (d > mejorDano) {
/* 186 */           mejorDano = d;
/* 187 */           mejorSlotArma = i;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 192 */     double minDanoBp = mejorDano;
/* 193 */     ItemStack armaBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer()
/*     */         {
/*     */           public double score(ItemStack st) {
/* 196 */             if (st.func_77973_b() instanceof net.minecraft.item.ItemShield || st.func_77973_b() instanceof net.minecraft.item.ItemBow) return -1.0D; 
/* 197 */             return EquipmentScanner.obtenerDanoArma(st);
/*     */           }
/*     */         },  minDanoBp);
/*     */     
/* 201 */     if (!armaBp.func_190926_b()) {
/* 202 */       seg.equipo.func_70299_a(4, armaBp);
/* 203 */       if (!manoActual.func_190926_b()) seg.guardarEnMochila(manoActual); 
/* 204 */     } else if (mejorSlotArma >= 0) {
/* 205 */       seg.equipo.func_70299_a(4, seg.mochila.func_70301_a(mejorSlotArma));
/* 206 */       seg.mochila.func_70299_a(mejorSlotArma, manoActual);
/*     */     } 
/*     */     
/* 209 */     ItemStack offHand = seg.equipo.func_70301_a(5);
/* 210 */     if (offHand.func_190926_b() || !(offHand.func_77973_b() instanceof net.minecraft.item.ItemShield)) {
/* 211 */       int mejorSlotEscudo = -1;
/* 212 */       int mejorDurabilidad = -1;
/* 213 */       for (int j = 0; j < seg.mochila.func_70302_i_(); j++) {
/* 214 */         ItemStack st = seg.mochila.func_70301_a(j);
/* 215 */         if (!st.func_190926_b() && st.func_77973_b() instanceof net.minecraft.item.ItemShield) {
/* 216 */           int dur = st.func_77958_k() - st.func_77952_i();
/* 217 */           if (dur > mejorDurabilidad) {
/* 218 */             mejorDurabilidad = dur;
/* 219 */             mejorSlotEscudo = j;
/*     */           } 
/*     */         } 
/*     */       } 
/* 223 */       if (mejorSlotEscudo >= 0) {
/* 224 */         seg.equipo.func_70299_a(5, seg.mochila.func_70301_a(mejorSlotEscudo));
/* 225 */         seg.mochila.func_70299_a(mejorSlotEscudo, offHand);
/*     */       } else {
/* 227 */         ItemStack escudoBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer()
/*     */             {
/*     */               public double score(ItemStack st) {
/* 230 */                 return (st.func_77973_b() instanceof net.minecraft.item.ItemShield) ? (st.func_77958_k() - st.func_77952_i() + 1) : -1.0D;
/*     */               }
/*     */             },  0.0D);
/* 233 */         if (!escudoBp.func_190926_b()) {
/* 234 */           seg.equipo.func_70299_a(5, escudoBp);
/* 235 */           if (!offHand.func_190926_b()) seg.guardarEnMochila(offHand); 
/*     */         } 
/*     */       } 
/*     */     } 
/* 239 */     seg.sincronizarEquipoVisible();
/*     */   }
/*     */   
/*     */   public static boolean equiparMejorPicoParaBloque(EntitySeguidor seg, World world, BlockPos pos) {
/* 243 */     IBlockState state = (world != null && pos != null) ? world.func_180495_p(pos) : Blocks.field_150348_b.func_176223_P();
/* 244 */     int nivelRequerido = state.func_177230_c().getHarvestLevel(state);
/*     */     
/* 246 */     ItemStack manoActual = seg.equipo.func_70301_a(4);
/* 247 */     double mejorPuntaje = esPicoAdecuado(manoActual, state, nivelRequerido) ? obtenerPuntajePicoBloque(manoActual, state) : -1.0D;
/* 248 */     int mejorSlot = -1;
/*     */     
/* 250 */     for (int i = 0; i < seg.mochila.func_70302_i_(); i++) {
/* 251 */       ItemStack st = seg.mochila.func_70301_a(i);
/* 252 */       if (esPicoAdecuado(st, state, nivelRequerido)) {
/* 253 */         double p = obtenerPuntajePicoBloque(st, state);
/* 254 */         if (p > mejorPuntaje) {
/* 255 */           mejorPuntaje = p;
/* 256 */           mejorSlot = i;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 261 */     final IBlockState stFinal = state;
/* 262 */     final int nivFinal = nivelRequerido;
/* 263 */     ItemStack picoBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer()
/*     */         {
/*     */           public double score(ItemStack st) {
/* 266 */             return EquipmentScanner.esPicoAdecuado(st, stFinal, nivFinal) ? EquipmentScanner.obtenerPuntajePicoBloque(st, stFinal) : -1.0D;
/*     */           }
/*     */         }mejorPuntaje);
/*     */     
/* 270 */     if (!picoBp.func_190926_b()) {
/* 271 */       seg.equipo.func_70299_a(4, picoBp);
/* 272 */       if (!manoActual.func_190926_b()) seg.guardarEnMochila(manoActual); 
/* 273 */       seg.sincronizarEquipoVisible();
/* 274 */       return true;
/*     */     } 
/*     */     
/* 277 */     if (mejorSlot >= 0) {
/* 278 */       seg.equipo.func_70299_a(4, seg.mochila.func_70301_a(mejorSlot));
/* 279 */       seg.mochila.func_70299_a(mejorSlot, manoActual);
/* 280 */       seg.sincronizarEquipoVisible();
/* 281 */       return true;
/*     */     } 
/* 283 */     return (mejorPuntaje > 0.0D);
/*     */   }
/*     */   
/*     */   public static boolean esPicoAdecuado(ItemStack st, IBlockState state, int nivelRequerido) {
/* 287 */     if (st.func_190926_b()) return false; 
/* 288 */     Item it = st.func_77973_b();
/* 289 */     boolean esPico = (it instanceof net.minecraft.item.ItemPickaxe || it.getToolClasses(st).contains("pickaxe"));
/* 290 */     if (!esPico) return false; 
/* 291 */     int nivelPico = it.getHarvestLevel(st, "pickaxe", null, state);
/* 292 */     return (nivelPico >= nivelRequerido);
/*     */   }
/*     */   
/*     */   private static double obtenerPuntajePicoBloque(ItemStack st, IBlockState state) {
/* 296 */     float vel = st.func_150997_a(state);
/* 297 */     int harvest = st.func_77973_b().getHarvestLevel(st, "pickaxe", null, state);
/* 298 */     int eff = EnchantmentHelper.func_77506_a(Enchantments.field_185305_q, st);
/* 299 */     return vel + harvest * 5.0D + eff * 3.0D;
/*     */   }
/*     */   
/*     */   public static int calcularTicksMinadoBloque(EntitySeguidor seg, World world, BlockPos pos) {
/* 303 */     IBlockState state = world.func_180495_p(pos);
/* 304 */     float dureza = state.func_185887_b(world, pos);
/* 305 */     if (dureza < 0.0F) return 999999; 
/* 306 */     if (dureza == 0.0F) return 2;
/*     */     
/* 308 */     ItemStack mano = seg.equipo.func_70301_a(4);
/* 309 */     float vel = mano.func_190926_b() ? 1.0F : mano.func_150997_a(state);
/* 310 */     if (vel > 1.0F) {
/* 311 */       int eff = EnchantmentHelper.func_77506_a(Enchantments.field_185305_q, mano);
/* 312 */       if (eff > 0) vel += (eff * eff + 1);
/*     */     
/*     */     } 
/* 315 */     String toolRequerida = state.func_177230_c().getHarvestTool(state);
/* 316 */     boolean puedeCosechar = (toolRequerida == null);
/* 317 */     if (!puedeCosechar && !mano.func_190926_b()) {
/* 318 */       int nivel = mano.func_77973_b().getHarvestLevel(mano, toolRequerida, null, state);
/* 319 */       if (nivel >= state.func_177230_c().getHarvestLevel(state)) {
/* 320 */         puedeCosechar = true;
/*     */       }
/*     */     } 
/*     */     
/* 324 */     float factor = puedeCosechar ? 30.0F : 100.0F;
/* 325 */     float progresoPorTick = vel / dureza * factor;
/* 326 */     if (progresoPorTick <= 1.0E-4F) return 200; 
/* 327 */     int ticks = (int)Math.ceil((1.0F / progresoPorTick));
/* 328 */     return Math.max(4, Math.min(200, ticks));
/*     */   }
/*     */   
/*     */   public static boolean equiparMejorPico(EntitySeguidor seg) {
/* 332 */     return equiparMejorPicoParaBloque(seg, null, null);
/*     */   }
/*     */   
/*     */   public static boolean equiparMejorHacha(EntitySeguidor seg) {
/* 336 */     return equiparMejorHerramienta(seg, false);
/*     */   }
/*     */   
/*     */   private static boolean equiparMejorHerramienta(EntitySeguidor seg, boolean esPico) {
/* 340 */     ItemStack manoActual = seg.equipo.func_70301_a(4);
/* 341 */     float mejorPuntaje = esHerramientaValida(manoActual, esPico) ? obtenerVelocidadHerramienta(manoActual, esPico) : -1.0F;
/* 342 */     int mejorSlot = -1;
/*     */     
/* 344 */     for (int i = 0; i < seg.mochila.func_70302_i_(); i++) {
/* 345 */       ItemStack st = seg.mochila.func_70301_a(i);
/* 346 */       if (esHerramientaValida(st, esPico)) {
/* 347 */         float p = obtenerVelocidadHerramienta(st, esPico);
/* 348 */         if (p > mejorPuntaje) {
/* 349 */           mejorPuntaje = p;
/* 350 */           mejorSlot = i;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 355 */     final boolean esPicoFinal = esPico;
/* 356 */     ItemStack herBp = UsefulBackpacksScanner.extraerMejorItemDeMochilas(seg, new UsefulBackpacksScanner.ItemScorer()
/*     */         {
/*     */           public double score(ItemStack st) {
/* 359 */             return EquipmentScanner.esHerramientaValida(st, esPicoFinal) ? EquipmentScanner.obtenerVelocidadHerramienta(st, esPicoFinal) : -1.0D;
/*     */           }
/*     */         }mejorPuntaje);
/*     */     
/* 363 */     if (!herBp.func_190926_b()) {
/* 364 */       seg.equipo.func_70299_a(4, herBp);
/* 365 */       if (!manoActual.func_190926_b()) seg.guardarEnMochila(manoActual); 
/* 366 */       seg.sincronizarEquipoVisible();
/* 367 */       return true;
/*     */     } 
/*     */     
/* 370 */     if (mejorSlot >= 0) {
/* 371 */       seg.equipo.func_70299_a(4, seg.mochila.func_70301_a(mejorSlot));
/* 372 */       seg.mochila.func_70299_a(mejorSlot, manoActual);
/* 373 */       seg.sincronizarEquipoVisible();
/* 374 */       return true;
/*     */     } 
/* 376 */     return (mejorPuntaje > 0.0F);
/*     */   }
/*     */   
/*     */   private static boolean esHerramientaValida(ItemStack st, boolean esPico) {
/* 380 */     if (st.func_190926_b()) return false; 
/* 381 */     Item it = st.func_77973_b();
/* 382 */     if (esPico) return (it instanceof net.minecraft.item.ItemPickaxe || it.getToolClasses(st).contains("pickaxe")); 
/* 383 */     return (it instanceof net.minecraft.item.ItemAxe || it.getToolClasses(st).contains("axe"));
/*     */   }
/*     */   
/*     */   private static float obtenerVelocidadHerramienta(ItemStack st, boolean esPico) {
/* 387 */     if (st.func_190926_b()) return 0.0F; 
/* 388 */     float vel = st.func_150997_a(esPico ? Blocks.field_150348_b.func_176223_P() : Blocks.field_150364_r.func_176223_P());
/* 389 */     int harvest = st.func_77973_b().getHarvestLevel(st, esPico ? "pickaxe" : "axe", null, null);
/* 390 */     int eff = EnchantmentHelper.func_77506_a(Enchantments.field_185305_q, st);
/* 391 */     return vel + harvest * 5.0F + eff * 3.0F;
/*     */   }
/*     */   
/*     */   private static double obtenerDanoArma(ItemStack st) {
/* 395 */     if (st.func_190926_b()) return 0.0D; 
/* 396 */     Item it = st.func_77973_b();
/* 397 */     double base = 0.0D;
/* 398 */     if (it instanceof ItemSword) { base = ((ItemSword)it).func_150931_i() + 4.0D; }
/* 399 */     else if (it instanceof net.minecraft.item.ItemTool) { base = 2.0D; }
/*     */     
/* 401 */     Multimap<String, AttributeModifier> map = st.func_111283_C(EntityEquipmentSlot.MAINHAND);
/* 402 */     Collection<AttributeModifier> mods = map.get(SharedMonsterAttributes.field_111264_e.func_111108_a());
/* 403 */     if (mods != null) {
/* 404 */       double attrSum = 0.0D;
/* 405 */       for (AttributeModifier mod : mods) {
/* 406 */         if (mod.func_111169_c() == 0) attrSum += mod.func_111164_d(); 
/*     */       } 
/* 408 */       if (attrSum > 0.0D) base = attrSum + 1.0D; 
/*     */     } 
/* 410 */     int sharp = EnchantmentHelper.func_77506_a(Enchantments.field_185302_k, st);
/* 411 */     int smite = EnchantmentHelper.func_77506_a(Enchantments.field_185303_l, st);
/* 412 */     return base + sharp * 1.5D + smite * 1.0D;
/*     */   }
/*     */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\compat\EquipmentScanner.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
