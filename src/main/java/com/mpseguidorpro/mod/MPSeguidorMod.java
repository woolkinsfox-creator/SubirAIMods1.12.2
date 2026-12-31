package com.mpseguidorpro.mod;

import com.seguidorpro.mod.entity.EntitySeguidor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.MinecraftForge;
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
    public static final String VERSION = "1.1.0";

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

    // 1. Contratacion segura sin crasheo en solitario y multijugador
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void alInteractuarConSeguidor(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != EnumHand.MAIN_HAND) return;
        if (!(event.getTarget() instanceof EntitySeguidor)) return;

        EntitySeguidor seg = (EntitySeguidor) event.getTarget();
        EntityPlayer player = event.getEntityPlayer();

        if (!tieneDuenoSeguro(seg)) {
            event.setCanceled(true);
            if (!event.getWorld().isRemote) {
                if (contratarSeguro(seg, player)) {
                    player.sendMessage(new TextComponentString("\u00a7a[Seguidor] \u00a7fHas contratado a este seguidor."));
                }
            }
        }
    }

    private boolean tieneDuenoSeguro(EntitySeguidor seg) {
        try {
            Method m = seg.getClass().getMethod("obtenerDueno");
            if (m.invoke(seg) != null) return true;
        } catch (Exception ignored) {}
        try {
            Method m2 = seg.getClass().getMethod("estaContratado");
            Object res = m2.invoke(seg);
            if (res instanceof Boolean && (Boolean) res) return true;
        } catch (Exception ignored) {}
        try {
            Method m3 = seg.getClass().getMethod("esContratado");
            Object res = m3.invoke(seg);
            if (res instanceof Boolean && (Boolean) res) return true;
        } catch (Exception ignored) {}
        NBTTagCompound tag = new NBTTagCompound();
        seg.writeToNBT(tag);
        return tag.getBoolean("Contratado") || !tag.getString("DuenoUUID").isEmpty() || !tag.getString("DuenoNombre").isEmpty();
    }

    private boolean contratarSeguro(EntitySeguidor seg, EntityPlayer player) {
        try {
            Method m = seg.getClass().getMethod("contratarPor", EntityPlayer.class);
            m.invoke(seg, player);
            return true;
        } catch (Exception ignored) {}
        try {
            NBTTagCompound tag = new NBTTagCompound();
            seg.writeToNBT(tag);
            tag.setBoolean("Contratado", true);
            tag.setString("DuenoUUID", player.getUniqueID().toString());
            tag.setString("DuenoNombre", player.getName());
            seg.readFromNBT(tag);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // 2. Defensa grupal: todos tus seguidores en 24 bloques atacan a quien te golpee
    @SubscribeEvent
    public void alRecibirDanoJugador(LivingHurtEvent event) {
        if (event.getEntityLiving().world.isRemote) return;
        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;
        Entity atacante = event.getSource().getTrueSource();
        if (!(atacante instanceof EntityLivingBase) || atacante == event.getEntityLiving()) return;

        EntityPlayer jugador = (EntityPlayer) event.getEntityLiving();
        EntityLivingBase agresor = (EntityLivingBase) atacante;
        List<EntitySeguidor> seguidores = jugador.world.getEntitiesWithinAABB(
            EntitySeguidor.class,
            jugador.getEntityBoundingBox().grow(24.0D, 12.0D, 24.0D)
        );

        for (EntitySeguidor seg : seguidores) {
            if (seg.isEntityAlive() && seg.esDueno(jugador) && seg != agresor) {
                seg.setAttackTarget(agresor);
            }
        }
    }

    // 3. Enviar skin guardada del mundo cuando otro jugador se acerca al seguidor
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

        public SkinWorldStorage() {
            super(DATA_NAME);
        }

        public SkinWorldStorage(String name) {
            super(name);
        }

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

        @Override
        public void readFromNBT(NBTTagCompound nbt) {
            this.skins.clear();
            NBTTagCompound mapTag = nbt.getCompoundTag("SkinsMap");
            for (String key : mapTag.getKeySet()) {
                try {
                    UUID id = UUID.fromString(key);
                    byte[] arr = mapTag.getByteArray(key);
                    if (arr.length > 0) this.skins.put(id, arr);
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
            return compound;
        }
    }
}
