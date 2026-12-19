package com.arcanelocomotion.client;

import com.arcanelocomotion.ArcaneLocomotion;
import com.arcanelocomotion.RTDataMaps;
import com.arcanelocomotion.RTRegistry;
import com.arcanelocomotion.item.SpectralRailRodItem;
import com.fundamentum.client.Tooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Detail lines for items, shown through Fundamentum's tooltip block so they fold behind "Hold [Shift] for details".
 * Numbers come from the code and the rail_tuning data map, so the text matches what the item does.
 */
@EventBusSubscriber(modid = ArcaneLocomotion.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class RTTooltips {
    private RTTooltips() {
    }

    @SubscribeEvent
    static void clientSetup(FMLClientSetupEvent event) {
        if (!RTRegistry.SPECTRAL_RAIL_ROD.isBound()) {
            return;
        }
        Tooltips.details((stack, lines) -> {
            if (!stack.is(RTRegistry.SPECTRAL_RAIL_ROD.get())) {
                return;
            }
            String vis = trim(SpectralRailRodItem.VIS_PER_RAIL / 100f);
            int seconds = Math.max(1, Math.round(RTDataMaps.rail(RTRegistry.SPECTRAL_RAIL.get()).lifetime() / 20f));
            lines.add(line("lay", SpectralRailRodItem.MAX_RAILS));
            lines.add(line("stop"));
            lines.add(line("cost", vis));
            lines.add(line("creative"));
            lines.add(line("fade", seconds));
        });
    }

    private static Component line(String key, Object... args) {
        return Component.translatable("tooltip.arcanelocomotion.spectral_rail_rod." + key, args).withStyle(ChatFormatting.GRAY);
    }

    private static String trim(float f) {
        return f == (int) f ? Integer.toString((int) f) : Float.toString(f);
    }
}
