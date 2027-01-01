package com.mpseguidorpro.mod; 
 
import com.seguidorpro.mod.SeguidorMod; 
import com.seguidorpro.mod.entity.EntitySeguidor; 
import net.minecraft.entity.Entity; 
import net.minecraft.entity.EntityLivingBase; 
import net.minecraft.entity.player.EntityPlayer; 
import net.minecraft.entity.player.EntityPlayerMP; 
import net.minecraft.nbt.NBTTagCompound; 
import net.minecraft.world.World; 
import net.minecraftforge.common.MinecraftForge; 
import net.minecraftforge.event.entity.living.LivingEvent; 
import net.minecraftforge.event.entity.living.LivingHurtEvent; 
import net.minecraftforge.event.entity.player.AttackEntityEvent; 
import net.minecraftforge.event.entity.player.PlayerEvent; 
import net.minecraftforge.fml.common.Mod; 
import net.minecraftforge.fml.common.Mod.EventHandler; 
import net.minecraftforge.fml.common.SidedProxy; 
import net.minecraftforge.fml.common.event.FMLInitializationEvent; 
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent; 
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent; 
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent; 
import net.minecraftforge.fml.common.network.NetworkRegistry; 
import net.minecraftforge.fml.common.network.simpleimpl.IMessage; 
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler; 
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext; 
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper; 
import net.minecraftforge.fml.relauncher.Side; 
import java.io.File; 
import java.nio.file.Files; 
import java.util.List; 
import java.util.UUID; 
 
@Mod(modid = "mpseguidorpro", name = "MP Seguidor Pro", version = "1.9.0", dependencies = "required-after:seguidorpro") 
public class MPSeguidorMod { 
    public static final String MODID = "mpseguidorpro"; 
    public static final String NAME = "MP Seguidor Pro"; 
    public static final String VERSION = "1.9.0"; 
 
    @SidedProxy(clientSide = "com.mpseguidorpro.mod.MPSeguidorClient", serverSide = "com.mpseguidorpro.mod.MPSeguidorMod$ServerProxy") 
    public static ServerProxy proxy; 
    public static SimpleNetworkWrapper network; 
 
    @EventHandler 
    public void preInit(FMLPreInitializationEvent event) { 
        MinecraftForge.EVENT_BUS.register(this); 
        network = NetworkRegistry.INSTANCE.newSimpleChannel("mpseguidorpro"); 
        network.registerMessage(PacketMPSkinSync.Handler.class, PacketMPSkinSync.class, 1, Side.SERVER); 
        network.registerMessage(PacketMPSkinSync.Handler.class, PacketMPSkinSync.class, 2, Side.CLIENT); 
        proxy.preInit(); 
    } 
 
    @EventHandler 
    public void init(FMLInitializationEvent event) { 
        try { 
            Class<?> pktClass = Class.forName("com.seguidorpro.mod.network.PacketAbrirSkinAlInvocar"); 
            SeguidorMod.network.registerMessage(new IMessageHandler() { 
                @Override public IMessage onMessage(IMessage message, MessageContext ctx) { return null; } 
            }, (Class) pktClass, 50, Side.CLIENT); 
        } catch (Exception ignored) {} 
        proxy.init(); 
    } 
 
    public static void guardarSkinEnMundo(World world, UUID duenoUUID, UUID seguidorUUID, byte[] bytes) { 
        if (world == null || duenoUUID == null || seguidorUUID == null || bytes == null || bytes.length == 0) return; 
        try { 
            File worldDir = world.getSaveHandler().getWorldDirectory(); 
            File carpetaJugador = new File(new File(worldDir, "SKINSEGUIDOR"), duenoUUID.toString()); 
            if (!carpetaJugador.exists()) carpetaJugador.mkdirs(); 
            File archivoSkin = new File(carpetaJugador, seguidorUUID.toString() + ".png"); 
            Files.write(archivoSkin.toPath(), bytes); 
        } catch (Exception e) { e.printStackTrace(); } 
    } 
 
    public static byte[] leerSkinEnMundo(World world, UUID duenoUUID, UUID seguidorUUID) { 
        if (world == null || seguidorUUID == null) return null; 
        try { 
            File worldDir = world.getSaveHandler().getWorldDirectory(); 
            File baseDir = new File(worldDir, "SKINSEGUIDOR"); 
            if (!baseDir.exists()) return null; 
            if (duenoUUID != null) { 
                File exacto = new File(new File(baseDir, duenoUUID.toString()), seguidorUUID.toString() + ".png"); 
                if (exacto.exists()) return Files.readAllBytes(exacto.toPath()); 
            } 
            File[] carpetasJugadores = baseDir.listFiles(); 
            if (carpetasJugadores != null) { 
                for (File carpeta : carpetasJugadores) { 
                    if (carpeta.isDirectory()) { 
                        File candidato = new File(carpeta, seguidorUUID.toString() + ".png"); 
                        if (candidato.exists()) return Files.readAllBytes(candidato.toPath()); 
                    } 
                } 
            } 
        } catch (Exception ignored) {} 
        return null; 
    } 
 
