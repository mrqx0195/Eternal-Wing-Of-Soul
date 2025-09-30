package net.mrqx.eternalwing;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Targeting;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

@Mod.EventBusSubscriber
public class ItemEternalWing extends Item implements ICurioItem {
    public static final String WING_OF_SOUL_KEY = "mrqxEternalWingOfSoul";
    public static final String WING_OF_SOUL_BOSS_TICK_KEY = "mrqxEternalWingOfSoulBossTick";
    public static final String WING_OF_SOUL_BOSS_UUID_KEY = "mrqxEternalWingOfSoulBossUuid";

    public ItemEternalWing() {
        super(new Properties().rarity(Rarity.EPIC));
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        if (slotContext.entity() instanceof Player player) {
            player.getPersistentData().putBoolean(WING_OF_SOUL_KEY, true);
            player.getPersistentData().putLong(WING_OF_SOUL_BOSS_TICK_KEY, 0);
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (slotContext.entity() instanceof ServerPlayer serverPlayer) {
            Abilities abilities = new Abilities();
            serverPlayer.gameMode.getGameModeForPlayer().updatePlayerAbilities(abilities);
            if (!abilities.mayfly) {
                serverPlayer.getAbilities().mayfly = false;
                serverPlayer.getAbilities().flying = false;
                serverPlayer.onUpdateAbilities();
            }
            serverPlayer.getPersistentData().putBoolean(WING_OF_SOUL_KEY, false);
            serverPlayer.getPersistentData().putLong(WING_OF_SOUL_BOSS_TICK_KEY, 0);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (player.level().isClientSide() || event.phase.equals(TickEvent.Phase.END)) {
            return;
        }
        if (!player.getPersistentData().getBoolean(WING_OF_SOUL_KEY)) {
            return;
        }
        if (player.level() instanceof ServerLevel serverLevel && player.getPersistentData().contains(WING_OF_SOUL_BOSS_UUID_KEY)) {
            Entity entity = serverLevel.getEntities().get(player.getPersistentData().getUUID(WING_OF_SOUL_BOSS_UUID_KEY));
            if (entity != null && player.getPersistentData().getLong(WING_OF_SOUL_BOSS_TICK_KEY) > 0
                    && entity.isAlive() && entity instanceof Targeting targeting
                    && targeting.getTarget() != null && targeting.getTarget().getUUID().equals(player.getUUID())) {
                player.getPersistentData().putLong(WING_OF_SOUL_BOSS_TICK_KEY, Config.WING_INVALID_TIME.get());
                player.getPersistentData().putUUID(WING_OF_SOUL_BOSS_UUID_KEY, entity.getUUID());
                if (player instanceof ServerPlayer serverPlayer) {
                    Abilities abilities = new Abilities();
                    serverPlayer.gameMode.getGameModeForPlayer().updatePlayerAbilities(abilities);
                    if (!abilities.mayfly) {
                        serverPlayer.getAbilities().mayfly = false;
                        serverPlayer.getAbilities().flying = false;
                        serverPlayer.onUpdateAbilities();
                    }
                }
            } else {
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
                player.getPersistentData().putLong(WING_OF_SOUL_BOSS_TICK_KEY, 0);
                player.getPersistentData().remove(WING_OF_SOUL_BOSS_UUID_KEY);
            }
        }
        player.getPersistentData().putLong(WING_OF_SOUL_BOSS_TICK_KEY,
                Math.max(0, player.getPersistentData().getLong(WING_OF_SOUL_BOSS_TICK_KEY) - 1));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingChangeTargetEvent(LivingChangeTargetEvent event) {
        if (event.getEntity().getServer() != null) {
            if (Config.WING_INVALID_TIME_RES_LIST.contains(event.getEntity().getServer().registryAccess()
                    .registryOrThrow(ForgeRegistries.ENTITY_TYPES.getRegistryKey()).getKey(event.getEntity().getType()))) {
                if (event.getNewTarget() != null && event.getNewTarget().getPersistentData().getBoolean(WING_OF_SOUL_KEY)) {
                    event.getNewTarget().getPersistentData().putLong(WING_OF_SOUL_BOSS_TICK_KEY, Config.WING_INVALID_TIME.get());
                    event.getNewTarget().getPersistentData().putUUID(WING_OF_SOUL_BOSS_UUID_KEY, event.getEntity().getUUID());
                }
            }
        }
    }
}
