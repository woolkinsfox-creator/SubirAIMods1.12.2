/*     */ package com.seguidorpro.mod.compat;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.util.text.ITextComponent;
/*     */ import net.minecraft.util.text.TextComponentString;
/*     */ import net.minecraftforge.fml.common.FMLCommonHandler;
/*     */ 
/*     */ public class LangHelper {
/*     */   public static String getLangCode() {
/*     */     try {
/*  11 */       if (FMLCommonHandler.instance().getSide().isClient()) {
/*  12 */         return Minecraft.func_71410_x().func_135016_M().func_135041_c().func_135034_a().toLowerCase();
/*     */       }
/*  14 */     } catch (Throwable throwable) {}
/*  15 */     return "es_es";
/*     */   }
/*     */   
/*     */   public static String tr(String key, Object... args) {
/*  19 */     String lang = getLangCode();
/*  20 */     String template = getTemplate(lang, key);
/*  21 */     if (args != null && args.length > 0) {
/*     */       try {
/*  23 */         return String.format(template, args);
/*  24 */       } catch (Exception e) {
/*  25 */         return template;
/*     */       } 
/*     */     }
/*  28 */     return template;
/*     */   }
/*     */   
/*     */   public static void send(EntityPlayer player, String key, Object... args) {
/*  32 */     if (player != null && !player.field_70170_p.field_72995_K) {
/*  33 */       player.func_145747_a((ITextComponent)new TextComponentString(tr(key, args)));
/*     */     }
/*     */   }
/*     */   
/*     */   private static String getTemplate(String lang, String key) {
/*  38 */     boolean isEn = lang.startsWith("en");
/*  39 */     boolean isPt = lang.startsWith("pt");
/*  40 */     boolean isJa = lang.startsWith("ja");
/*     */     
/*  42 */     if (key.equals("private")) {
/*  43 */       if (isEn) return "This follower belongs to another player."; 
/*  44 */       if (isPt) return "Este seguidor pertence a outro jogador."; 
/*  45 */       if (isJa) return "Kono follower wa hoka no player no mono desu."; 
/*  46 */       return "Este seguidor pertenece a otro jugador.";
/*     */     } 
/*  48 */     if (key.equals("mode_follow")) {
/*  49 */       if (isEn) return "%s: Following you"; 
/*  50 */       if (isPt) return "%s: Seguindo voce"; 
/*  51 */       if (isJa) return "%s: Tsuiju mode"; 
/*  52 */       return "%s: Seguirte";
/*     */     } 
/*  54 */     if (key.equals("mode_stay")) {
/*  55 */       if (isEn) return "%s: Staying still"; 
/*  56 */       if (isPt) return "%s: Parado"; 
/*  57 */       if (isJa) return "%s: Taiki mode"; 
/*  58 */       return "%s: Quieto";
/*     */     } 
/*  60 */     if (key.equals("mode_patrol")) {
/*  61 */       if (isEn) return "%s: Patrolling"; 
/*  62 */       if (isPt) return "%s: Patrulhando"; 
/*  63 */       if (isJa) return "%s: Junkai mode"; 
/*  64 */       return "%s: Patrullar";
/*     */     } 
/*  66 */     if (key.equals("no_pickaxe")) {
/*  67 */       if (isEn) return "%s: I don't have a pickaxe."; 
/*  68 */       if (isPt) return "%s: Nao tenho picareta."; 
/*  69 */       if (isJa) return "%s: Tsuruhashi wo motte imasen."; 
/*  70 */       return "%s: No tengo pico.";
/*     */     } 
/*  72 */     if (key.equals("no_axe")) {
/*  73 */       if (isEn) return "%s: I don't have an axe."; 
/*  74 */       if (isPt) return "%s: Nao tenho machado."; 
/*  75 */       if (isJa) return "%s: Ono wo motte imasen."; 
/*  76 */       return "%s: No tengo hacha.";
/*     */     } 
/*  78 */     if (key.equals("mining_start")) {
/*  79 */       if (isEn) return "%s: Scanning nearby ores and within 100x100..."; 
/*  80 */       if (isPt) return "%s: Escaneando minerios proximos e em 100x100..."; 
/*  81 */       if (isJa) return "%s: 100x100 hani no koseki wo scan chu..."; 
/*  82 */       return "%s: Escaneando minerales cercanos y en 100x100...";
/*     */     } 
/*  84 */     if (key.equals("mining_done")) {
/*  85 */       if (isEn) return "%s: No more ores found within 100x100."; 
/*  86 */       if (isPt) return "%s: Nao encontrei mais minerios no alcance 100x100."; 
/*  87 */       if (isJa) return "%s: 100x100 hani ni koseki ga mitsukarimasen deshita."; 
/*  88 */       return "%s: No encontre mas minerales en el rango 100x100.";
/*     */     } 
/*  90 */     if (key.equals("chopping_start")) {
/*  91 */       if (isEn) return "%s: Looking for trees to chop from the base..."; 
/*  92 */       if (isPt) return "%s: Procurando arvores para cortar pela base..."; 
/*  93 */       if (isJa) return "%s: Nemoto kara bassai suru ki wo sagashite imasu..."; 
/*  94 */       return "%s: Buscando arboles para talar desde el tronco de abajo...";
/*     */     } 
/*  96 */     if (key.equals("chopping_done")) {
/*  97 */       if (isEn) return "%s: No more nearby trees found."; 
/*  98 */       if (isPt) return "%s: Nao encontrei mais arvores proximas."; 
/*  99 */       if (isJa) return "%s: Chikaku ni ki ga mitsukarimasen deshita."; 
/* 100 */       return "%s: No encontre mas arboles cercanos.";
/*     */     } 
/* 102 */     if (key.equals("home_set")) {
/* 103 */       if (isEn) return "%s: Home set at bed (%d, %d, %d)."; 
/* 104 */       if (isPt) return "%s: Casa definida na cama (%d, %d, %d)."; 
/* 105 */       if (isJa) return "%s: Bed (%d, %d, %d) wo jitaku ni settei shimashita."; 
/* 106 */       return "%s: Hogar asignado en la cama (%d, %d, %d).";
/*     */     } 
/* 108 */     if (key.equals("home_not_found")) {
/* 109 */       if (isEn) return "%s: I couldn't find any free bed inside a room with a door."; 
/* 110 */       if (isPt) return "%s: Nao encontrei nenhuma cama livre dentro de um quarto com porta."; 
/* 111 */       if (isJa) return "%s: Door no aru heya ni aiteiru bed ga mitsukarimasen deshita."; 
/* 112 */       return "%s: No encontre ninguna cama libre dentro de una habitacion con puerta.";
/*     */     } 
/* 114 */     if (key.equals("level_up")) {
/* 115 */       if (isEn) return "%s leveled up to level %d."; 
/* 116 */       if (isPt) return "%s subiu para o nivel %d."; 
/* 117 */       if (isJa) return "%s ga level %d ni agarimashita."; 
/* 118 */       return "%s subio al nivel %d.";
/*     */     } 
/* 120 */     if (key.equals("low_hp")) {
/* 121 */       if (isEn) return "%s reached 1 HP and is regenerating progressively."; 
/* 122 */       if (isPt) return "%s chegou a 1 de vida e esta se regenerando progressivamente."; 
/* 123 */       if (isJa) return "%s no tairyoku ga 1 ni nari, jojoni kaifuku shite imasu."; 
/* 124 */       return "%s llego a 1 de vida y se esta regenerando progresivamente.";
/*     */     } 
/* 126 */     if (key.equals("full_hp")) {
/* 127 */       if (isEn) return "%s has finished regenerating all health."; 
/* 128 */       if (isPt) return "%s terminou de regenerar toda a sua vida."; 
/* 129 */       if (isJa) return "%s no tairyoku ga kanzen ni kaifuku shimashita."; 
/* 130 */       return "%s ha terminado de regenerar toda su vida.";
/*     */     } 
/* 132 */     if (key.equals("no_food_sleep")) {
/* 133 */       if (isEn) return "%s: I have no food, going to sleep to heal."; 
/* 134 */       if (isPt) return "%s: Nao tenho comida, vou dormir para me curar."; 
/* 135 */       if (isJa) return "%s: Shokuryo ga nai tame, nete kaifuku shimasu."; 
/* 136 */       return "%s: No tengo comida, me voy a dormir para curarme.";
/*     */     } 
/* 138 */     if (key.equals("using_backpack")) {
/* 139 */       if (isEn) return "%s: My inventory is full, storing items in a Useful Backpack."; 
/* 140 */       if (isPt) return "%s: Meu inventario encheu, guardando itens na mochila."; 
/* 141 */       if (isJa) return "%s: Inventory ga ippai no tame, backpack ni shuno shimasu."; 
/* 142 */       return "%s: Mi inventario se lleno, guardando cosas en una mochila de Useful Backpacks.";
/*     */     } 
/* 144 */     if (key.equals("all_full")) {
/* 145 */       if (isEn) return "%s: My inventory and all backpacks are completely full!"; 
/* 146 */       if (isPt) return "%s: Meu inventario e todas as mochilas estao completamente cheios!"; 
/* 147 */       if (isJa) return "%s: Inventory to subete no backpack ga ippai desu!"; 
/* 148 */       return "%s: Mi inventario y todas las mochilas estan completamente llenos!";
/*     */     } 
/* 150 */     if (key.equals("give_food")) {
/* 151 */       if (isEn) return "%s: You look hungry! Here, take some food."; 
/* 152 */       if (isPt) return "%s: Voce esta com fome! Pegue um pouco de comida."; 
/* 153 */       if (isJa) return "%s: Onaka ga sukimashita ka? Tabemono wo douzo."; 
/* 154 */       return "%s: Tienes hambre! Toma un poco de comida.";
/*     */     } 
/* 156 */     if (key.equals("bp_contents")) {
/* 157 */       if (isEn) return "Backpack contents:"; 
/* 158 */       if (isPt) return "Conteudo da mochila:"; 
/* 159 */       if (isJa) return "Backpack nakami:"; 
/* 160 */       return "Contenido de la mochila:";
/*     */     } 
/* 162 */     if (key.equals("bp_empty")) {
/* 163 */       if (isEn) return "Empty backpack"; 
/* 164 */       if (isPt) return "Mochila vazia"; 
/* 165 */       if (isJa) return "Kara no backpack"; 
/* 166 */       return "Mochila vacia";
/*     */     } 
/* 168 */     return key;
/*     */   }
/*     */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\compat\LangHelper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */