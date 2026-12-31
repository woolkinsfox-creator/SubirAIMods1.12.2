package com.mpseguidorpro.mod;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod(
    modid = MPSeguidorMod.MODID,
    name = MPSeguidorMod.NAME,
    version = MPSeguidorMod.VERSION,
    dependencies = "required-after:seguidorpro"
)
public class MPSeguidorMod {

    public static final String MODID = "mpseguidorpro";
    public static final String NAME = "MP Seguidor Pro";
    public static final String VERSION = "1.2.0";

    @SidedProxy(
        clientSide = "com.mpseguidorpro.mod.MPSeguidorClient",
        serverSide = "com.mpseguidorpro.mod.MPSeguidorMod$ServerProxy"
    )
    public static ServerProxy proxy;

    public static SimpleNetworkWrapper network;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        network = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        network.registerMessage(PacketMPSkinSync.Handler.class, PacketMPSkinSync.class, 1, Side.SERVER);
        network.registerMessage(PacketMPSkinSync.Handler.class, PacketMPSkinSync.class, 2, Side.CLIENT);
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }

    @SubscribeEvent
    public void alCargarSeguidor(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote) return;
        if (!(event.getEntity() instanceof EntitySeguidor)) return;

        EntitySeguidor seg = (EntitySeguidor) event.getEntity();
        SkinWorldStorage storage = SkinWorldStorage.get(event.getWorld());
        String duenoGuardado = storage.obtenerDueno(seg.getUniqueID());
        if (duenoGuardado != null && !duenoGuardado.isEmpty()) {
            EntityPlayer p = event.getWorld().getPlayerEntityByName(duenoGuardado);
            if (p != null) {
                aplicarDuenoCompleto(seg, p);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void alInteractuarConSeguidor(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != EnumHand.MAIN_HAND) return;
        if (!(event.getTarget() instanceof EntitySeguidor)) return;

        EntitySeguidor seg = (EntitySeguidor) event.getTarget();
        EntityPlayer player = event.getEntityPlayer();
        SkinWorldStorage storage = SkinWorldStorage.get(event.getWorld());

        if (!tieneDuenoSeguro(seg, storage)) {
            event.setCanceled(true);
            if (!event.getWorld().isRemote) {
                aplicarDuenoCompleto(seg, player);
                storage.guardarDueno(seg.getUniqueID(), player.getName());
                player.sendMessage(new TextComponentString("\u00a7a[Seguidor] \u00a7fHas contratado a este seguidor."));
            }
        } else if (!event.getWorld().isRemote && esDuenoSeguro(seg, player, storage)) {
            aplicarDuenoCompleto(seg, player);
        }
    }

    private boolean tieneDuenoSeguro(EntitySeguidor seg, SkinWorldStorage storage) {
        if (!seg.world.isRemote) {
            String d = storage.obtenerDueno(seg.getUniqueID());
            if (d != null && !d.isEmpty()) return true;
        }
        try {
            Method m = seg.getClass().getMethod("obtenerDueno");
            if (m.invoke(seg) != null) return true;
        } catch (Exception ignored) {}
        NBTTagCompound tag = new NBTTagCompound();
        seg.writeToNBT(tag);
        return tag.getBoolean("Contratado") || !tag.getString("DuenoUUID").isEmpty() || !tag.getString("DuenoNombre").isEmpty();
    }

    private boolean esDuenoSeguro(EntitySeguidor seg, EntityPlayer player, SkinWorldStorage storage) {
        String d = storage.obtenerDueno(seg.getUniqueID());
        if (d != null && d.equalsIgnoreCase(player.getName())) return true;
        try {
            return seg.esDueno(player);
        } catch (Exception e) {
            return false;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void aplicarDuenoCompleto(EntitySeguidor seg, EntityPlayer player) {
        try {
            Method m = seg.getClass().getMethod("contratarPor", EntityPlayer.class);
            m.invoke(seg, player);
        } catch (Exception ignored) {}

        try {
            NBTTagCompound tag = new NBTTagCompound();
            seg.writeToNBT(tag);
            tag.setBoolean("Contratado", true);
            tag.setString("DuenoUUID", player.getUniqueID().toString());
            tag.setString("DuenoNombre", player.getName());
            tag.setString("OwnerUUID", player.getUniqueID().toString());
            tag.setString("OwnerName", player.getName());
            seg.readFromNBT(tag);
        } catch (Exception ignored) {}

        try {
            for (Field f : seg.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                String name = f.getName().toUpperCase();
                Object val = f.get(seg);
                if (val instanceof DataParameter) {
                    DataParameter dp = (DataParameter) val;
                    if (name.contains("CONTRATADO") || name.contains("TAMED")) {
                        seg.getDataManager().set(dp, Boolean.TRUE);
                    } else if (name.contains("UUID") || name.contains("DUENO") || name.contains("OWNER")) {
                        Object actual = seg.getDataManager().get(dp);
                        if (actual instanceof String) {
                            String nuevo = (name.contains("NOMBRE") || name.contains("NAME")) ? player.getName() : player.getUniqueID().toString();
                            seg.getDataManager().set(dp, nuevo);
                        }
                    }
                } else if (val instanceof UUID) {
                    f.set(seg, player.getUniqueID());
                }
            }
        } catch (Exception ignored) {}
    }

    @SubscribeEvent
    public void alRecibirDanoJugador(LivingHurtEvent event) {
        if (event.getEntityLiving().world.isRemote) return;
        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;
        Entity atacante = event.getSource().getTrueSource();
        if (!(atacante instanceof EntityLivingBase) || atacante == event.getEntityLiving()) return;

        EntityPlayer jugador = (EntityPlayer) event.getEntityLiving();
        EntityLivingBase agresor = (EntityLivingBase) atacante;
        SkinWorldStorage storage = SkinWorldStorage.get(jugador.world);
        List<EntitySeguidor> seguidores = jugador.world.getEntitiesWithinAABB(
            EntitySeguidor.class,
            jugador.getEntityBoundingBox().grow(24.0D, 12.0D, 24.0D)
        );

        for (EntitySeguidor seg : seguidores) {
            if (seg.isEntityAlive() && esDuenoSeguro(seg, jugador, storage) && seg != agresor) {
                seg.setAttackTarget(agresor);
            }
        }
    }

    @SubscribeEvent
    public void alEmpezarTracking(PlayerEvent.StartTracking event) {
        if (event.getEntityPlayer().world.isRemote) return;
        if (!(event.getTarget() instanceof EntitySeguidor)) return;

        EntitySeguidor seg = (EntitySeguidor) event.getTarget();
        byte[] data = SkinWorldStorage.get(seg.world).obtenerSkin(seg.getUniqueID());
        if (data != null && data.length > 0 && event.getEntityPlayer() instanceof EntityPlayerMP) {
            network.sendTo(new PacketMPSkinSync(seg.getUniqueID(), data), (EntityPlayerMP) event.getEntityPlayer());
        }
    }

    public static class ServerProxy {
        public void preInit() {}
        public void init() {}
    }

    public static class SkinWorldStorage extends WorldSavedData {
        private static final String DATA_NAME = "mpseguidorpro_skins";
        private final Map<UUID, byte[]> skins = new HashMap<UUID, byte[]>();
        private final Map<UUID, String> duenos = new HashMap<UUID, String>();

        public SkinWorldStorage() { super(DATA_NAME); }
        public SkinWorldStorage(String name) { super(name); }

        public static SkinWorldStorage get(World world) {
            SkinWorldStorage instance = (SkinWorldStorage) world.getMapStorage().getOrLoadData(SkinWorldStorage.class, DATA_NAME);
            if (instance == null) {
                instance = new SkinWorldStorage();
                world.getMapStorage().setData(DATA_NAME, instance);
            }
            return instance;
        }

        public void guardarSkin(UUID uuid, byte[] bytes) {
            if (uuid != null && bytes != null && bytes.length > 0) {
                this.skins.put(uuid, bytes);
this.markDirty();
}
}
public byte[] obtenerSkin(UUID uuid) {
return this.skins.get(uuid);
}
public void guardarDueno(UUID uuid, String nombre) {
if (uuid != null && nombre != null && !nombre.isEmpty()) {
this.duenos.put(uuid, nombre);
this.markDirty();
}
}
public String obtenerDueno(UUID uuid) {
return this.duenos.get(uuid);
}
@Override
public void readFromNBT(NBTTagCompound nbt) {
this.skins.clear();
this.duenos.clear();
NBTTagCompound mapTag = nbt.getCompoundTag("SkinsMap");
for (String key : mapTag.getKeySet()) {
try {
UUID id = UUID.fromString(key);
byte[] arr = mapTag.getByteArray(key);
if (arr.length > 0) this.skins.put(id, arr);
} catch (Exception ignored) {}
}
NBTTagCompound duenosTag = nbt.getCompoundTag("DuenosMap");
for (String key : duenosTag.getKeySet()) {
try {
UUID id = UUID.fromString(key);
String nom = duenosTag.getString(key);
if (!nom.isEmpty()) this.duenos.put(id, nom);
} catch (Exception ignored) {}
}
}
@Override
public NBTTagCompound writeToNBT(NBTTagCompound compound) {
NBTTagCompound mapTag = new NBTTagCompound();
for (Map.Entry<UUID, byte[]> entry : this.skins.entrySet()) {
mapTag.setByteArray(entry.getKey().toString(), entry.getValue());
}
compound.setTag("SkinsMap", mapTag);
NBTTagCompound duenosTag = new NBTTagCompound();
for (Map.Entry<UUID, String> entry : this.duenos.entrySet()) {
duenosTag.setString(entry.getKey().toString(), entry.getValue());
}
compound.setTag("DuenosMap", duenosTag);
return compound;
}
}
}

---

### 3. `MPSeguidorClient.java`
Ruta en GitHub: `src/main/java/com/mpseguidorpro/mod/MPSeguidorClient.java`

```java
package com.mpseguidorpro.mod;

import com.seguidorpro.mod.entity.EntitySeguidor;
import com.seguidorpro.mod.entity.RenderSeguidor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@SideOnly(Side.CLIENT)
public class MPSeguidorClient extends MPSeguidorMod.ServerProxy {

    private static final Map<UUID, ResourceLocation> SKINS_POR_SEGUIDOR = new HashMap<UUID, ResourceLocation>();
    private static final Set<UUID> PETICIONES_ENVIADAS = new HashSet<UUID>();
    private static long ultimaModificacionDetectada = 0L;
    private static UUID ultimoSeguidorActivo = null;
    private int tickScan = 0;

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);
        RenderingRegistry.registerEntityRenderingHandler(EntitySeguidor.class, manager -> new RenderSeguidorMP(manager));
    }

    public static void aplicarSkinRemota(UUID uuid, byte[] bytes) {
        if (uuid == null || bytes == null || bytes.length == 0) return;
        Minecraft.getMinecraft().addScheduledTask(() -> {
            try {
                BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
                if (img != null) {
                    DynamicTexture tex = new DynamicTexture(img);
                    ResourceLocation rl = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("mp_seg_" + uuid.toString(), tex);
                    SKINS_POR_SEGUIDOR.put(uuid, rl);
                }
            } catch (Exception ignored) {}
        });
    }

    @SubscribeEvent
    public void alDesconectar(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        SKINS_POR_SEGUIDOR.clear();
        PETICIONES_ENVIADAS.clear();
        ultimoSeguidorActivo = null;
    }

    @SubscribeEvent
    public void alAparecerSeguidor(EntityJoinWorldEvent event) {
        if (!event.getWorld().isRemote) return;
        if (!(event.getEntity() instanceof EntitySeguidor)) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntitySeguidor seg = (EntitySeguidor) event.getEntity();
        UUID id = seg.getUniqueID();

        if (!SKINS_POR_SEGUIDOR.containsKey(id) && !PETICIONES_ENVIADAS.contains(id)) {
            PETICIONES_ENVIADAS.add(id);
            MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(id));
        }

        if (mc.player != null && seg.getDistanceSq(mc.player) <= 144.0D) {
            ultimoSeguidorActivo = id;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        if (mc.pointedEntity instanceof EntitySeguidor) {
            EntitySeguidor apuntado = (EntitySeguidor) mc.pointedEntity;
            ultimoSeguidorActivo = apuntado.getUniqueID();
            if (!SKINS_POR_SEGUIDOR.containsKey(ultimoSeguidorActivo) && !PETICIONES_ENVIADAS.contains(ultimoSeguidorActivo)) {
                PETICIONES_ENVIADAS.add(ultimoSeguidorActivo);
                MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(ultimoSeguidorActivo));
            }
        }

        if (++tickScan < 15) return;
        tickScan = 0;

        if (ultimoSeguidorActivo == null) return;
        File carpeta = new File(mc.mcDataDir, "skins_seguidor");
        if (!carpeta.exists() || !carpeta.isDirectory()) return;

        File masReciente = null;
        long maxTime = ultimaModificacionDetectada;
        File[] archivos = carpeta.listFiles();
        if (archivos != null) {
            for (File f : archivos) {
                if (f.isFile() && f.getName().toLowerCase().endsWith(".png") && f.lastModified() > maxTime) {
                    maxTime = f.lastModified();
                    masReciente = f;
                }
            }
        }

        if (masReciente != null) {
            ultimaModificacionDetectada = maxTime;
            enviarSkinArchivo(ultimoSeguidorActivo, masReciente);
        }
    }

    private void enviarSkinArchivo(UUID uuid, File file) {
        try {
            BufferedImage orig = ImageIO.read(file);
            if (orig == null) return;
            BufferedImage esc = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = esc.createGraphics();
            g.drawImage(orig, 0, 0, 64, 64, null);
            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(esc, "PNG", baos);
            byte[] data = baos.toByteArray();

            aplicarSkinRemota(uuid, data);
            MPSeguidorMod.network.sendToServer(new PacketMPSkinSync(uuid, data));
        } catch (Exception ignored) {}
    }

    public static class RenderSeguidorMP extends RenderSeguidor {
        public RenderSeguidorMP(RenderManager manager) {
            super(manager);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntitySeguidor entity) {
            if (entity != null) {
                UUID id = entity.getUniqueID();
                ResourceLocation rl = SKINS_POR_SEGUIDOR.get(id);
                if (rl != null) return rl;
                if (!PETICIONES_ENVIADAS.contains(id)) {
                    PETICIONES_ENVIADAS.add(id);
                    MPSeguidorMod.network.sendToServer(PacketMPSkinSync.pedirSkin(id));
                }
            }
            return super.getEntityTexture(entity);
        }
    }
}
