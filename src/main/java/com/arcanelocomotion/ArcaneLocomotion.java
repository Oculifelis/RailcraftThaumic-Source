package com.arcanelocomotion;

import com.arcanelocomotion.gametest.RTGameTests;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import com.mojang.logging.LogUtils;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Railcraft Reborn x Thaumaturge integration, a new take on the Thaumcraft module that Railcraft 1.7.10 shipped:
 * Thaumium and Void Metal crowbars, a Railcraft research tab, aspects on Railcraft items and carts (all datapack JSON),
 * and the essentia-fired steam locomotive the old module never finished.
 */
@Mod(ArcaneLocomotion.MODID)
public final class ArcaneLocomotion {
    public static final String MODID = "arcanelocomotion";
    public static final Logger LOG = LogUtils.getLogger();

    public ArcaneLocomotion(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, RTConfig.SPEC);
        // Startup switches load here, before RTRegistry decides what to register.
        container.registerConfig(ModConfig.Type.STARTUP, RTSwitches.SPEC);
        RTConditions.register(modBus);
        RTRegistry.register(modBus);
        RTDataMaps.register(modBus);
        if (RTSwitches.allOn()) {
            RTGameTests.register(modBus);
        }
        modBus.addListener(ArcaneLocomotion::capabilities);
        modBus.addListener(ArcaneLocomotion::packs);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        if (RTRegistry.ESSENTIA_LOADER_BE.isBound()) {
            event.registerBlockEntity(EssentiaCapabilities.TRANSPORT, RTRegistry.ESSENTIA_LOADER_BE.get(), (be, dir) -> be);
        }
        if (RTRegistry.ARCANE_BOOSTER_BE.isBound()) {
            event.registerBlockEntity(EssentiaCapabilities.TRANSPORT, RTRegistry.ARCANE_BOOSTER_BE.get(), (be, dir) -> be);
        }
        if (RTRegistry.GOLEM_STATION_BE.isBound()) {
            event.registerBlockEntity(Capabilities.Item.BLOCK, RTRegistry.GOLEM_STATION_BE.get(), (be, dir) -> be.handler());
        }
    }

    /** Banded bricks of metals that Metallurgy also makes take Metallurgy's colours while it is loaded and both options are on. */
    private static void packs(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES || !RTSwitches.compat("metallurgy") || !RTConfig.metallurgyTint()) {
            return;
        }
        event.addPackFinders(Identifier.fromNamespaceAndPath(MODID, "resourcepacks/metallurgy_tint"), PackType.CLIENT_RESOURCES,
                Component.literal("Metallurgy metal colours"), PackSource.BUILT_IN, true, Pack.Position.TOP);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
