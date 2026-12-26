package ua.kozaky;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record Shoot() implements CustomPacketPayload {
    public static final Type<Shoot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "shoot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Shoot> CODEC = StreamCodec.unit(new Shoot());

    @Override
    public Type<Shoot> type() { return TYPE; }
}
