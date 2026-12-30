/*     */ package com.seguidorpro.mod.entity;
/*     */ import com.google.common.base.Optional;
/*     */ import com.seguidorpro.mod.compat.EquipmentScanner;
/*     */ import com.seguidorpro.mod.compat.LangHelper;
/*     */ import com.seguidorpro.mod.compat.ModBlockScanner;
/*     */ import java.util.List;
/*     */ import java.util.Queue;
/*     */ import java.util.Set;
/*     */ import java.util.UUID;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.entity.EntityCreature;
/*     */ import net.minecraft.entity.EntityLiving;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.SharedMonsterAttributes;
/*     */ import net.minecraft.entity.ai.EntityAIBase;
/*     */ import net.minecraft.entity.item.EntityItem;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.entity.projectile.EntityArrow;
/*     */ import net.minecraft.entity.projectile.EntityTippedArrow;
/*     */ import net.minecraft.inventory.EntityEquipmentSlot;
/*     */ import net.minecraft.inventory.InventoryBasic;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.nbt.NBTTagList;
/*     */ import net.minecraft.network.datasync.DataParameter;
/*     */ import net.minecraft.network.datasync.DataSerializers;
/*     */ import net.minecraft.network.datasync.EntityDataManager;
/*     */ import net.minecraft.util.DamageSource;
/*     */ import net.minecraft.util.EnumHand;
/*     */ import net.minecraft.util.math.BlockPos;
/*     */ import net.minecraft.util.math.Vec3d;
/*     */ 
/*     */ public class EntitySeguidor extends EntityCreature {
/*  35 */   private static final DataParameter<Boolean> CONTRATADO = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187198_h);
/*  36 */   private static final DataParameter<Integer> MODO = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187192_b);
/*  37 */   private static final DataParameter<Boolean> MODELO_SLIM = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187198_h);
/*  38 */   private static final DataParameter<Optional<UUID>> DUENO_UUID = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187203_m);
/*  39 */   private static final DataParameter<Integer> NIVEL_XP = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187192_b);
/*  40 */   private static final DataParameter<Boolean> RECUPERANDO = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187198_h);
/*  41 */   private static final DataParameter<Boolean> AGACHADO = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187198_h);
/*  42 */   private static final DataParameter<Boolean> DURMIENDO = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187198_h);
/*  43 */   private static final DataParameter<Optional<BlockPos>> CAMA_SYNC = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187201_k);
/*  44 */   private static final DataParameter<Boolean> BLOQUEANDO = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187198_h);
/*  45 */   private static final DataParameter<Boolean> TENSANDO_ARCO = EntityDataManager.func_187226_a(EntitySeguidor.class, DataSerializers.field_187198_h);
/*     */   
/*  47 */   public final InventoryBasic mochila = new InventoryBasic("Mochila", false, 36);
/*  48 */   public final InventoryBasic equipo = new InventoryBasic("Equipo", false, 6);
/*  49 */   public final InventoryBasic baublesInv = new InventoryBasic("Baubles", false, 7); private BlockPos puntoBase; private BlockPos camaHogar;
/*     */   private BlockPos objetivoBloque;
/*     */   private BlockPos bloqueEscape;
/*  52 */   private int xpAcumulada = 0, cooldownTrabajo = 0, progresoPicado = 0, ticksEscape = 0;
/*  53 */   private int ticksComiendo = 0; private int slotComidaActual = -1;
/*  54 */   private ItemStack itemManoRespaldo = ItemStack.field_190927_a; private boolean yendoADormirPorCuracion = false;
/*     */   private boolean yendoADormirPorDueno = false;
/*  56 */   private int ticksBloqueo = 0, cooldownEsquive = 0, direccionStrafe = 1;
/*  57 */   private int ticksTensandoArco = 0; private int cooldownDisparo = 0; private int cooldownDarComida = 0;
/*     */   private boolean avisoMochilaUsada = false, avisoTodoLleno = false;
/*     */   
/*     */   public EntitySeguidor(World worldIn) {
/*  61 */     super(worldIn);
/*  62 */     func_70105_a(0.6F, 1.8F);
/*  63 */     func_184644_a(PathNodeType.LAVA, -1.0F);
/*  64 */     func_184644_a(PathNodeType.DANGER_FIRE, -1.0F);
/*  65 */     this.equipo.func_70299_a(4, new ItemStack(Items.field_151040_l));
/*  66 */     sincronizarEquipoVisible();
/*  67 */     func_96094_a("Seguidor");
/*  68 */     func_174805_g(true);
/*     */   }
/*     */   
/*     */   public void sincronizarEquipoVisible() {
/*  72 */     func_184201_a(EntityEquipmentSlot.HEAD, this.equipo.func_70301_a(0));
/*  73 */     func_184201_a(EntityEquipmentSlot.CHEST, this.equipo.func_70301_a(1));
/*  74 */     func_184201_a(EntityEquipmentSlot.LEGS, this.equipo.func_70301_a(2));
/*  75 */     func_184201_a(EntityEquipmentSlot.FEET, this.equipo.func_70301_a(3));
/*  76 */     if (this.ticksComiendo <= 0) func_184201_a(EntityEquipmentSlot.MAINHAND, this.equipo.func_70301_a(4)); 
/*  77 */     func_184201_a(EntityEquipmentSlot.OFFHAND, this.equipo.func_70301_a(5));
/*     */   }
/*     */ 
/*     */   
/*     */   protected void func_110147_ax() {
/*  82 */     super.func_110147_ax();
/*  83 */     func_110148_a(SharedMonsterAttributes.field_111267_a).func_111128_a(20.0D);
/*  84 */     func_110148_a(SharedMonsterAttributes.field_111263_d).func_111128_a(0.32D);
/*  85 */     func_110140_aT().func_111150_b(SharedMonsterAttributes.field_111264_e).func_111128_a(3.0D);
/*     */   }
/*     */ 
/*     */   
/*     */   protected void func_70088_a() {
/*  90 */     super.func_70088_a();
/*  91 */     this.field_70180_af.func_187214_a(CONTRATADO, Boolean.valueOf(false));
/*  92 */     this.field_70180_af.func_187214_a(MODO, Integer.valueOf(0));
/*  93 */     this.field_70180_af.func_187214_a(MODELO_SLIM, Boolean.valueOf(false));
/*  94 */     this.field_70180_af.func_187214_a(DUENO_UUID, Optional.absent());
/*  95 */     this.field_70180_af.func_187214_a(NIVEL_XP, Integer.valueOf(1));
/*  96 */     this.field_70180_af.func_187214_a(RECUPERANDO, Boolean.valueOf(false));
/*  97 */     this.field_70180_af.func_187214_a(AGACHADO, Boolean.valueOf(false));
/*  98 */     this.field_70180_af.func_187214_a(DURMIENDO, Boolean.valueOf(false));
/*  99 */     this.field_70180_af.func_187214_a(CAMA_SYNC, Optional.absent());
/* 100 */     this.field_70180_af.func_187214_a(BLOQUEANDO, Boolean.valueOf(false));
/* 101 */     this.field_70180_af.func_187214_a(TENSANDO_ARCO, Boolean.valueOf(false));
/*     */   }
/*     */ 
/*     */   
/*     */   protected void func_184651_r() {
/* 106 */     this.field_70714_bg.func_75776_a(1, (EntityAIBase)new EntityAISwimming((EntityLiving)this));
/* 107 */     this.field_70714_bg.func_75776_a(2, (EntityAIBase)new EntityAIAttackMelee(this, 1.2D, false)
/*     */         {
/*     */           public boolean func_75250_a() {
/* 110 */             if (EntitySeguidor.this.estaTensandoArco() || EntitySeguidor.this.equipo.func_70301_a(4).func_77973_b() instanceof net.minecraft.item.ItemBow) return false; 
/* 111 */             return super.func_75250_a();
/*     */           }
/*     */         });
/* 114 */     this.field_70714_bg.func_75776_a(3, (EntityAIBase)new EntityAIWanderAvoidWater(this, 0.8D)
/*     */         {
/*     */           public boolean func_75250_a() {
/* 117 */             if (EntitySeguidor.this.getModo() == 1 || EntitySeguidor.this.estaRecuperando() || EntitySeguidor.this.estaDurmiendo() || EntitySeguidor.this.yendoADormirPorCuracion || EntitySeguidor.this.yendoADormirPorDueno) return false; 
/* 118 */             return super.func_75250_a();
/*     */           }
/*     */         });
/* 121 */     this.field_70714_bg.func_75776_a(4, (EntityAIBase)new EntityAIWatchClosest((EntityLiving)this, EntityPlayer.class, 8.0F));
/* 122 */     this.field_70715_bh.func_75776_a(1, (EntityAIBase)new EntityAINearestAttackableTarget<EntityLiving>(this, EntityLiving.class, true)
/*     */         {
/*     */           protected boolean func_75296_a(EntityLivingBase target, boolean includeInvincibles) {
/* 125 */             if (target == null || EntitySeguidor.this.estaRecuperando() || EntitySeguidor.this.getModo() == 1 || EntitySeguidor.this.estaDurmiendo()) return false; 
/* 126 */             if (!(target instanceof net.minecraft.entity.monster.IMob) || target instanceof EntityPlayer || target instanceof EntitySeguidor) return false; 
/* 127 */             return super.func_75296_a(target, includeInvincibles);
/*     */           }
/*     */         });
/*     */   }
/*     */   
/* 132 */   public boolean estaTensandoArco() { return ((Boolean)this.field_70180_af.func_187225_a(TENSANDO_ARCO)).booleanValue(); }
/* 133 */   private void setTensandoArco(boolean val) { this.field_70180_af.func_187227_b(TENSANDO_ARCO, Boolean.valueOf(val)); } public boolean tieneEscudoEquipado() {
/* 134 */     return (this.equipo.func_70301_a(5).func_77973_b() instanceof net.minecraft.item.ItemShield || this.equipo.func_70301_a(4).func_77973_b() instanceof net.minecraft.item.ItemShield);
/*     */   } private ItemStack getEscudoEquipado() {
/* 136 */     if (this.equipo.func_70301_a(5).func_77973_b() instanceof net.minecraft.item.ItemShield) return this.equipo.func_70301_a(5); 
/* 137 */     if (this.equipo.func_70301_a(4).func_77973_b() instanceof net.minecraft.item.ItemShield) return this.equipo.func_70301_a(4); 
/* 138 */     return ItemStack.field_190927_a;
/*     */   }
/* 140 */   public boolean estaBloqueando() { return ((Boolean)this.field_70180_af.func_187225_a(BLOQUEANDO)).booleanValue(); } private void setBloqueando(boolean val) {
/* 141 */     this.field_70180_af.func_187227_b(BLOQUEANDO, Boolean.valueOf(val));
/*     */   }
/*     */   public boolean func_70093_af() {
/* 144 */     return (!estaDurmiendo() && ((Boolean)this.field_70180_af.func_187225_a(AGACHADO)).booleanValue());
/*     */   }
/* 146 */   public void func_70095_a(boolean sneaking) { super.func_70095_a(sneaking); this.field_70180_af.func_187227_b(AGACHADO, Boolean.valueOf(sneaking)); }
/* 147 */   public boolean estaDurmiendo() { return ((Boolean)this.field_70180_af.func_187225_a(DURMIENDO)).booleanValue(); } public BlockPos getCamaActual() {
/* 148 */     return (BlockPos)((Optional)this.field_70180_af.func_187225_a(CAMA_SYNC)).orNull();
/*     */   }
/*     */   private void setDurmiendo(boolean durmiendo, BlockPos cama) {
/* 151 */     this.field_70180_af.func_187227_b(DURMIENDO, Boolean.valueOf(durmiendo));
/* 152 */     if (durmiendo && cama != null) {
/* 153 */       this.field_70180_af.func_187227_b(CAMA_SYNC, Optional.of(cama));
/* 154 */       func_70105_a(0.2F, 0.2F);
/* 155 */       func_70634_a(cama.func_177958_n() + 0.5D, cama.func_177956_o() + 0.6875D, cama.func_177952_p() + 0.5D);
/*     */     } else {
/* 157 */       func_70105_a(0.6F, 1.8F);
/* 158 */       if (cama != null) func_70634_a(cama.func_177958_n() + 0.5D, cama.func_177956_o() + 1.0D, cama.func_177952_p() + 0.5D);
/*     */     
/*     */     } 
/*     */   }
/*     */   
/*     */   public boolean func_70652_k(Entity entityIn) {
/* 164 */     if (estaRecuperando() || estaDurmiendo() || estaTensandoArco()) return false; 
/* 165 */     EquipmentScanner.equiparMejorCombate(this);
/* 166 */     setBloqueando(false);
/* 167 */     func_184609_a(EnumHand.MAIN_HAND);
/* 168 */     float dmg = (float)func_110148_a(SharedMonsterAttributes.field_111264_e).func_111126_e();
/* 169 */     boolean golpeo = entityIn.func_70097_a(DamageSource.func_76358_a((EntityLivingBase)this), dmg);
/* 170 */     if (golpeo && tieneEscudoEquipado()) {
/* 171 */       this.ticksBloqueo = 22;
/* 172 */       setBloqueando(true);
/* 173 */       ejecutarPasoEsquive(entityIn);
/*     */     } 
/* 175 */     return golpeo;
/*     */   }
/*     */   
/*     */   private void ejecutarPasoEsquive(Entity objetivo) {
/* 179 */     if (objetivo == null || this.cooldownEsquive > 0)
/* 180 */       return;  double dx = this.field_70165_t - objetivo.field_70165_t, dz = this.field_70161_v - objetivo.field_70161_v;
/* 181 */     double dist = Math.sqrt(dx * dx + dz * dz);
/* 182 */     if (dist > 0.01D) {
/* 183 */       this.field_70159_w += -dz / dist * this.direccionStrafe * 0.42D + dx / dist * 0.25D;
/* 184 */       this.field_70179_y += dx / dist * this.direccionStrafe * 0.42D + dz / dist * 0.25D;
/* 185 */       this.field_70133_I = true;
/* 186 */       this.direccionStrafe = -this.direccionStrafe;
/* 187 */       this.cooldownEsquive = 18;
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void func_70624_b(EntityLivingBase entitylivingbaseIn) {
/* 193 */     if (estaRecuperando() || getModo() == 1 || estaDurmiendo() || entitylivingbaseIn instanceof EntityPlayer || entitylivingbaseIn instanceof EntitySeguidor)
/* 194 */       return;  super.func_70624_b(entitylivingbaseIn);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean func_70097_a(DamageSource source, float amount) {
/* 199 */     if (estaRecuperando()) return false; 
/* 200 */     if (source.func_76346_g() instanceof EntityPlayer && esDueno((EntityPlayer)source.func_76346_g())) return false; 
/* 201 */     if (estaDurmiendo()) {
/* 202 */       setDurmiendo(false, getCamaActual());
/* 203 */       this.yendoADormirPorCuracion = false;
/* 204 */       this.yendoADormirPorDueno = false;
/*     */     } 
/*     */     
/* 207 */     if (tieneEscudoEquipado() && !source.func_76363_c() && amount > 0.0F) {
/* 208 */       Entity atacante = source.func_76346_g();
/* 209 */       boolean puedeBloquear = true;
/* 210 */       if (atacante != null) {
/* 211 */         Vec3d mirada = func_70676_i(1.0F);
/* 212 */         Vec3d dir = (new Vec3d(atacante.field_70165_t - this.field_70165_t, 0.0D, atacante.field_70161_v - this.field_70161_v)).func_72432_b();
/* 213 */         if (mirada.field_72450_a * dir.field_72450_a + mirada.field_72449_c * dir.field_72449_c < -0.3D && !estaBloqueando() && this.field_70146_Z.nextFloat() > 0.35F) puedeBloquear = false; 
/*     */       } 
/* 215 */       if (puedeBloquear) {
/* 216 */         setBloqueando(true);
/* 217 */         this.ticksBloqueo = 25;
/* 218 */         this.field_70170_p.func_184148_a(null, this.field_70165_t, this.field_70163_u, this.field_70161_v, SoundEvents.field_187767_eL, SoundCategory.NEUTRAL, 1.0F, 0.9F);
/* 219 */         ItemStack escudo = getEscudoEquipado();
/* 220 */         if (!escudo.func_190926_b()) escudo.func_77972_a(Math.max(1, (int)amount), (EntityLivingBase)this); 
/* 221 */         if (atacante instanceof EntityLivingBase) {
/* 222 */           ((EntityLivingBase)atacante).func_70653_a((Entity)this, 0.45F, this.field_70165_t - atacante.field_70165_t, this.field_70161_v - atacante.field_70161_v);
/* 223 */           ejecutarPasoEsquive(atacante);
/* 224 */         } else if (source.func_76364_f() instanceof EntityArrow) {
/* 225 */           source.func_76364_f().func_70106_y();
/*     */         } 
/* 227 */         return false;
/*     */       } 
/*     */     } 
/*     */     
/* 231 */     if (func_110143_aJ() - amount <= 1.0F) {
/* 232 */       func_70606_j(1.0F);
/* 233 */       this.field_70180_af.func_187227_b(RECUPERANDO, Boolean.valueOf(true));
/* 234 */       func_70624_b((EntityLivingBase)null);
/* 235 */       func_70661_as().func_75499_g();
/* 236 */       setBloqueando(false);
/* 237 */       setTensandoArco(false);
/* 238 */       LangHelper.send(getDueno(), "low_hp", new Object[] { func_95999_t() });
/* 239 */       return false;
/*     */     } 
/* 241 */     return super.func_70097_a(source, amount);
/*     */   }
/*     */ 
/*     */   
/*     */   public void func_70606_j(float health) {
/* 246 */     if (health <= 1.0F && isContratado()) {
/* 247 */       super.func_70606_j(1.0F);
/* 248 */       if (this.field_70180_af != null) this.field_70180_af.func_187227_b(RECUPERANDO, Boolean.valueOf(true)); 
/*     */       return;
/*     */     } 
/* 251 */     super.func_70606_j(health);
/*     */   }
/*     */ 
/*     */   
/*     */   public void func_70645_a(DamageSource cause) {
/* 256 */     func_70606_j(1.0F);
/* 257 */     this.field_70729_aU = false;
/* 258 */     this.field_70725_aQ = 0;
/* 259 */     this.field_70180_af.func_187227_b(RECUPERANDO, Boolean.valueOf(true));
/*     */   }
/*     */ 
/*     */   
/*     */   public void func_70636_d() {
/* 264 */     super.func_70636_d();
/* 265 */     if (this.field_70170_p.field_72995_K)
/*     */       return; 
/* 267 */     sincronizarEquipoVisible();
/* 268 */     BaublesScanner.actualizarEfectosBaubles(this);
/*     */     
/* 270 */     if (this.cooldownEsquive > 0) this.cooldownEsquive--; 
/* 271 */     if (this.cooldownDarComida > 0) this.cooldownDarComida--; 
/* 272 */     if (this.cooldownDisparo > 0) this.cooldownDisparo--; 
/* 273 */     if (this.ticksBloqueo > 0) {
/* 274 */       this.ticksBloqueo--;
/* 275 */       if (this.ticksBloqueo == 0 && func_70638_az() == null) setBloqueando(false);
/*     */     
/*     */     } 
/* 278 */     if (this.field_70173_aa % 20 == 0) EquipmentScanner.equiparMejorArmadura(this);
/*     */     
/* 280 */     if (estaRecuperando()) {
/* 281 */       func_70624_b((EntityLivingBase)null);
/* 282 */       func_70661_as().func_75499_g();
/* 283 */       this.field_70159_w = 0.0D;
/* 284 */       this.field_70179_y = 0.0D;
/* 285 */       setTensandoArco(false);
/* 286 */       if (this.field_70173_aa % 20 == 0) {
/* 287 */         float nuevaVida = Math.min(func_110138_aP(), func_110143_aJ() + Math.max(1.0F, func_110138_aP() * 0.05F));
/* 288 */         super.func_70606_j(nuevaVida);
/* 289 */         if (nuevaVida >= func_110138_aP()) {
/* 290 */           this.field_70180_af.func_187227_b(RECUPERANDO, Boolean.valueOf(false));
/* 291 */           LangHelper.send(getDueno(), "full_hp", new Object[] { func_95999_t() });
/*     */         } 
/*     */       } 
/*     */       
/*     */       return;
/*     */     } 
/* 297 */     gestionarCombateDistanciaOCuerpo();
/* 298 */     procesarComidaYDescanso();
/* 299 */     if (this.field_70173_aa % 80 == 0) organizarInventarioAutomaticamente();
/*     */     
/* 301 */     UUID duenoId = getDuenoUUID();
/* 302 */     EntityPlayer dueno = (isContratado() && duenoId != null) ? this.field_70170_p.func_152378_a(duenoId) : null;
/*     */     
/* 304 */     if (!estaDurmiendo()) recogerObjetosYOrbesCercanos(dueno);
/*     */     
/* 306 */     if (isContratado() && duenoId != null) {
/* 307 */       int modo = getModo();
/* 308 */       if (this.field_70173_aa % 20 == 0 && !estaDurmiendo()) {
/* 309 */         MascotaScanner.revisarMascotas(this);
/* 310 */         alimentarDuenoSiTieneHambre(dueno);
/* 311 */         WolfCompanionScanner.gestionarLobos(this, dueno, (modo == 1));
/*     */       } 
/*     */       
/* 314 */       if (dueno != null && dueno.func_70608_bn()) {
/* 315 */         this.yendoADormirPorDueno = true;
/* 316 */       } else if (this.yendoADormirPorDueno) {
/* 317 */         this.yendoADormirPorDueno = false;
/* 318 */         if (estaDurmiendo() && !this.yendoADormirPorCuracion) setDurmiendo(false, getCamaActual());
/*     */       
/*     */       } 
/* 321 */       if (this.yendoADormirPorDueno || this.yendoADormirPorCuracion) {
/* 322 */         gestionarSueno(dueno); return;
/*     */       } 
/* 324 */       if (estaDurmiendo()) {
/* 325 */         setDurmiendo(false, getCamaActual());
/*     */       }
/*     */       
/* 328 */       func_70095_a((dueno != null && dueno.func_70093_af()));
/*     */       
/* 330 */       if (modo == 0 && dueno != null) {
/* 331 */         seguirConEscape(dueno);
/* 332 */       } else if (modo == 1) {
/* 333 */         func_70624_b((EntityLivingBase)null);
/* 334 */         func_70661_as().func_75499_g();
/* 335 */         this.field_70159_w = 0.0D;
/* 336 */         this.field_70179_y = 0.0D;
/* 337 */         setTensandoArco(false);
/* 338 */         if (this.puntoBase != null && func_174818_b(this.puntoBase) > 1.5D) {
/* 339 */           func_70634_a(this.puntoBase.func_177958_n() + 0.5D, this.puntoBase.func_177956_o(), this.puntoBase.func_177952_p() + 0.5D);
/*     */         }
/* 341 */       } else if (modo == 2 && this.puntoBase != null && func_70638_az() == null) {
/* 342 */         if (func_174818_b(this.puntoBase) > 144.0D) func_70661_as().func_75492_a(this.puntoBase.func_177958_n(), this.puntoBase.func_177956_o(), this.puntoBase.func_177952_p(), 1.0D); 
/* 343 */       } else if (modo == 3 && this.camaHogar != null && func_70638_az() == null) {
/* 344 */         if (func_174818_b(this.camaHogar) > 4.0D) func_70661_as().func_75492_a(this.camaHogar.func_177958_n() + 0.5D, this.camaHogar.func_177956_o(), this.camaHogar.func_177952_p() + 0.5D, 1.0D); 
/* 345 */       } else if (modo == 4) {
/* 346 */         ejecutarMineria();
/* 347 */       } else if (modo == 5) {
/* 348 */         ejecutarTala();
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   private void seguirConEscape(EntityPlayer dueno) {
/* 354 */     double dist = func_70068_e((Entity)dueno);
/* 355 */     if (dist > 625.0D) {
/* 356 */       this.bloqueEscape = null;
/* 357 */       this.ticksEscape = 0;
/* 358 */       func_70634_a(dueno.field_70165_t, dueno.field_70163_u, dueno.field_70161_v);
/*     */       return;
/*     */     } 
/* 361 */     if (dist <= 16.0D) {
/* 362 */       this.bloqueEscape = null;
/* 363 */       this.ticksEscape = 0;
/*     */       return;
/*     */     } 
/* 366 */     if (func_70638_az() != null)
/*     */       return; 
/* 368 */     if (this.bloqueEscape != null) {
/* 369 */       if (this.field_70170_p.func_175623_d(this.bloqueEscape) || func_174818_b(this.bloqueEscape) > 25.0D) {
/* 370 */         this.bloqueEscape = null;
/* 371 */         this.ticksEscape = 0;
/*     */       } else {
/* 373 */         this.ticksEscape++;
/* 374 */         if (EscapeMiningHelper.picarBloqueEncierro(this, this.bloqueEscape, this.ticksEscape)) {
/* 375 */           this.bloqueEscape = null;
/* 376 */           this.ticksEscape = 0;
/*     */         } 
/*     */         
/*     */         return;
/*     */       } 
/*     */     }
/* 382 */     boolean moviendo = func_70661_as().func_75497_a((Entity)dueno, dueno.func_70093_af() ? 0.8D : 1.25D);
/* 383 */     if (!moviendo || this.field_70173_aa % 20 == 0) {
/* 384 */       BlockPos enc = EscapeMiningHelper.buscarBloqueEncierro(this, dueno);
/* 385 */       if (enc != null) {
/* 386 */         this.bloqueEscape = enc;
/* 387 */         this.ticksEscape = 0;
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   private void gestionarCombateDistanciaOCuerpo() {
/* 393 */     EntityLivingBase objetivo = func_70638_az();
/* 394 */     if (objetivo == null || !objetivo.func_70089_S() || getModo() == 1 || this.ticksComiendo > 0) {
/* 395 */       setTensandoArco(false);
/* 396 */       this.ticksTensandoArco = 0;
/*     */       
/*     */       return;
/*     */     } 
/* 400 */     double distSq = func_70068_e((Entity)objetivo);
/* 401 */     double diffY = objetivo.field_70163_u - this.field_70163_u;
/* 402 */     boolean estaLejosOVolando = (distSq > 36.0D || diffY > 2.2D || (!objetivo.field_70122_E && objetivo.field_70143_R == 0.0F && diffY > 1.2D));
/*     */     
/* 404 */     if (estaLejosOVolando && func_70685_l((Entity)objetivo) && EquipmentScanner.equiparMejorArco(this)) {
/* 405 */       func_70661_as().func_75499_g();
/* 406 */       func_70671_ap().func_75651_a((Entity)objetivo, 30.0F, 30.0F);
/* 407 */       setBloqueando(false);
/* 408 */       setTensandoArco(true);
/* 409 */       if (this.cooldownDisparo <= 0) {
/* 410 */         this.ticksTensandoArco++;
/* 411 */         if (this.ticksTensandoArco >= 20) {
/* 412 */           dispararFlecha(objetivo);
/* 413 */           this.ticksTensandoArco = 0;
/* 414 */           this.cooldownDisparo = 12;
/* 415 */           setTensandoArco(false);
/*     */         } 
/*     */       } 
/*     */     } else {
/* 419 */       setTensandoArco(false);
/* 420 */       this.ticksTensandoArco = 0;
/* 421 */       EquipmentScanner.equiparMejorCombate(this);
/* 422 */       if (tieneEscudoEquipado()) {
/* 423 */         List<EntityArrow> flechas = this.field_70170_p.func_72872_a(EntityArrow.class, func_174813_aQ().func_186662_g(5.0D));
/* 424 */         boolean flechaCerca = false;
/* 425 */         for (EntityArrow f : flechas) {
/* 426 */           if (f.field_70159_w * f.field_70159_w + f.field_70181_x * f.field_70181_x + f.field_70179_y * f.field_70179_y > 0.05D && f.field_70250_c != this) { flechaCerca = true; break; }
/*     */         
/* 428 */         }  if (flechaCerca || (distSq < 12.0D && this.field_70737_aN > 0)) {
/* 429 */           setBloqueando(true);
/* 430 */           this.ticksBloqueo = 15;
/* 431 */           if (this.cooldownEsquive == 0 && distSq < 9.0D) ejecutarPasoEsquive((Entity)objetivo); 
/* 432 */         } else if (this.ticksBloqueo <= 0) {
/* 433 */           setBloqueando(false);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   private void dispararFlecha(EntityLivingBase objetivo) {
/* 440 */     ItemStack arco = this.equipo.func_70301_a(4);
/* 441 */     if (!(arco.func_77973_b() instanceof net.minecraft.item.ItemBow))
/* 442 */       return;  boolean inf = (EnchantmentHelper.func_77506_a(Enchantments.field_185312_x, arco) > 0);
/* 443 */     ItemStack fl = inf ? new ItemStack(Items.field_151032_g) : EquipmentScanner.consumirFlecha(this);
/* 444 */     if (fl.func_190926_b())
/*     */       return; 
/* 446 */     EntityTippedArrow entityTippedArrow = new EntityTippedArrow(this.field_70170_p, (EntityLivingBase)this);
/* 447 */     double dx = objetivo.field_70165_t - this.field_70165_t, dy = (objetivo.func_174813_aQ()).field_72338_b + (objetivo.field_70131_O / 3.0F) - ((EntityArrow)entityTippedArrow).field_70163_u, dz = objetivo.field_70161_v - this.field_70161_v;
/* 448 */     entityTippedArrow.func_70186_c(dx, dy + MathHelper.func_76133_a(dx * dx + dz * dz) * 0.2D, dz, 1.6F, 4.0F);
/* 449 */     int pw = EnchantmentHelper.func_77506_a(Enchantments.field_185309_u, arco);
/* 450 */     if (pw > 0) entityTippedArrow.func_70239_b(entityTippedArrow.func_70242_d() + pw * 0.5D + 0.5D); 
/* 451 */     int pn = EnchantmentHelper.func_77506_a(Enchantments.field_185310_v, arco);
/* 452 */     if (pn > 0) entityTippedArrow.func_70240_a(pn); 
/* 453 */     if (EnchantmentHelper.func_77506_a(Enchantments.field_185311_w, arco) > 0) entityTippedArrow.func_70015_d(100); 
/* 454 */     if (inf) ((EntityArrow)entityTippedArrow).field_70251_a = EntityArrow.PickupStatus.CREATIVE_ONLY; 
/* 455 */     arco.func_77972_a(1, (EntityLivingBase)this);
/* 456 */     func_184185_a(SoundEvents.field_187866_fi, 1.0F, 1.0F / (func_70681_au().nextFloat() * 0.4F + 0.8F));
/* 457 */     this.field_70170_p.func_72838_d((Entity)entityTippedArrow);
/*     */   }
/*     */   
/*     */   private void recogerObjetosYOrbesCercanos(EntityPlayer dueno) {
/* 461 */     AxisAlignedBB pickBox = func_174813_aQ().func_186662_g(3.0D);
/* 462 */     for (EntityXPOrb orb : this.field_70170_p.func_72872_a(EntityXPOrb.class, pickBox)) {
/* 463 */       if (!orb.field_70128_L) { ganarXP(orb.func_70526_d()); orb.func_70106_y(); }
/*     */     
/* 465 */     }  for (EntityItem it : this.field_70170_p.func_72872_a(EntityItem.class, pickBox)) {
/* 466 */       if (!it.field_70128_L && !it.func_174874_s()) {
/* 467 */         ItemStack sobrante = guardarEnMochila(it.func_92059_d().func_77946_l());
/* 468 */         if (sobrante.func_190926_b()) { it.func_70106_y(); continue; }  it.func_92058_a(sobrante);
/*     */       } 
/*     */     } 
/* 471 */     if (getModo() != 1 && func_70638_az() == null && !this.avisoTodoLleno) {
/* 472 */       EntityItem obj = buscarItemTirado10x10(func_180425_c());
/* 473 */       if (obj == null && dueno != null && func_70068_e((Entity)dueno) <= 400.0D) obj = buscarItemTirado10x10(dueno.func_180425_c()); 
/* 474 */       if (obj != null) func_70661_as().func_75497_a((Entity)obj, 1.25D); 
/*     */     } 
/*     */   }
/*     */   
/*     */   private EntityItem buscarItemTirado10x10(BlockPos centro) {
/* 479 */     EntityItem mejor = null;
/* 480 */     double mejorDist = Double.MAX_VALUE;
/* 481 */     for (EntityItem it : this.field_70170_p.func_72872_a(EntityItem.class, (new AxisAlignedBB(centro)).func_72314_b(5.0D, 3.0D, 5.0D))) {
/* 482 */       if (it.field_70128_L || it.func_174874_s() || it.func_92059_d().func_190926_b() || (
/* 483 */         this.cooldownDarComida > 60 && it.func_92059_d().func_77973_b() instanceof ItemFood))
/* 484 */         continue;  double d = func_70068_e((Entity)it);
/* 485 */       if (d < mejorDist) { mejorDist = d; mejor = it; }
/*     */     
/*     */     } 
/* 488 */     return mejor;
/*     */   }
/*     */   
/*     */   private void alimentarDuenoSiTieneHambre(EntityPlayer dueno) {
/* 492 */     if (dueno == null || this.cooldownDarComida > 0 || dueno.func_184812_l_())
/* 493 */       return;  if (dueno.func_71024_bL().func_75116_a() <= 14 && func_70068_e((Entity)dueno) <= 64.0D) {
/* 494 */       ItemStack comida = ItemStack.field_190927_a;
/* 495 */       for (int i = 0; i < this.mochila.func_70302_i_(); i++) {
/* 496 */         ItemStack st = this.mochila.func_70301_a(i);
/* 497 */         if (!st.func_190926_b() && st.func_77973_b() instanceof ItemFood) {
/* 498 */           comida = st.func_77979_a(1);
/* 499 */           if (st.func_190926_b()) this.mochila.func_70299_a(i, ItemStack.field_190927_a); 
/*     */           break;
/*     */         } 
/*     */       } 
/* 503 */       if (comida.func_190926_b()) comida = UsefulBackpacksScanner.extraerComidaDeMochilas(this); 
/* 504 */       if (!comida.func_190926_b()) {
/* 505 */         func_184609_a(EnumHand.MAIN_HAND);
/* 506 */         double dx = dueno.field_70165_t - this.field_70165_t, dy = dueno.field_70163_u + dueno.func_70047_e() - this.field_70163_u + func_70047_e(), dz = dueno.field_70161_v - this.field_70161_v;
/* 507 */         double dist = Math.sqrt(dx * dx + dz * dz);
/* 508 */         EntityItem drop = new EntityItem(this.field_70170_p, this.field_70165_t, this.field_70163_u + func_70047_e() - 0.2D, this.field_70161_v, comida);
/* 509 */         drop.func_174867_a(10);
/* 510 */         if (dist > 0.05D) { drop.field_70159_w = dx / dist * 0.35D; drop.field_70181_x = Math.max(0.15D, dy / dist * 0.25D + 0.15D); drop.field_70179_y = dz / dist * 0.35D; }
/* 511 */          this.field_70170_p.func_72838_d((Entity)drop);
/* 512 */         this.cooldownDarComida = 120;
/* 513 */         LangHelper.send(dueno, "give_food", new Object[] { func_95999_t() });
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   public void organizarInventarioAutomaticamente() {
/* 519 */     List<ItemStack> todos = new ArrayList<>(); int i;
/* 520 */     for (i = 0; i < this.mochila.func_70302_i_(); i++) {
/* 521 */       ItemStack st = this.mochila.func_70301_a(i);
/* 522 */       if (!st.func_190926_b()) {
/* 523 */         boolean fus = false;
/* 524 */         for (ItemStack ex : todos) {
/* 525 */           if (ex.func_77969_a(st) && ItemStack.func_77970_a(ex, st)) {
/* 526 */             int esp = ex.func_77976_d() - ex.func_190916_E();
/* 527 */             if (esp > 0) { int mv = Math.min(esp, st.func_190916_E()); ex.func_190917_f(mv); st.func_190918_g(mv); if (st.func_190926_b()) { fus = true; break; }  }
/*     */           
/*     */           } 
/* 530 */         }  if (!fus && !st.func_190926_b()) todos.add(st.func_77946_l()); 
/*     */       } 
/* 532 */       this.mochila.func_70299_a(i, ItemStack.field_190927_a);
/*     */     } 
/* 534 */     Collections.sort(todos, new Comparator<ItemStack>()
/*     */         {
/*     */           public int compare(ItemStack a, ItemStack b) {
/* 537 */             int cA = EntitySeguidor.this.obtenerCat(a), cB = EntitySeguidor.this.obtenerCat(b);
/* 538 */             if (cA != cB) return Integer.compare(cA, cB); 
/* 539 */             return a.func_77973_b().func_77658_a().compareTo(b.func_77973_b().func_77658_a());
/*     */           }
/*     */         });
/* 542 */     for (i = 0; i < todos.size() && i < this.mochila.func_70302_i_(); ) { this.mochila.func_70299_a(i, todos.get(i)); i++; }
/* 543 */      this.mochila.func_70296_d();
/*     */   }
/*     */   
/*     */   private int obtenerCat(ItemStack st) {
/* 547 */     Item it = st.func_77973_b();
/* 548 */     if (UsefulBackpacksScanner.esMochilaUseful(st)) return 0; 
/* 549 */     if (it instanceof net.minecraft.item.ItemSword || it instanceof net.minecraft.item.ItemBow || it instanceof net.minecraft.item.ItemShield || it instanceof net.minecraft.item.ItemArrow) return 1; 
/* 550 */     if (it instanceof net.minecraft.item.ItemPickaxe || it instanceof net.minecraft.item.ItemAxe) return 2; 
/* 551 */     if (it instanceof net.minecraft.item.ItemArmor) return 3; 
/* 552 */     if (it instanceof ItemFood) return 4; 
/* 553 */     return 5;
/*     */   }
/*     */   
/*     */   private void gestionarSueno(EntityPlayer dueno) {
/* 557 */     BlockPos camaDestino = obtenerCamaParaDormir(dueno);
/* 558 */     if (camaDestino == null) {
/* 559 */       if (this.yendoADormirPorCuracion && this.field_70173_aa % 20 == 0) {
/* 560 */         super.func_70606_j(Math.min(func_110138_aP(), func_110143_aJ() + 1.0F));
/* 561 */         if (func_110143_aJ() >= func_110138_aP()) this.yendoADormirPorCuracion = false; 
/*     */       } 
/*     */       return;
/*     */     } 
/* 565 */     if (estaDurmiendo())
/* 566 */     { this.field_70159_w = 0.0D; this.field_70179_y = 0.0D; func_70624_b((EntityLivingBase)null); func_70661_as().func_75499_g();
/* 567 */       func_70107_b(camaDestino.func_177958_n() + 0.5D, camaDestino.func_177956_o() + 0.6875D, camaDestino.func_177952_p() + 0.5D);
/* 568 */       if (this.yendoADormirPorCuracion && this.field_70173_aa % 20 == 0) {
/* 569 */         float nv = Math.min(func_110138_aP(), func_110143_aJ() + 2.0F);
/* 570 */         super.func_70606_j(nv);
/* 571 */         if (nv >= func_110138_aP()) { this.yendoADormirPorCuracion = false; if (!this.yendoADormirPorDueno) setDurmiendo(false, camaDestino);  }
/*     */       
/*     */       }  }
/* 574 */     else if (func_174818_b(camaDestino) > 6.0D) { func_70661_as().func_75492_a(camaDestino.func_177958_n() + 0.5D, camaDestino.func_177956_o(), camaDestino.func_177952_p() + 0.5D, 1.25D); }
/* 575 */     else { setDurmiendo(true, camaDestino); }
/*     */   
/*     */   }
/*     */   
/*     */   private BlockPos obtenerCamaParaDormir(EntityPlayer dueno) {
/* 580 */     if (this.camaHogar != null && this.field_70170_p.func_180495_p(this.camaHogar).func_177230_c() instanceof BlockBed) return this.camaHogar; 
/* 581 */     BlockPos enc = HogarScanner.buscarCamaEnHogar(this.field_70170_p, func_180425_c(), 25);
/* 582 */     if (enc != null) { this.camaHogar = enc; return enc; }
/* 583 */      BlockPos centro = (dueno != null) ? dueno.func_180425_c() : func_180425_c();
/* 584 */     for (int x = -15; x <= 15; ) { for (int y = -5; y <= 5; ) { for (int z = -15; z <= 15; z++)
/* 585 */         { BlockPos p = centro.func_177982_a(x, y, z);
/* 586 */           IBlockState st = this.field_70170_p.func_180495_p(p);
/* 587 */           if (st.func_177230_c() instanceof BlockBed && st.func_177229_b((IProperty)BlockBed.field_176472_a) == BlockBed.EnumPartType.HEAD && (dueno == null || dueno.func_174818_b(p) > 4.0D)) return p;  }  y++; }
/*     */        x++; }
/* 589 */      return null;
/*     */   }
/*     */   
/*     */   private boolean tieneComidaEnMochila() {
/* 593 */     for (int i = 0; i < this.mochila.func_70302_i_(); ) { if (this.mochila.func_70301_a(i).func_77973_b() instanceof ItemFood) return true;  i++; }
/* 594 */      return false;
/*     */   }
/*     */   
/*     */   private void procesarComidaYDescanso() {
/* 598 */     if (this.ticksComiendo > 0) {
/* 599 */       this.ticksComiendo--;
/* 600 */       if (this.ticksComiendo % 4 == 0) {
/* 601 */         func_184609_a(EnumHand.MAIN_HAND);
/* 602 */         this.field_70170_p.func_184148_a(null, this.field_70165_t, this.field_70163_u, this.field_70161_v, SoundEvents.field_187537_bA, SoundCategory.NEUTRAL, 0.7F, 1.0F);
/* 603 */         if (this.field_70170_p instanceof WorldServer && this.slotComidaActual >= 0) {
/* 604 */           ItemStack comida = this.mochila.func_70301_a(this.slotComidaActual);
/* 605 */           if (!comida.func_190926_b()) ((WorldServer)this.field_70170_p).func_175739_a(EnumParticleTypes.ITEM_CRACK, this.field_70165_t, this.field_70163_u + func_70047_e() - 0.1D, this.field_70161_v, 3, 0.15D, 0.15D, 0.15D, 0.05D, new int[] { Item.func_150891_b(comida.func_77973_b()), comida.func_77960_j() }); 
/*     */         } 
/*     */       } 
/* 608 */       if (this.ticksComiendo == 0) {
/* 609 */         if (this.slotComidaActual >= 0) {
/* 610 */           ItemStack comida = this.mochila.func_70301_a(this.slotComidaActual);
/* 611 */           if (!comida.func_190926_b() && comida.func_77973_b() instanceof ItemFood) {
/* 612 */             super.func_70606_j(Math.min(func_110138_aP(), func_110143_aJ() + Math.max(2.0F, ((ItemFood)comida.func_77973_b()).func_150905_g(comida))));
/* 613 */             comida.func_190918_g(1);
/* 614 */             if (comida.func_190926_b()) this.mochila.func_70299_a(this.slotComidaActual, ItemStack.field_190927_a); 
/* 615 */             this.field_70170_p.func_184148_a(null, this.field_70165_t, this.field_70163_u, this.field_70161_v, SoundEvents.field_187739_dZ, SoundCategory.NEUTRAL, 0.6F, 1.0F);
/*     */           } 
/*     */         } 
/* 618 */         func_184201_a(EntityEquipmentSlot.MAINHAND, this.itemManoRespaldo);
/* 619 */         this.slotComidaActual = -1;
/*     */       } 
/*     */       return;
/*     */     } 
/* 623 */     if (func_110143_aJ() <= func_110138_aP() - 3.0F && this.field_70173_aa % 20 == 0) {
/* 624 */       if (!tieneComidaEnMochila()) {
/* 625 */         ItemStack deBp = UsefulBackpacksScanner.extraerComidaDeMochilas(this);
/* 626 */         if (!deBp.func_190926_b()) guardarEnMochila(deBp); 
/*     */       } 
/* 628 */       if (tieneComidaEnMochila()) {
/* 629 */         this.yendoADormirPorCuracion = false;
/* 630 */         for (int i = 0; i < this.mochila.func_70302_i_(); i++) {
/* 631 */           ItemStack st = this.mochila.func_70301_a(i);
/* 632 */           if (!st.func_190926_b() && st.func_77973_b() instanceof ItemFood) {
/* 633 */             this.slotComidaActual = i; this.ticksComiendo = 24; this.itemManoRespaldo = this.equipo.func_70301_a(4);
/* 634 */             ItemStack vis = st.func_77946_l(); vis.func_190920_e(1);
/* 635 */             func_184201_a(EntityEquipmentSlot.MAINHAND, vis);
/* 636 */             func_184609_a(EnumHand.MAIN_HAND);
/*     */             break;
/*     */           } 
/*     */         } 
/* 640 */       } else if (!this.yendoADormirPorCuracion && isContratado()) {
/* 641 */         this.yendoADormirPorCuracion = true;
/* 642 */         LangHelper.send(getDueno(), "no_food_sleep", new Object[] { func_95999_t() });
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   public void iniciarMineria(EntityPlayer player) {
/* 648 */     if (!EquipmentScanner.equiparMejorPico(this)) { LangHelper.send(player, "no_pickaxe", new Object[] { func_95999_t() }); return; }
/* 649 */      this.puntoBase = func_180425_c(); this.objetivoBloque = null; this.progresoPicado = 0;
/* 650 */     setModo(4);
/* 651 */     LangHelper.send(player, "mining_start", new Object[] { func_95999_t() });
/*     */   }
/*     */   
/*     */   public void iniciarTala(EntityPlayer player) {
/* 655 */     if (!EquipmentScanner.equiparMejorHacha(this)) { LangHelper.send(player, "no_axe", new Object[] { func_95999_t() }); return; }
/* 656 */      this.puntoBase = func_180425_c(); this.objetivoBloque = null; this.progresoPicado = 0;
/* 657 */     setModo(5);
/* 658 */     LangHelper.send(player, "chopping_start", new Object[] { func_95999_t() });
/*     */   }
/*     */   
/*     */   private void mostrarAnimacionPicadoBloque(BlockPos pos) {
/* 662 */     func_70671_ap().func_75650_a(pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D, 30.0F, 30.0F);
/* 663 */     func_184609_a(EnumHand.MAIN_HAND);
/* 664 */     IBlockState st = this.field_70170_p.func_180495_p(pos);
/* 665 */     if (this.field_70170_p instanceof WorldServer && !this.field_70170_p.func_175623_d(pos)) {
/* 666 */       ((WorldServer)this.field_70170_p).func_175739_a(EnumParticleTypes.BLOCK_CRACK, pos.func_177958_n() + 0.5D, pos.func_177956_o() + 0.5D, pos.func_177952_p() + 0.5D, 4, 0.25D, 0.25D, 0.25D, 0.05D, new int[] { Block.func_176210_f(st) });
/*     */     }
/*     */   }
/*     */   
/*     */   private void ejecutarMineria() {
/* 671 */     if (this.cooldownTrabajo > 0) { this.cooldownTrabajo--; return; }
/*     */     
/* 673 */     if (this.objetivoBloque == null || !ModBlockScanner.esMineral(this.field_70170_p, this.objetivoBloque)) {
/* 674 */       this.progresoPicado = 0;
/* 675 */       this.objetivoBloque = buscarBloqueExactoCercano(true, 6);
/* 676 */       if (this.objetivoBloque == null) this.objetivoBloque = buscarBloqueCercano(true, 50); 
/* 677 */       if (this.objetivoBloque == null) {
/* 678 */         LangHelper.send(getDueno(), "mining_done", new Object[] { func_95999_t() });
/* 679 */         setModo(0);
/*     */         
/*     */         return;
/*     */       } 
/*     */     } 
/* 684 */     if (!EquipmentScanner.equiparMejorPicoParaBloque(this, this.field_70170_p, this.objetivoBloque) && 
/* 685 */       !EquipmentScanner.equiparMejorPico(this)) {
/* 686 */       LangHelper.send(getDueno(), "no_pickaxe", new Object[] { func_95999_t() });
/* 687 */       setModo(0);
/*     */       
/*     */       return;
/*     */     } 
/*     */     
/* 692 */     if (func_174818_b(this.objetivoBloque) > 12.25D) {
/* 693 */       func_70661_as().func_75492_a(this.objetivoBloque.func_177958_n() + 0.5D, this.objetivoBloque.func_177956_o(), this.objetivoBloque.func_177952_p() + 0.5D, 1.25D);
/*     */     } else {
/* 695 */       func_70661_as().func_75499_g();
/* 696 */       this.progresoPicado++;
/* 697 */       if (this.progresoPicado % 4 == 1) mostrarAnimacionPicadoBloque(this.objetivoBloque); 
/* 698 */       int ticksNecesarios = EquipmentScanner.calcularTicksMinadoBloque(this, this.field_70170_p, this.objetivoBloque);
/* 699 */       if (this.progresoPicado >= ticksNecesarios) {
/* 700 */         this.field_70170_p.func_175655_b(this.objetivoBloque, true);
/* 701 */         this.equipo.func_70301_a(4).func_77972_a(1, (EntityLivingBase)this);
/* 702 */         this.objetivoBloque = null;
/* 703 */         this.progresoPicado = 0;
/* 704 */         this.cooldownTrabajo = 4;
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   private void ejecutarTala() {
/* 710 */     if (!EquipmentScanner.equiparMejorHacha(this)) { LangHelper.send(getDueno(), "no_axe", new Object[] { func_95999_t() }); setModo(0); return; }
/* 711 */      if (this.cooldownTrabajo > 0) { this.cooldownTrabajo--; return; }
/* 712 */      if (this.objetivoBloque == null || !ModBlockScanner.esTroncoNatural(this.field_70170_p, this.objetivoBloque)) {
/* 713 */       this.progresoPicado = 0;
/* 714 */       BlockPos encontrado = buscarBloqueExactoCercano(false, 12);
/* 715 */       if (encontrado == null) encontrado = buscarBloqueCercano(false, 35); 
/* 716 */       this.objetivoBloque = (encontrado != null) ? ModBlockScanner.obtenerTroncoBase(this.field_70170_p, encontrado) : null;
/* 717 */       if (this.objetivoBloque == null) { LangHelper.send(getDueno(), "chopping_done", new Object[] { func_95999_t() }); setModo(0); return; }
/*     */     
/* 719 */     }  if (func_174818_b(this.objetivoBloque) > 16.0D) {
/* 720 */       func_70661_as().func_75492_a(this.objetivoBloque.func_177958_n() + 0.5D, this.objetivoBloque.func_177956_o(), this.objetivoBloque.func_177952_p() + 0.5D, 1.2D);
/*     */     } else {
/* 722 */       func_70661_as().func_75499_g();
/* 723 */       this.progresoPicado++;
/* 724 */       if (this.progresoPicado % 4 == 1) mostrarAnimacionPicadoBloque(this.objetivoBloque); 
/* 725 */       if (this.progresoPicado >= 14) {
/* 726 */         derribarArbolCompletoDesdeBase(this.objetivoBloque);
/* 727 */         this.objetivoBloque = null;
/* 728 */         this.progresoPicado = 0;
/* 729 */         this.cooldownTrabajo = 10;
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   private void derribarArbolCompletoDesdeBase(BlockPos baseTronco) {
/* 735 */     Queue<BlockPos> cola = new LinkedList<>();
/* 736 */     Set<BlockPos> visitados = new HashSet<>();
/* 737 */     Set<BlockPos> hojas = new HashSet<>();
/* 738 */     cola.add(baseTronco);
/* 739 */     visitados.add(baseTronco);
/* 740 */     int rotos = 0;
/* 741 */     while (!cola.isEmpty() && rotos < 200) {
/* 742 */       BlockPos actual = cola.poll();
/* 743 */       if (ModBlockScanner.esTroncoNatural(this.field_70170_p, actual)) {
/* 744 */         this.field_70170_p.func_175655_b(actual, true);
/* 745 */         this.equipo.func_70301_a(4).func_77972_a(1, (EntityLivingBase)this);
/* 746 */         rotos++;
/* 747 */         for (int dx = -1; dx <= 1; ) { for (int dy = 0; dy <= 1; ) { for (int dz = -1; dz <= 1; dz++)
/* 748 */             { BlockPos v = actual.func_177982_a(dx, dy, dz);
/* 749 */               if (!visitados.contains(v) && ModBlockScanner.esTroncoNatural(this.field_70170_p, v)) { visitados.add(v); cola.add(v); }  }  dy++; }
/*     */            dx++; }
/* 751 */          for (int hx = -3; hx <= 3; ) { for (int hy = 0; hy <= 3; ) { for (int hz = -3; hz <= 3; hz++)
/* 752 */             { BlockPos hp = actual.func_177982_a(hx, hy, hz);
/* 753 */               if (ModBlockScanner.esHojaNatural(this.field_70170_p, hp)) hojas.add(hp);  }  hy++; }
/*     */            hx++; }
/*     */       
/*     */       } 
/* 757 */     }  for (BlockPos h : hojas) { if (ModBlockScanner.esHojaNatural(this.field_70170_p, h)) this.field_70170_p.func_175655_b(h, true);  }
/*     */   
/*     */   }
/*     */   private BlockPos buscarBloqueExactoCercano(boolean buscarMineral, int radio) {
/* 761 */     BlockPos centro = func_180425_c();
/* 762 */     BlockPos mejor = null;
/* 763 */     double mejorDist = Double.MAX_VALUE;
/* 764 */     for (int x = -radio; x <= radio; ) { for (int y = -radio; y <= radio; ) { for (int z = -radio; z <= radio; z++) {
/* 765 */           BlockPos pos = centro.func_177982_a(x, y, z);
/* 766 */           if (buscarMineral ? ModBlockScanner.esMineral(this.field_70170_p, pos) : ModBlockScanner.esArbolReal(this.field_70170_p, pos))
/* 767 */           { double d = func_174818_b(pos);
/* 768 */             if (d < mejorDist) { mejorDist = d; mejor = pos; }  } 
/*     */         }  y++; }
/*     */        x++; }
/* 771 */      return mejor;
/*     */   }
/*     */   
/*     */   private BlockPos buscarBloqueCercano(boolean buscarMineral, int radioHorizontal) {
/* 775 */     BlockPos origen = (this.puntoBase != null) ? this.puntoBase : func_180425_c();
/* 776 */     BlockPos mejor = null;
/* 777 */     double mejorDist = Double.MAX_VALUE;
/* 778 */     int minY = buscarMineral ? Math.max(1, origen.func_177956_o() - 35) : Math.max(1, origen.func_177956_o() - 5);
/* 779 */     int maxY = buscarMineral ? Math.min(255, origen.func_177956_o() + 20) : Math.min(255, origen.func_177956_o() + 25);
/* 780 */     for (int x = -radioHorizontal; x <= radioHorizontal; ) { for (int z = -radioHorizontal; z <= radioHorizontal; ) { for (int y = minY; y <= maxY; y++) {
/* 781 */           BlockPos pos = new BlockPos(origen.func_177958_n() + x, y, origen.func_177952_p() + z);
/* 782 */           if (buscarMineral ? ModBlockScanner.esMineral(this.field_70170_p, pos) : ModBlockScanner.esArbolReal(this.field_70170_p, pos))
/* 783 */           { double d = func_174818_b(pos);
/* 784 */             if (d < mejorDist) { mejorDist = d; mejor = pos; }  } 
/*     */         }  z += 2; }
/*     */        x += 2; }
/* 787 */      return mejor;
/*     */   }
/*     */   
/*     */   public ItemStack guardarEnMochila(ItemStack stack) {
/* 791 */     if (stack.func_190926_b()) return ItemStack.field_190927_a;  int i;
/* 792 */     for (i = 0; i < this.mochila.func_70302_i_(); i++) {
/* 793 */       ItemStack slot = this.mochila.func_70301_a(i);
/* 794 */       if (!slot.func_190926_b() && slot.func_77969_a(stack) && ItemStack.func_77970_a(slot, stack)) {
/* 795 */         int esp = slot.func_77976_d() - slot.func_190916_E();
/* 796 */         if (esp > 0) { int mv = Math.min(esp, stack.func_190916_E()); slot.func_190917_f(mv); stack.func_190918_g(mv); if (stack.func_190926_b()) { this.avisoTodoLleno = false; return ItemStack.field_190927_a; }  }
/*     */       
/*     */       } 
/* 799 */     }  for (i = 0; i < this.mochila.func_70302_i_(); i++) {
/* 800 */       if (this.mochila.func_70301_a(i).func_190926_b()) { this.mochila.func_70299_a(i, stack.func_77946_l()); this.avisoTodoLleno = false; return ItemStack.field_190927_a; }
/*     */     
/* 802 */     }  ItemStack antes = stack.func_77946_l();
/* 803 */     ItemStack despues = UsefulBackpacksScanner.guardarEnMochilasUseful(this, stack);
/* 804 */     if (despues.func_190916_E() < antes.func_190916_E()) {
/* 805 */       if (!this.avisoMochilaUsada) { this.avisoMochilaUsada = true; LangHelper.send(getDueno(), "using_backpack", new Object[] { func_95999_t() }); }
/* 806 */        if (despues.func_190926_b()) { this.avisoTodoLleno = false; return ItemStack.field_190927_a; }
/*     */     
/* 808 */     }  if (!despues.func_190926_b() && !this.avisoTodoLleno) { this.avisoTodoLleno = true; LangHelper.send(getDueno(), "all_full", new Object[] { func_95999_t() }); }
/* 809 */      return despues;
/*     */   }
/*     */   
/*     */   public void asignarHogar(EntityPlayer player) {
/* 813 */     BlockPos enc = HogarScanner.buscarCamaEnHogar(this.field_70170_p, func_180425_c(), 20);
/* 814 */     if (enc != null) { this.camaHogar = enc; this.puntoBase = enc; setModo(3); LangHelper.send(player, "home_set", new Object[] { func_95999_t(), Integer.valueOf(enc.func_177958_n()), Integer.valueOf(enc.func_177956_o()), Integer.valueOf(enc.func_177952_p()) }); }
/* 815 */     else { LangHelper.send(player, "home_not_found", new Object[] { func_95999_t() }); }
/*     */   
/*     */   }
/*     */   public void ganarXP(int cantidad) {
/* 819 */     this.xpAcumulada += cantidad;
/* 820 */     int nivelActual = getNivelXP();
/* 821 */     if (this.xpAcumulada >= nivelActual * 20) {
/* 822 */       this.xpAcumulada -= nivelActual * 20;
/* 823 */       int nuevoNivel = nivelActual + 1;
/* 824 */       this.field_70180_af.func_187227_b(NIVEL_XP, Integer.valueOf(nuevoNivel));
/* 825 */       func_110148_a(SharedMonsterAttributes.field_111267_a).func_111128_a(20.0D + (nuevoNivel - 1) * 2.0D);
/* 826 */       func_110148_a(SharedMonsterAttributes.field_111264_e).func_111128_a(3.0D + (nuevoNivel - 1) * 0.5D);
/* 827 */       func_70606_j(func_110138_aP());
/* 828 */       LangHelper.send(getDueno(), "level_up", new Object[] { func_95999_t(), Integer.valueOf(nuevoNivel) });
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean func_184645_a(EntityPlayer player, EnumHand hand) {
/* 834 */     if (hand == EnumHand.MAIN_HAND) {
/* 835 */       if (!isContratado()) { player.openGui(SeguidorMod.instance, 0, this.field_70170_p, func_145782_y(), 0, 0); return true; }
/* 836 */        if (!esDueno(player)) { LangHelper.send(player, "private", new Object[0]); return true; }
/* 837 */        if (estaDurmiendo()) {
/* 838 */         if (!this.field_70170_p.field_72995_K) { setDurmiendo(false, getCamaActual()); this.yendoADormirPorCuracion = false; this.yendoADormirPorDueno = false; }
/* 839 */          return true;
/*     */       } 
/* 841 */       if (player.func_70093_af()) {
/* 842 */         if (!this.field_70170_p.field_72995_K) {
/* 843 */           int sig = (getModo() + 1) % 3;
/* 844 */           setModo(sig);
/* 845 */           LangHelper.send(player, (sig == 0) ? "mode_follow" : ((sig == 1) ? "mode_stay" : "mode_patrol"), new Object[] { func_95999_t() });
/*     */         } 
/* 847 */         return true;
/*     */       } 
/* 849 */       player.openGui(SeguidorMod.instance, 1, this.field_70170_p, func_145782_y(), 0, 0);
/* 850 */       return true;
/*     */     } 
/* 852 */     return super.func_184645_a(player, hand);
/*     */   }
/*     */   
/* 855 */   public boolean estaRecuperando() { return ((Boolean)this.field_70180_af.func_187225_a(RECUPERANDO)).booleanValue(); }
/* 856 */   public int getNivelXP() { return ((Integer)this.field_70180_af.func_187225_a(NIVEL_XP)).intValue(); }
/* 857 */   public boolean isContratado() { return ((Boolean)this.field_70180_af.func_187225_a(CONTRATADO)).booleanValue(); }
/* 858 */   public boolean isSlim() { return ((Boolean)this.field_70180_af.func_187225_a(MODELO_SLIM)).booleanValue(); }
/* 859 */   public void setSlim(boolean slim) { this.field_70180_af.func_187227_b(MODELO_SLIM, Boolean.valueOf(slim)); }
/* 860 */   public UUID getDuenoUUID() { return (UUID)((Optional)this.field_70180_af.func_187225_a(DUENO_UUID)).orNull(); }
/* 861 */   public EntityPlayer getDueno() { UUID id = getDuenoUUID(); return (id != null) ? this.field_70170_p.func_152378_a(id) : null; } public boolean esDueno(EntityPlayer player) {
/* 862 */     UUID id = getDuenoUUID(); return (id != null && player != null && id.equals(player.func_110124_au()));
/*     */   }
/*     */   public void setContratado(boolean val, EntityPlayer player) {
/* 865 */     if (isContratado() && !esDueno(player))
/* 866 */       return;  this.field_70180_af.func_187227_b(CONTRATADO, Boolean.valueOf(val));
/* 867 */     if (val && player != null) { this.field_70180_af.func_187227_b(DUENO_UUID, Optional.of(player.func_110124_au())); this.puntoBase = func_180425_c(); }
/*     */   
/*     */   } public int getModo() {
/* 870 */     return ((Integer)this.field_70180_af.func_187225_a(MODO)).intValue();
/*     */   } public void setModo(int modo) {
/* 872 */     this.field_70180_af.func_187227_b(MODO, Integer.valueOf(modo));
/* 873 */     if (modo == 1 || modo == 2) this.puntoBase = func_180425_c(); 
/* 874 */     if (modo == 1) {
/* 875 */       func_70624_b((EntityLivingBase)null);
/* 876 */       func_70661_as().func_75499_g();
/* 877 */       WolfCompanionScanner.gestionarLobos(this, getDueno(), true);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void func_70014_b(NBTTagCompound compound) {
/* 883 */     super.func_70014_b(compound);
/* 884 */     compound.func_74757_a("Contratado", isContratado());
/* 885 */     compound.func_74757_a("ModeloSlim", isSlim());
/* 886 */     compound.func_74768_a("Modo", getModo());
/* 887 */     compound.func_74768_a("NivelXP", getNivelXP());
/* 888 */     compound.func_74768_a("XPAcum", this.xpAcumulada);
/* 889 */     compound.func_74757_a("Recuperando", estaRecuperando());
/* 890 */     UUID id = getDuenoUUID();
/* 891 */     if (id != null) compound.func_186854_a("Dueno", id); 
/* 892 */     if (this.camaHogar != null) compound.func_74772_a("CamaHogar", this.camaHogar.func_177986_g()); 
/* 893 */     guardarInvNBT(compound, "Mochila", this.mochila);
/* 894 */     guardarInvNBT(compound, "Equipo", this.equipo);
/* 895 */     guardarInvNBT(compound, "Baubles", this.baublesInv);
/*     */   }
/*     */ 
/*     */   
/*     */   public void func_70037_a(NBTTagCompound compound) {
/* 900 */     super.func_70037_a(compound);
/* 901 */     this.field_70180_af.func_187227_b(CONTRATADO, Boolean.valueOf(compound.func_74767_n("Contratado")));
/* 902 */     this.field_70180_af.func_187227_b(MODELO_SLIM, Boolean.valueOf(compound.func_74767_n("ModeloSlim")));
/* 903 */     this.field_70180_af.func_187227_b(MODO, Integer.valueOf(compound.func_74762_e("Modo")));
/* 904 */     this.field_70180_af.func_187227_b(NIVEL_XP, Integer.valueOf(Math.max(1, compound.func_74762_e("NivelXP"))));
/* 905 */     this.xpAcumulada = compound.func_74762_e("XPAcum");
/* 906 */     this.field_70180_af.func_187227_b(RECUPERANDO, Boolean.valueOf(compound.func_74767_n("Recuperando")));
/* 907 */     if (compound.func_186855_b("Dueno")) this.field_70180_af.func_187227_b(DUENO_UUID, Optional.of(compound.func_186857_a("Dueno"))); 
/* 908 */     if (compound.func_74764_b("CamaHogar")) {
/* 909 */       this.camaHogar = BlockPos.func_177969_a(compound.func_74763_f("CamaHogar"));
/* 910 */       this.field_70180_af.func_187227_b(CAMA_SYNC, Optional.of(this.camaHogar));
/*     */     } 
/* 912 */     leerInvNBT(compound, "Mochila", this.mochila);
/* 913 */     leerInvNBT(compound, "Equipo", this.equipo);
/* 914 */     leerInvNBT(compound, "Baubles", this.baublesInv);
/* 915 */     sincronizarEquipoVisible();
/*     */   }
/*     */   
/*     */   private void guardarInvNBT(NBTTagCompound root, String key, InventoryBasic inv) {
/* 919 */     NBTTagList list = new NBTTagList();
/* 920 */     for (int i = 0; i < inv.func_70302_i_(); i++) {
/* 921 */       ItemStack st = inv.func_70301_a(i);
/* 922 */       if (!st.func_190926_b()) { NBTTagCompound tag = new NBTTagCompound(); tag.func_74774_a("Slot", (byte)i); st.func_77955_b(tag); list.func_74742_a((NBTBase)tag); }
/*     */     
/* 924 */     }  root.func_74782_a(key, (NBTBase)list);
/*     */   }
/*     */   
/*     */   private void leerInvNBT(NBTTagCompound root, String key, InventoryBasic inv) {
/* 928 */     NBTTagList list = root.func_150295_c(key, 10);
/* 929 */     for (int i = 0; i < list.func_74745_c(); i++) {
/* 930 */       NBTTagCompound tag = list.func_150305_b(i);
/* 931 */       int slot = tag.func_74771_c("Slot") & 0xFF;
/* 932 */       if (slot < inv.func_70302_i_()) inv.func_70299_a(slot, new ItemStack(tag)); 
/*     */     } 
/*     */   }
/*     */ 
    private byte[] skinBytes = new byte[0];
    public byte[] getSkinBytes() { return this.skinBytes; }
    public void setSkinBytes(byte[] bytes) { this.skinBytes = bytes != null ? bytes : new byte[0]; }
    @Override
    public void addTrackingPlayer(net.minecraft.entity.player.EntityPlayerMP player) {
        super.addTrackingPlayer(player);
        if (this.skinBytes != null && this.skinBytes.length > 0) { com.seguidorpro.mod.SeguidorMod.network.sendTo(new com.seguidorpro.mod.network.PacketSkinSync(this.getEntityId(), this.skinBytes), player); }
    }
}


/* Location:              E:\FoxWoolkins\Fox Importante\Creacion de mods\MC\Creados\1.12.2\SeguidorProAI.jar!\com\seguidorpro\mod\entity\EntitySeguidor.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */