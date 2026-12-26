package ua.kozaky;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BanduraSong(int entity, int track) implements CustomPacketPayload {
    static final Type<BanduraSong> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "bandura_song"));
    static final StreamCodec<RegistryFriendlyByteBuf, BanduraSong> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, BanduraSong::entity, ByteBufCodecs.VAR_INT, BanduraSong::track, BanduraSong::new);

    @Override
    public Type<BanduraSong> type() { return TYPE; }
}
