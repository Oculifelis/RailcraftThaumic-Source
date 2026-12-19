package com.arcanelocomotion;

import com.arcanelocomotion.block.ArcaneBoosterBlockEntity;
import com.arcanelocomotion.block.ArcaneBoosterRailBlock;
import com.arcanelocomotion.block.EldritchRailBlock;
import com.arcanelocomotion.block.EssentiaLoaderBlock;
import com.arcanelocomotion.block.EssentiaLoaderBlockEntity;
import com.arcanelocomotion.block.GolemStationBlock;
import com.arcanelocomotion.block.GolemStationBlockEntity;
import com.arcanelocomotion.block.RuneSignalBlock;
import com.arcanelocomotion.block.RuneSignalBlockEntity;
import com.arcanelocomotion.block.SpectralRailBlock;
import com.arcanelocomotion.entity.AuraLocomotive;
import com.arcanelocomotion.entity.EldritchCart;
import com.arcanelocomotion.entity.EssentiaTankCart;
import com.arcanelocomotion.entity.ThaumicSteamLocomotive;
import com.arcanelocomotion.item.BoilerEssentia;
import com.arcanelocomotion.item.SelfRepair;
import com.arcanelocomotion.item.SpectralRailRodItem;
import com.arcanelocomotion.item.ThaumicCrowbarItem;
import com.arcanelocomotion.item.ThaumicLocomotiveItem;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.content.equipment.GearWarp;
import com.leclowndu93150.thaumaturge.content.equipment.TTMaterials;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import mods.railcraft.tags.RailcraftTags;
import mods.railcraft.world.item.CartItem;
import mods.railcraft.world.item.LocomotiveItem;
import mods.railcraft.world.item.component.LocomotiveColorComponent;
import mods.railcraft.world.item.component.LocomotiveWhistlePitchComponent;
import mods.railcraft.world.item.component.RailcraftDataComponents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RTRegistry {
    private static final String MODID = ArcaneLocomotion.MODID;

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    /** Every item for the creative tab, in order. */
    private static final List<Supplier<? extends Item>> TAB_ITEMS = new ArrayList<>();

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SelfRepair>> SELF_REPAIR = holder("crowbars", Registries.DATA_COMPONENT_TYPE, "self_repair", () -> COMPONENTS.registerComponentType("self_repair",
            b -> b.persistent(SelfRepair.CODEC).networkSynchronized(SelfRepair.STREAM_CODEC)));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BoilerEssentia>> BOILER_ESSENTIA = holder("steam_locomotive", Registries.DATA_COMPONENT_TYPE, "boiler_essentia", () -> COMPONENTS.registerComponentType("boiler_essentia",
            b -> b.persistent(BoilerEssentia.CODEC).networkSynchronized(BoilerEssentia.STREAM_CODEC)));
    /** The essentia an essentia tank cart item carries. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AspectInstance>> CART_ESSENTIA = holder("essentia_tank_cart", Registries.DATA_COMPONENT_TYPE, "cart_essentia", () -> COMPONENTS.registerComponentType("cart_essentia",
            b -> b.persistent(AspectInstance.CODEC).networkSynchronized(AspectInstance.STREAM_CODEC)));

    // Same handling values as Railcraft Reborn's steel and diamond crowbars, on Thaumaturge's tool materials.
    public static final DeferredItem<ThaumicCrowbarItem> THAUMIUM_CROWBAR = item("crowbars", "thaumium_crowbar", () -> tab(ITEMS.register("thaumium_crowbar", () -> new ThaumicCrowbarItem(TTMaterials.TOOL_THAUMIUM,
            new Item.Properties().attributes(DiggerItem.createAttributes(TTMaterials.TOOL_THAUMIUM, 2.5f, -2.6f))))));
    public static final DeferredItem<ThaumicCrowbarItem> VOID_CROWBAR = item("crowbars", "void_crowbar", () -> tab(ITEMS.register("void_crowbar", () -> new ThaumicCrowbarItem(TTMaterials.TOOL_VOID,
            GearWarp.with(new Item.Properties().attributes(DiggerItem.createAttributes(TTMaterials.TOOL_VOID, 2.5f, -2.4f))
                    .rarity(Rarity.UNCOMMON), 1)
                    .component(SELF_REPAIR, new SelfRepair(20, 1))))));

    public static final DeferredHolder<EntityType<?>, EntityType<ThaumicSteamLocomotive>> THAUMIC_STEAM_LOCOMOTIVE = holder("steam_locomotive", Registries.ENTITY_TYPE, "thaumic_steam_locomotive", () -> ENTITIES.register("thaumic_steam_locomotive",
            () -> EntityType.Builder.<ThaumicSteamLocomotive>of(ThaumicSteamLocomotive::new, MobCategory.MISC)
                    .clientTrackingRange(256).updateInterval(2).sized(0.98f, 1f)
                    .build(MODID + ":thaumic_steam_locomotive")));
    public static final DeferredItem<ThaumicLocomotiveItem> THAUMIC_STEAM_LOCOMOTIVE_ITEM = item("steam_locomotive", "thaumic_steam_locomotive", () -> tab(ITEMS.register("thaumic_steam_locomotive",
            () -> new ThaumicLocomotiveItem(ThaumicSteamLocomotive::create, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
                    .component(RailcraftDataComponents.LOCOMOTIVE_COLOR, new LocomotiveColorComponent(DyeColor.PURPLE, DyeColor.BLACK))
                    .component(RailcraftDataComponents.LOCOMOTIVE_WHISTLE_PITCH, LocomotiveWhistlePitchComponent.NO_WHISTLE)))));

    // --- Carts and the aura locomotive ---

    public static final DeferredHolder<EntityType<?>, EntityType<EssentiaTankCart>> ESSENTIA_TANK_CART = holder("essentia_tank_cart", Registries.ENTITY_TYPE, "essentia_tank_cart", () -> ENTITIES.register("essentia_tank_cart",
            () -> EntityType.Builder.<EssentiaTankCart>of(EssentiaTankCart::new, MobCategory.MISC)
                    .clientTrackingRange(8).sized(0.98f, 0.7f)
                    .build(MODID + ":essentia_tank_cart")));
    public static final DeferredItem<CartItem> ESSENTIA_TANK_CART_ITEM = item("essentia_tank_cart", "essentia_tank_cart", () -> tab(ITEMS.register("essentia_tank_cart",
            () -> new CartItem(EssentiaTankCart::create, new Item.Properties().stacksTo(1)))));

    public static final DeferredHolder<EntityType<?>, EntityType<AuraLocomotive>> AURA_LOCOMOTIVE = holder("aura_locomotive", Registries.ENTITY_TYPE, "aura_locomotive", () -> ENTITIES.register("aura_locomotive",
            () -> EntityType.Builder.<AuraLocomotive>of(AuraLocomotive::new, MobCategory.MISC)
                    .clientTrackingRange(256).updateInterval(2).sized(0.98f, 1f)
                    .build(MODID + ":aura_locomotive")));
    public static final DeferredItem<LocomotiveItem> AURA_LOCOMOTIVE_ITEM = item("aura_locomotive", "aura_locomotive", () -> tab(ITEMS.register("aura_locomotive",
            () -> new LocomotiveItem(AuraLocomotive::create, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
                    .component(RailcraftDataComponents.LOCOMOTIVE_COLOR, new LocomotiveColorComponent(DyeColor.CYAN, DyeColor.WHITE))
                    .component(RailcraftDataComponents.LOCOMOTIVE_WHISTLE_PITCH, LocomotiveWhistlePitchComponent.NO_WHISTLE)))));

    public static final DeferredHolder<EntityType<?>, EntityType<EldritchCart>> ELDRITCH_CART = holder("eldritch_line", Registries.ENTITY_TYPE, "eldritch_cart", () -> ENTITIES.register("eldritch_cart",
            () -> EntityType.Builder.<EldritchCart>of(EldritchCart::new, MobCategory.MISC)
                    .clientTrackingRange(8).sized(0.98f, 0.7f).fireImmune()
                    .build(MODID + ":eldritch_cart")));
    public static final DeferredItem<CartItem> ELDRITCH_CART_ITEM = item("eldritch_line", "eldritch_cart", () -> tab(ITEMS.register("eldritch_cart",
            () -> new CartItem(EldritchCart::create, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant()))));

    // --- Blocks ---

    public static final DeferredBlock<EssentiaLoaderBlock> ESSENTIA_LOADER = blockIn("essentia_loader", "essentia_loader", () -> block("essentia_loader", EssentiaLoaderBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5f)));
    public static final DeferredBlock<RuneSignalBlock> RUNE_SIGNAL = blockIn("rune_signal", "rune_signal", () -> block("rune_signal", RuneSignalBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).lightLevel(s -> s.getValue(RuneSignalBlock.POWERED) ? 7 : 0)));
    public static final DeferredBlock<GolemStationBlock> GOLEM_STATION = blockIn("golem_station", "golem_station", () -> block("golem_station", GolemStationBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.5f)));
    public static final DeferredBlock<ArcaneBoosterRailBlock> ARCANE_BOOSTER_TRACK = blockIn("arcane_booster_track", "arcane_booster_track", () -> block("arcane_booster_track", ArcaneBoosterRailBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.POWERED_RAIL)));
    public static final DeferredBlock<EldritchRailBlock> ELDRITCH_RAIL = blockIn("eldritch_line", "eldritch_rail", () -> block("eldritch_rail", EldritchRailBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL).sound(SoundType.METAL)));
    /** Laid only by the Spectral Rail Rod, so it has no item. */
    public static final DeferredBlock<SpectralRailBlock> SPECTRAL_RAIL = blockIn("spectral_rail", "spectral_rail", () -> BLOCKS.registerBlock("spectral_rail", SpectralRailBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL).noLootTable().noOcclusion().lightLevel(s -> 7)
                    .sound(SoundType.AMETHYST).pushReaction(PushReaction.DESTROY).instabreak()));

    public static final DeferredItem<SpectralRailRodItem> SPECTRAL_RAIL_ROD = item("spectral_rail", "spectral_rail_rod", () -> tab(ITEMS.register("spectral_rail_rod",
            () -> new SpectralRailRodItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)))));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EssentiaLoaderBlockEntity>> ESSENTIA_LOADER_BE = holder("essentia_loader", Registries.BLOCK_ENTITY_TYPE, "essentia_loader", () -> BLOCK_ENTITIES.register("essentia_loader",
            () -> BlockEntityType.Builder.of(EssentiaLoaderBlockEntity::new, ESSENTIA_LOADER.get()).build(null)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RuneSignalBlockEntity>> RUNE_SIGNAL_BE = holder("rune_signal", Registries.BLOCK_ENTITY_TYPE, "rune_signal", () -> BLOCK_ENTITIES.register("rune_signal",
            () -> BlockEntityType.Builder.of(RuneSignalBlockEntity::new, RUNE_SIGNAL.get()).build(null)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GolemStationBlockEntity>> GOLEM_STATION_BE = holder("golem_station", Registries.BLOCK_ENTITY_TYPE, "golem_station", () -> BLOCK_ENTITIES.register("golem_station",
            () -> BlockEntityType.Builder.of(GolemStationBlockEntity::new, GOLEM_STATION.get()).build(null)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArcaneBoosterBlockEntity>> ARCANE_BOOSTER_BE = holder("arcane_booster_track", Registries.BLOCK_ENTITY_TYPE, "arcane_booster_track", () -> BLOCK_ENTITIES.register("arcane_booster_track",
            () -> BlockEntityType.Builder.of(ArcaneBoosterBlockEntity::new, ARCANE_BOOSTER_TRACK.get()).build(null)));

    // --- Decorative sets: block, slab, stairs, wall ---

    public record DecoSet(String name, DeferredBlock<Block> block, DeferredBlock<SlabBlock> slab, DeferredBlock<StairBlock> stairs,
            DeferredBlock<WallBlock> wall) {
    }

    public static final List<DecoSet> DECO = decoSets();

    /** Riveted plating and tread plating for each plain metal in plating_metals.json (Railcraft's steel, bronze, brass, zinc,
     *  and Metallurgy's metals, those registered only when Metallurgy is loaded and its compat switch is on). */
    public static final List<DecoSet> PLATING = platingSets();

    /** One banded brick set per metal in banded_metals.json, registered only when the metal's source mod is loaded and its compat switch is on. */
    public static final List<DecoSet> BANDED = bandedSets();

    /** The id suffixes of one decorative set: block, slab, stairs, wall. */
    public static final List<String> DECO_PARTS = List.of("", "_slab", "_stairs", "_wall");

    /** Ids that left the mod, each read as the block that replaced it. removed_ids.json maps an old set name to the new one;
     *  the block, slab, stairs and wall of the set are aliased in the block and item registries, so old worlds and
     *  inventories load them as the new blocks with their slab, stair and wall states. */
    public static final Map<String, String> REMOVED_IDS = removedIds();

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TAB_ITEMS.isEmpty()
            ? DeferredHolder.create(Registries.CREATIVE_MODE_TAB, ArcaneLocomotion.id("main"))
            : TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.arcanelocomotion"))
            .icon(() -> new ItemStack(TAB_ITEMS.get(0).get()))
            .displayItems((params, out) -> TAB_ITEMS.forEach(i -> out.accept(i.get())))
            .build());

    private RTRegistry() {
    }

    private static <T extends Supplier<? extends Item>> T tab(T item) {
        TAB_ITEMS.add(item);
        return item;
    }

    private static <B extends Block> DeferredBlock<B> block(String name, Function<BlockBehaviour.Properties, B> ctor,
            Supplier<BlockBehaviour.Properties> props) {
        DeferredBlock<B> block = BLOCKS.registerBlock(name, ctor, props.get());
        tab(ITEMS.registerSimpleBlockItem(name, block));
        return block;
    }

    private static List<DecoSet> decoSets() {
        List<DecoSet> sets = new ArrayList<>();
        add(sets, "plating", "arcane_steel_plating", Blocks.IRON_BLOCK);
        add(sets, "plating", "void_steel_plating", Blocks.IRON_BLOCK);
        add(sets, "greatwood_sleepers", "greatwood_sleepers", Blocks.OAK_PLANKS);
        add(sets, "stone_bricks", "runed_abyssal_bricks", Blocks.DEEPSLATE_BRICKS);
        add(sets, "stone_bricks", "runed_quarried_bricks", Blocks.STONE_BRICKS);
        add(sets, "banded_bricks", "thaumium_banded_bricks", Blocks.STONE_BRICKS);
        // tread plate, the second look of each plating
        add(sets, "plating", "arcane_steel_tread_plating", Blocks.IRON_BLOCK);
        add(sets, "plating", "void_steel_tread_plating", Blocks.IRON_BLOCK);
        // the nine old Railcraft stone colours, each plain and runed
        add(sets, "stone_bricks", "bleached_bone_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "runed_bleached_bone_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "bloodstained_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "runed_bloodstained_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "frostbound_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "runed_frostbound_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "infernal_bricks", Blocks.NETHER_BRICKS);
        add(sets, "stone_bricks", "runed_infernal_bricks", Blocks.NETHER_BRICKS);
        add(sets, "stone_bricks", "jaded_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "runed_jaded_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "nether_stone_bricks", Blocks.NETHER_BRICKS);
        add(sets, "stone_bricks", "runed_nether_stone_bricks", Blocks.NETHER_BRICKS);
        add(sets, "stone_bricks", "red_nether_stone_bricks", Blocks.NETHER_BRICKS);
        add(sets, "stone_bricks", "runed_red_nether_stone_bricks", Blocks.NETHER_BRICKS);
        add(sets, "stone_bricks", "pearlized_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "runed_pearlized_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "sandy_bricks", Blocks.STONE_BRICKS);
        add(sets, "stone_bricks", "runed_sandy_bricks", Blocks.STONE_BRICKS);
        return List.copyOf(sets);
    }

    private static void add(List<DecoSet> sets, String group, String name, Block like) {
        if (RTSwitches.on(group)) {
            sets.add(deco(name, like));
        }
    }

    /** The decorative set of that name, if its group is on. */
    public static Optional<DecoSet> decoSet(String name) {
        return DECO.stream().filter(d -> d.name().equals(name)).findFirst();
    }

    private static <T extends Item> DeferredItem<T> item(String group, String name, Supplier<DeferredItem<T>> make) {
        return RTSwitches.on(group) ? make.get() : DeferredItem.createItem(ArcaneLocomotion.id(name));
    }

    private static <B extends Block> DeferredBlock<B> blockIn(String group, String name, Supplier<DeferredBlock<B>> make) {
        return RTSwitches.on(group) ? make.get() : DeferredBlock.createBlock(ArcaneLocomotion.id(name));
    }

    /** A switched-off part gets an unbound holder: nothing registers, and isBound() reports false. */
    private static <R, T extends R> DeferredHolder<R, T> holder(String group, ResourceKey<? extends Registry<R>> registry, String name,
            Supplier<DeferredHolder<R, T>> make) {
        return RTSwitches.on(group) ? make.get() : DeferredHolder.create(registry, ArcaneLocomotion.id(name));
    }

    private static List<DecoSet> platingSets() {
        List<DecoSet> sets = new ArrayList<>();
        if (!RTSwitches.on("plating")) {
            return List.of();
        }
        try (var in = RTRegistry.class.getResourceAsStream("/plating_metals.json")) {
            JsonArray rows = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement e : rows) {
                JsonObject row = e.getAsJsonObject();
                String id = row.get("id").getAsString();
                if (row.has("mod") && !row.get("mod").isJsonNull() && !RTSwitches.compat(row.get("mod").getAsString())) {
                    continue;
                }
                sets.add(deco(id + "_plating", Blocks.IRON_BLOCK));
                sets.add(deco(id + "_tread_plating", Blocks.IRON_BLOCK));
            }
        } catch (java.io.IOException | NullPointerException ex) {
            throw new IllegalStateException("plating_metals.json is missing", ex);
        }
        return List.copyOf(sets);
    }

    private static Map<String, String> removedIds() {
        Map<String, String> ids = new LinkedHashMap<>();
        try (var in = RTRegistry.class.getResourceAsStream("/removed_ids.json")) {
            JsonObject sets = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var e : sets.entrySet()) {
                for (String part : DECO_PARTS) {
                    ids.put(e.getKey() + part, e.getValue().getAsString() + part);
                }
            }
        } catch (java.io.IOException | NullPointerException ex) {
            throw new IllegalStateException("removed_ids.json is missing", ex);
        }
        return Collections.unmodifiableMap(ids);
    }

    private static List<DecoSet> bandedSets() {
        List<DecoSet> sets = new ArrayList<>();
        if (!RTSwitches.on("banded_bricks")) {
            return List.of();
        }
        try (var in = RTRegistry.class.getResourceAsStream("/banded_metals.json")) {
            JsonArray rows = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement e : rows) {
                JsonObject row = e.getAsJsonObject();
                String id = row.get("id").getAsString();
                if (id.equals("thaumium")) {
                    continue;
                }
                if (row.has("mod") && !row.get("mod").isJsonNull() && !RTSwitches.compat(row.get("mod").getAsString())) {
                    continue;
                }
                if (row.has("also") && !row.getAsJsonArray("also").asList().stream().allMatch(m -> RTSwitches.compat(m.getAsString()))) {
                    continue;
                }
                int light = row.has("light") ? row.get("light").getAsInt() : 0;
                sets.add(deco(id + "_banded_bricks", Blocks.STONE_BRICKS, light));
            }
        } catch (java.io.IOException ex) {
            throw new IllegalStateException("banded_metals.json is missing", ex);
        }
        return List.copyOf(sets);
    }

    private static DecoSet deco(String name, Block like) {
        return deco(name, like, 0);
    }

    private static DecoSet deco(String name, Block like, int light) {
        Supplier<BlockBehaviour.Properties> props = () -> light > 0
                ? BlockBehaviour.Properties.ofFullCopy(like).lightLevel(s -> light)
                : BlockBehaviour.Properties.ofFullCopy(like);
        DeferredBlock<Block> base = block(name, Block::new, props);
        DeferredBlock<SlabBlock> slab = block(name + "_slab", SlabBlock::new, props);
        DeferredBlock<StairBlock> stairs = block(name + "_stairs", p -> new StairBlock(base.get().defaultBlockState(), p), props);
        DeferredBlock<WallBlock> wall = block(name + "_wall", WallBlock::new, () -> props.get().forceSolidOn());
        return new DecoSet(name, base, slab, stairs, wall);
    }

    private static void oldIds(DeferredRegister<?> reg) {
        for (var holder : reg.getEntries()) {
            reg.addAlias(ResourceLocation.fromNamespaceAndPath("railcraftthaumic", holder.getId().getPath()), holder.getId());
        }
    }

    private static void aliasRemovedIds(DeferredRegister<?> reg) {
        REMOVED_IDS.forEach((from, to) -> reg.addAlias(ArcaneLocomotion.id(from), ArcaneLocomotion.id(to)));
    }

    static void register(IEventBus bus) {
        // Removed ids load as the ids that replaced them.
        if (RTSwitches.on("stone_bricks")) {
            aliasRemovedIds(BLOCKS);
            aliasRemovedIds(ITEMS);
        }
        // Worlds from before the rename (mod id railcraftthaumic) keep their things: alias every old id to the new one.
        oldIds(COMPONENTS);
        oldIds(ITEMS);
        oldIds(ENTITIES);
        oldIds(TABS);
        COMPONENTS.register(bus);
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
    }
}
