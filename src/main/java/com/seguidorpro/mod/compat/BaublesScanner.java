/*     */ package com.seguidorpro.mod.compat;
/*     */ 
/*     */ import com.google.common.collect.Multimap;
/*     */ import com.seguidorpro.mod.entity.EntitySeguidor;
/*     */ import java.lang.reflect.Method;
/*     */ import java.util.Collection;
/*     */ import java.util.UUID;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.SharedMonsterAttributes;
/*     */ import net.minecraft.entity.ai.attributes.AttributeModifier;
/*     */ import net.minecraft.entity.ai.attributes.IAttributeInstance;
/*     */ import net.minecraft.init.MobEffects;
/*     */ import net.minecraft.inventory.EntityEquipmentSlot;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.potion.PotionEffect;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraftforge.fml.common.Loader;
/*     */ 
/*     */ public class BaublesScanner {
/*  21 */   private static final UUID BAUBLE_HP_UUID = UUID.fromString("a1b2c3d4-1111-2222-3333-444455556601");
/*  22 */   private static final UUID BAUBLE_DMG_UUID = UUID.fromString("a1b2c3d4-1111-2222-3333-444455556602");
/*  23 */   private static final UUID BAUBLE_ARMOR_UUID = UUID.fromString("a1b2c3d4-1111-2222-3333-444455556603");
/*  24 */   private static final UUID BAUBLE_SPEED_UUID = UUID.fromString("a1b2c3d4-1111-2222-3333-444455556604");
/*     */   
/*     */   public static boolean isBaublesLoaded() {
/*  27 */     return Loader.isModLoaded("baubles");
/*     */   }
/*     */   
/*     */   public static void actualizarEfectosBaubles(EntitySeguidor seguidor) {
/*  31 */     if (!isBaublesLoaded())
/*     */       return; 
/*  33 */     double bonusVida = 0.0D;
/*  34 */     double bonusDano = 0.0D;
/*  35 */     double bonusArmadura = 0.0D;
/*  36 */     double bonusVelocidad = 0.0D;
/*     */     
/*  38 */     for (int i = 0; i < seguidor.baublesInv.func_70302_i_(); i++) {
/*  39 */       ItemStack stack = seguidor.baublesInv.func_70301_a(i);
/*  40 */       if (!stack.func_190926_b()) {
/*     */         
/*     */         try {
/*  43 */           for (Class<?> iface : stack.func_77973_b().getClass().getInterfaces()) {
/*  44 */             if (iface.getName().equals("baubles.api.IBauble")) {
/*  45 */               Method onWornTick = iface.getMethod("onWornTick", new Class[] { ItemStack.class, EntityLivingBase.class });
/*  46 */               onWornTick.invoke(stack.func_77973_b(), new Object[] { stack, seguidor });
/*     */             } 
/*     */           } 
/*  49 */         } catch (Exception exception) {}
/*     */         
/*  51 */         for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
/*  52 */           Multimap<String, AttributeModifier> map = stack.func_111283_C(slot);
/*  53 */           bonusVida += sumarAtributo(map, SharedMonsterAttributes.field_111267_a.func_111108_a());
/*  54 */           bonusDano += sumarAtributo(map, SharedMonsterAttributes.field_111264_e.func_111108_a());
/*  55 */           bonusArmadura += sumarAtributo(map, SharedMonsterAttributes.field_188791_g.func_111108_a());
/*  56 */           bonusVelocidad += sumarAtributo(map, SharedMonsterAttributes.field_111263_d.func_111108_a());
/*     */         } 
/*     */         
/*  59 */         ResourceLocation reg = stack.func_77973_b().getRegistryName();
/*  60 */         String idName = (reg != null) ? reg.func_110623_a().toLowerCase() : "";
/*  61 */         NBTTagCompound tag = stack.func_77978_p();
/*  62 */         String nbtStr = (tag != null) ? tag.toString().toLowerCase() : "";
/*     */         
/*  64 */         if (idName.contains("ring_speed") || idName.contains("speed") || idName.contains("agility") || idName.contains("cloud") || nbtStr.contains("speed")) {
/*  65 */           seguidor.func_70690_d(new PotionEffect(MobEffects.field_76424_c, 40, 0, true, false));
/*     */         }
/*  67 */         if (idName.contains("strength") || idName.contains("power") || idName.contains("wrath") || idName.contains("titan") || nbtStr.contains("strength")) {
/*  68 */           seguidor.func_70690_d(new PotionEffect(MobEffects.field_76420_g, 40, 0, true, false));
/*     */         }
/*  70 */         if (idName.contains("regen") || idName.contains("heart") || idName.contains("vitality") || idName.contains("life") || nbtStr.contains("regeneration")) {
/*  71 */           seguidor.func_70690_d(new PotionEffect(MobEffects.field_76428_l, 40, 0, true, false));
/*     */         }
/*  73 */         if (idName.contains("shield") || idName.contains("obsidian") || idName.contains("ankh") || idName.contains("resistance") || idName.contains("cobalt")) {
/*  74 */           seguidor.func_70690_d(new PotionEffect(MobEffects.field_76429_m, 40, 0, true, false));
/*     */         }
/*  76 */         if (idName.contains("fire") || idName.contains("magma") || idName.contains("lava") || idName.contains("dragon")) {
/*  77 */           seguidor.func_70690_d(new PotionEffect(MobEffects.field_76426_n, 40, 0, true, false));
/*     */         }
/*  79 */         if (idName.contains("jump") || idName.contains("balloon") || idName.contains("feather")) {
/*  80 */           seguidor.func_70690_d(new PotionEffect(MobEffects.field_76430_j, 40, 1, true, false));
/*     */         }
/*  82 */         if (idName.contains("night") || idName.contains("sunglasses") || idName.contains("goggles")) {
/*  83 */           seguidor.func_70690_d(new PotionEffect(MobEffects.field_76439_r, 220, 0, true, false));
/*     */         }
/*  85 */         if (idName.contains("water") || idName.contains("neptune") || idName.contains("gill")) {
/*  86 */           seguidor.func_70690_d(new PotionEffect(MobEffects.field_76427_o, 40, 0, true, false));
/*     */         }
/*  88 */         if (idName.contains("haste") || idName.contains("miner") || idName.contains("dig")) {
/*  89 */           seguidor.func_70690_d(new PotionEffect(MobEffects.field_76422_e, 40, 1, true, false));
/*     */         }
/*  91 */         if (idName.contains("health") || idName.contains("heart") || idName.contains("vitality")) {
/*  92 */           bonusVida += 4.0D;
/*     */         }
/*  94 */         if (idName.contains("shield") || idName.contains("ankh") || idName.contains("cobalt")) {
/*  95 */           bonusArmadura += 4.0D;
/*     */         }
/*     */       } 
/*     */     } 
/*  99 */     aplicarModificador(seguidor.func_110148_a(SharedMonsterAttributes.field_111267_a), BAUBLE_HP_UUID, "BaubleHP", bonusVida);
/* 100 */     aplicarModificador(seguidor.func_110148_a(SharedMonsterAttributes.field_111264_e), BAUBLE_DMG_UUID, "BaubleDmg", bonusDano);
/* 101 */     aplicarModificador(seguidor.func_110148_a(SharedMonsterAttributes.field_188791_g), BAUBLE_ARMOR_UUID, "BaubleArmor", bonusArmadura);
/* 102 */     aplicarModificador(seguidor.func_110148_a(SharedMonsterAttributes.field_111263_d), BAUBLE_SPEED_UUID, "BaubleSpeed", bonusVelocidad);
/*     */   }
/*     */   
/*     */   private static double sumarAtributo(Multimap<String, AttributeModifier> map, String attrName) {
/* 106 */     double total = 0.0D;
/* 107 */     Collection<AttributeModifier> mods = map.get(attrName);
/* 108 */     if (mods != null) {
/* 109 */       for (AttributeModifier mod : mods) {
/* 110 */         if (mod.func_111169_c() == 0) {
/* 111 */           total += mod.func_111164_d();
/*     */         }
/*     */       } 
/*     */     }
/* 115 */     return total;
/*     */   }
/*     */   
/*     */   private static void aplicarModificador(IAttributeInstance attr, UUID uuid, String name, double amount) {
/* 119 */     if (attr == null)
/* 120 */       return;  AttributeModifier existing = attr.func_111127_a(uuid);
/* 121 */     if (existing != null) {
/* 122 */       if (existing.func_111164_d() == amount)
/* 123 */         return;  attr.func_188479_b(uuid);
/*     */     } 
/* 125 */     if (amount > 0.0D)
/* 126 */       attr.func_111121_a(new AttributeModifier(uuid, name, amount, 0)); 
/*     */   }
/*     */ }


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\compat\BaublesScanner.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */