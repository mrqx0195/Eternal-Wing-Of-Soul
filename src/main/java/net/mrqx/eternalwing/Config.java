package net.mrqx.eternalwing;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber
public class Config {
    public static final ForgeConfigSpec COMMON_CONFIG;
    public static final ForgeConfigSpec.LongValue WING_INVALID_TIME;
    public static final ForgeConfigSpec.ConfigValue<List<?>> WING_INVALID_ENTITY_LIST;

    static {
        ForgeConfigSpec.Builder commonBuilder = new ForgeConfigSpec.Builder();
        commonBuilder.push("EternalWing settings");

        WING_INVALID_TIME = commonBuilder
                .defineInRange("wing_invalid_time", 600L, 1, Long.MAX_VALUE);
        WING_INVALID_ENTITY_LIST = commonBuilder
                .defineListAllowEmpty(List.of("wing_invalid_entity_list"),
                        List.of("minecraft:ender_dragon", "minecraft:wither"),
                        it -> it instanceof String);

        commonBuilder.pop();
        COMMON_CONFIG = commonBuilder.build();
    }


    public static final List<ResourceLocation> WING_INVALID_TIME_RES_LIST = new ArrayList<>();

    @SubscribeEvent
    public static void onServerStartingEvent(ServerStartingEvent event) {
        WING_INVALID_TIME_RES_LIST.clear();
        WING_INVALID_ENTITY_LIST.get().forEach(id -> WING_INVALID_TIME_RES_LIST.add(new ResourceLocation((String) id)));
    }
}
