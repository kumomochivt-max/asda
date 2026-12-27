package com.kumomochivt.deathanim;

import com.kumomochivt.deathanim.network.DeathSequencePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class KumoMochiDeathMod implements ModInitializer {
    public static final String MOD_ID = "kumomochi_death";
    public static final int SEQUENCE_TICKS = 100; // 5 segundos (20 ticks/seg)

    private static final Map<UUID, PendingSpectator> PENDING = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(DeathSequencePayload.ID, DeathSequencePayload.CODEC);

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!(entity instanceof ServerPlayerEntity player)) {
                return;
            }
            String cause = damageSource.getDeathMessage(player).getString();
            DeathSequencePayload payload = new DeathSequencePayload(player.getName().getString(), cause, SEQUENCE_TICKS);
            ServerPlayNetworking.send(player, payload);

            player.sendMessage(Text.literal("[!] ¡Has caído en combate! Modo espectador activado en 3... 2... 1..."), false);
            PENDING.put(player.getUuid(), new PendingSpectator(player.getServer(), SEQUENCE_TICKS));
        });

        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(KumoMochiDeathMod::tickPending);
    }

    private static void tickPending(MinecraftServer server) {
        Iterator<Map.Entry<UUID, PendingSpectator>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, PendingSpectator> entry = it.next();
            PendingSpectator state = entry.getValue();
            state.ticksRemaining--;
            if (state.ticksRemaining <= 0) {
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
                if (player != null) {
                    player.requestRespawn();
                    player.changeGameMode(GameMode.SPECTATOR);
                }
                it.remove();
            }
        }
    }

    private static final class PendingSpectator {
        final MinecraftServer server;
        int ticksRemaining;

        PendingSpectator(MinecraftServer server, int ticksRemaining) {
            this.server = server;
            this.ticksRemaining = ticksRemaining;
        }
    }
}
