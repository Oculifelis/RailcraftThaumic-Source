package com.arcanelocomotion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Load conditions for the mod's own data, so recipes, loot tables and data map entries follow the startup switches.
 * {@code arcanelocomotion:registered} holds while every listed id (a path in this mod's namespace) is a registered block,
 * item or entity type. {@code arcanelocomotion:compat} holds while the mod is loaded and its compat switch is on.
 */
public final class RTConditions {
    private static final DeferredRegister<MapCodec<? extends ICondition>> CODECS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, ArcaneLocomotion.MODID);

    static {
        CODECS.register("registered", () -> Registered.CODEC);
        CODECS.register("compat", () -> Compat.CODEC);
    }

    private RTConditions() {
    }

    static void register(IEventBus bus) {
        CODECS.register(bus);
    }

    static boolean registered(String path) {
        var id = ArcaneLocomotion.id(path);
        return BuiltInRegistries.ITEM.containsKey(id) || BuiltInRegistries.BLOCK.containsKey(id) || BuiltInRegistries.ENTITY_TYPE.containsKey(id);
    }

    public record Registered(List<String> ids) implements ICondition {
        public static final MapCodec<Registered> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.listOf().fieldOf("ids").forGetter(Registered::ids)).apply(i, Registered::new));

        @Override
        public boolean test(IContext context) {
            return ids.stream().allMatch(RTConditions::registered);
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }
    }

    public record Compat(String modid) implements ICondition {
        public static final MapCodec<Compat> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.fieldOf("modid").forGetter(Compat::modid)).apply(i, Compat::new));

        @Override
        public boolean test(IContext context) {
            return RTSwitches.compat(modid);
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }
    }
}
