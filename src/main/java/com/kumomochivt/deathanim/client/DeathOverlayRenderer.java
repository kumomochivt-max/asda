package com.kumomochivt.deathanim.client;

import com.kumomochivt.deathanim.KumoMochiDeathMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class DeathOverlayRenderer {
    private static final Identifier TEX_OPEN = Identifier.of(KumoMochiDeathMod.MOD_ID, "textures/gui/avatar_open.png");
    private static final Identifier TEX_HALF = Identifier.of(KumoMochiDeathMod.MOD_ID, "textures/gui/avatar_half.png");
    private static final Identifier TEX_CLOSED = Identifier.of(KumoMochiDeathMod.MOD_ID, "textures/gui/avatar_closed.png");

    private static boolean active = false;
    private static int remainingTicks = 0;
    private static int totalTicks = 100;
    private static String lastDeathCause = "";

    private DeathOverlayRenderer() {}

    public static void trigger(int durationTicks, String cause) {
        active = true;
        totalTicks = Math.max(20, durationTicks);
        remainingTicks = totalTicks;
        lastDeathCause = cause;
    }

    public static void render(DrawContext context, float tickDelta) {
        if (!active) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            active = false;
            return;
        }

        remainingTicks--;
        if (remainingTicks <= 0) {
            active = false;
            return;
        }

        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();

        // Fondo rojo oscuro a pantalla completa
        int elapsed = totalTicks - remainingTicks;
        float fadeIn = Math.min(1.0f, (elapsed + tickDelta) / 10.0f);
        int bgAlpha = (int) (185 * fadeIn);
        context.fill(0, 0, width, height, (bgAlpha << 24) | 0x2A080A);

        // Animación de parpadeo cíclico del personaje
        int cycle = (elapsed / 3) % 16;
        Identifier avatarTex;
        if (cycle == 7 || cycle == 9) {
            avatarTex = TEX_HALF;
        } else if (cycle == 8) {
            avatarTex = TEX_CLOSED;
        } else {
            avatarTex = TEX_OPEN;
        }

        int avatarSize = Math.min((int) (height * 0.72f), (int) (width * 0.45f));
        int avatarX = width - avatarSize - 16;
        int avatarY = height - avatarSize + 12;
        context.drawTexture(avatarTex, avatarX, avatarY, 0, 0, avatarSize, avatarSize, avatarSize, avatarSize);

        // Anuncio principal en pantalla
        int textX = (int) (width * 0.08f);
        int centerY = height / 2 - 24;

        context.drawTextWithShadow(client.textRenderer, Text.literal("¡HAS MUERTO!"), textX, centerY, 0xFFFFFF);
        context.drawTextWithShadow(client.textRenderer, Text.literal("Pasando a Modo Espectador..."), textX, centerY + 18, 0xE8D8D8);

        int secondsLeft = Math.max(1, (remainingTicks + 19) / 20);
        String countdown = "[!] " + (lastDeathCause.isEmpty() ? "¡Has caído en combate!" : lastDeathCause) + " (" + secondsLeft + "s)";
        context.drawTextWithShadow(client.textRenderer, Text.literal(countdown), textX, height - 48, 0xFFD6D6);
    }
}
