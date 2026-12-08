package com.trollhunters.network;

import com.trollhunters.TrollhuntersMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record TransformPayload() implements CustomPacketPayload {
    public static final Type<TransformPayload> TYPE = new Type<>(TrollhuntersMod.id("transform"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TransformPayload> CODEC =
            StreamCodec.unit(new TransformPayload());

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
