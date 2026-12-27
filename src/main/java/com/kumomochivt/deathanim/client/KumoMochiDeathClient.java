package com.kumomochivt.deathanim.client;

import com.kumomochivt.deathanim.network.DeathSequencePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class KumoMochiDeathClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(DeathSequencePayload.ID, (payload, context) -> {
            context.client().execute(() -> DeathOverlayRenderer.trigger(payload.durationTicks(), payload.deathMessage()));
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            DeathOverlayRenderer.render(drawContext, tickCounter.getTickDelta(true));
        });
    }
}
