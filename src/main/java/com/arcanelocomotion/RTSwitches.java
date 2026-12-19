package com.arcanelocomotion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Startup switches (config/arcanelocomotion-startup.toml), read once before anything registers. A part that is off
 * registers nothing: no block, item, entity or block entity, and every recipe, loot table, tag entry and data map entry
 * naming one of its ids is skipped. A compat switch that is off treats that mod as absent for this mod's content.
 */
public final class RTSwitches {
    public static final ModConfigSpec SPEC;
    private static final Map<String, ModConfigSpec.BooleanValue> SWITCHES = new LinkedHashMap<>();
    /** Every mod with a compat switch: the mods named in banded_metals.json and plating_metals.json, plus JEI. */
    public static final List<String> COMPAT_MODS = compatMods();

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Items, carts and machines. Changes apply after a restart.").push("features");
        define(b, "crowbars", "Thaumium and Void Metal crowbars");
        define(b, "steam_locomotive", "Thaumic steam locomotive");
        define(b, "aura_locomotive", "Aura locomotive");
        define(b, "essentia_tank_cart", "Essentia tank cart");
        define(b, "eldritch_line", "Eldritch rail and eldritch cart");
        define(b, "arcane_booster_track", "Arcane booster track");
        define(b, "spectral_rail", "Spectral rail rod and the rails it lays");
        define(b, "essentia_loader", "Essentia loader");
        define(b, "rune_signal", "Rune signal");
        define(b, "golem_station", "Golem station");
        b.pop();
        b.comment("Building blocks, each with slab, stairs and wall. Changes apply after a restart.").push("blocks");
        define(b, "plating", "Riveted and tread plating: arcane steel, void steel and every plating metal");
        define(b, "stone_bricks", "Runed abyssal and quarried bricks, and the nine Railcraft stone colours, plain and runed");
        define(b, "greatwood_sleepers", "Greatwood sleepers");
        define(b, "banded_bricks", "Metal banded bricks");
        b.pop();
        b.comment("Support for other mods. Off leaves out the blocks and recipes made for that mod even when it is installed. "
                + "Changes apply after a restart.").push("compat");
        for (String mod : COMPAT_MODS) {
            define(b, "compat." + mod, mod, "Content for " + mod);
        }
        b.pop();
        SPEC = b.build();
    }

    private RTSwitches() {
    }

    private static void define(ModConfigSpec.Builder b, String name, String what) {
        define(b, name, name, what);
    }

    private static void define(ModConfigSpec.Builder b, String key, String name, String what) {
        SWITCHES.put(key, b.comment(what).define(name, true));
    }

    /** Whether a feature or block group is on. */
    public static boolean on(String group) {
        ModConfigSpec.BooleanValue value = SWITCHES.get(group);
        if (value == null) {
            throw new IllegalArgumentException("No switch named " + group);
        }
        return !SPEC.isLoaded() || value.get();
    }

    /** Whether the mod is loaded and its compat switch, if it has one, is on. */
    public static boolean compat(String mod) {
        if (!ModList.get().isLoaded(mod)) {
            return false;
        }
        ModConfigSpec.BooleanValue value = SWITCHES.get("compat." + mod);
        return value == null || !SPEC.isLoaded() || value.get();
    }

    /** Whether every switch is on, as the game tests expect. */
    public static boolean allOn() {
        return SWITCHES.values().stream().allMatch(v -> !SPEC.isLoaded() || v.get());
    }

    private static List<String> compatMods() {
        TreeSet<String> mods = new TreeSet<>(List.of("fieldframe", "jei"));
        for (String table : List.of("/banded_metals.json", "/plating_metals.json")) {
            try (var in = RTSwitches.class.getResourceAsStream(table)) {
                for (JsonElement e : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray()) {
                    JsonObject row = e.getAsJsonObject();
                    if (row.has("mod") && !row.get("mod").isJsonNull()) {
                        mods.add(row.get("mod").getAsString());
                    }
                    if (row.has("also")) {
                        row.getAsJsonArray("also").forEach(m -> mods.add(m.getAsString()));
                    }
                }
            } catch (java.io.IOException | NullPointerException ex) {
                throw new IllegalStateException(table + " is missing", ex);
            }
        }
        return List.copyOf(mods);
    }
}
