package com.kumomochivt.deathanim.network;

import com.kumomochivt.deathanim.KumoMochiDeathMod;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record DeathSequencePayload(String playerName, String deathMessage, int durationTicks) implements CustomPayload {
    public static final Id<DeathSequencePayload> ID = new Id<>(Identifier.of(KumoMochiDeathMod.MOD_ID, "death_sequence"));

    public static final PacketCodec<PacketByteBuf, DeathSequencePayload> CODEC = CustomPayload.codecOf(
            DeathSequencePayload::write,
            DeathSequencePayload::read
    );

    private void write(PacketByteBuf buf) {
        buf.writeString(playerName);
        buf.writeString(deathMessage);
        buf.writeVarInt(durationTicks);
    }

    private static DeathSequencePayload read(PacketByteBuf buf) {
        return new DeathSequencePayload(buf.readString(), buf.readString(), buf.readVarInt());
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