    @SubscribeEvent 
    public void alAtacarJugador(AttackEntityEvent event) { 
        EntityPlayer jugador = event.getEntityPlayer(); 
        if (jugador == null || jugador.world.isRemote || !(event.getTarget() instanceof EntityLivingBase)) return; 
        EntityLivingBase objetivo = (EntityLivingBase) event.getTarget(); 
        if (!objetivo.isEntityAlive() || objetivo == jugador) return; 
        if (objetivo instanceof EntitySeguidor && ((EntitySeguidor) objetivo).esDueno(jugador)) return; 
        List<EntitySeguidor> seguidores = jugador.world.getEntitiesWithinAABB(EntitySeguidor.class, jugador.getEntityBoundingBox().grow(24.0D, 12.0D, 24.0D)); 
        for (EntitySeguidor seg : seguidores) { 
            if (seg.isEntityAlive() && seg.esDueno(jugador)) seg.setAttackTarget(objetivo); 
        } 
    } 
 
    @SubscribeEvent 
    public void alRecibirDanoJugador(LivingHurtEvent event) { 
        if (event.getEntityLiving().world.isRemote || !(event.getEntityLiving() instanceof EntityPlayer)) return; 
        Entity atacante = event.getSource().getTrueSource(); 
        if (!(atacante instanceof EntityLivingBase) || atacante == event.getEntityLiving()) return; 
        EntityPlayer jugador = (EntityPlayer) event.getEntityLiving(); 
        EntityLivingBase agresor = (EntityLivingBase) atacante; 
        List<EntitySeguidor> seguidores = jugador.world.getEntitiesWithinAABB(EntitySeguidor.class, jugador.getEntityBoundingBox().grow(24.0D, 12.0D, 24.0D)); 
        for (EntitySeguidor seg : seguidores) { 
            if (seg.isEntityAlive() && seg.esDueno(jugador) && seg != agresor) seg.setAttackTarget(agresor); 
        } 
    } 
 
    @SubscribeEvent 
    public void alActualizarSeguidor(LivingEvent.LivingUpdateEvent event) { 
        if (event.getEntityLiving() instanceof EntitySeguidor) SeguidorAIAddon.actualizarSeguidor((EntitySeguidor) event.getEntityLiving()); 
    } 
 
    @SubscribeEvent 
    public void alEntrarJugador(PlayerLoggedInEvent event) { 
        if (event.player.world.isRemote || !(event.player instanceof EntityPlayerMP)) return; 
        EntityPlayerMP mp = (EntityPlayerMP) event.player; 
        World world = mp.getServerWorld(); 
        File baseDir = new File(world.getSaveHandler().getWorldDirectory(), "SKINSEGUIDOR"); 
        if (!baseDir.exists()) return; 
        File[] carpetas = baseDir.listFiles(); 
        if (carpetas != null) { 
            for (File carpetaJugador : carpetas) { 
                if (carpetaJugador.isDirectory()) { 
                    try { 
                        UUID duenoId = UUID.fromString(carpetaJugador.getName()); 
                        File[] archivos = carpetaJugador.listFiles(); 
                        if (archivos != null) { 
                            for (File png : archivos) { 
                                if (png.isFile() && png.getName().endsWith(".png")) { 
                                    UUID segId = UUID.fromString(png.getName().replace(".png", "")); 
                                    byte[] data = Files.readAllBytes(png.toPath()); 
                                    network.sendTo(new PacketMPSkinSync(duenoId, segId, data), mp); 
                                } 
                            } 
                        } 
                    } catch (Exception ignored) {} 
                } 
            } 
        } 
    } 
 
    @SubscribeEvent 
    public void alEmpezarTracking(PlayerEvent.StartTracking event) { 
        if (event.getEntityPlayer().world.isRemote || !(event.getTarget() instanceof EntitySeguidor) || !(event.getEntityPlayer() instanceof EntityPlayerMP)) return; 
        EntitySeguidor seg = (EntitySeguidor) event.getTarget(); 
        NBTTagCompound tag = new NBTTagCompound(); 
        seg.writeToNBT(tag); 
        UUID duenoId = null; 
        try { if (!tag.getString("DuenoUUID").isEmpty()) duenoId = UUID.fromString(tag.getString("DuenoUUID")); } catch (Exception ignored) {} 
        byte[] data = leerSkinEnMundo(seg.world, duenoId, seg.getUniqueID()); 
        if (data != null && data.length > 0) network.sendTo(new PacketMPSkinSync(duenoId, seg.getUniqueID(), data), (EntityPlayerMP) event.getEntityPlayer()); 
    } 
 
    public static class ServerProxy { public void preInit() {} public void init() {} } 
} 
