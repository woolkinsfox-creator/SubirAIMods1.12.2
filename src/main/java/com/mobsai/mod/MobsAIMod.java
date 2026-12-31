package com.mobsai.mod;

import com.mobsai.mod.events.MobEventHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = MobsAIMod.MODID, name = MobsAIMod.NAME, version = MobsAIMod.VERSION)
public class MobsAIMod {
    public static final String MODID = "mobsai";
    public static final String NAME = "Mobs AI";
    public static final String VERSION = "3.1.0";

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new MobEventHandler());
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        System.out.println("Mobs AI 3.1.0 cargado correctamente.");
    }
}
