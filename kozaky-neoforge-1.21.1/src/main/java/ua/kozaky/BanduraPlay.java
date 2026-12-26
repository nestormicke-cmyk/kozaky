package ua.kozaky;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BanduraPlay(int track) implements CustomPacketPayload {
    static final Type<BanduraPlay> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "bandura_play"));
    static final StreamCodec<RegistryFriendlyByteBuf, BanduraPlay> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, BanduraPlay::track, BanduraPlay::new);

    @Override
    public Type<BanduraPlay> type() { return TYPE; }
}
