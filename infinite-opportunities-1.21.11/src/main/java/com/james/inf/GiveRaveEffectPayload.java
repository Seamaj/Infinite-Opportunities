package com.james.inf;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record GiveRaveEffectPayload(int entityId) implements CustomPacketPayload {
    public static final Identifier GIVE_RAVE_EFFECT_PAYLOAD_ID = Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, "give_rave_effect");
	public static final CustomPacketPayload.Type<GiveRaveEffectPayload> ID = new CustomPacketPayload.Type<>(GIVE_RAVE_EFFECT_PAYLOAD_ID);
	public static final StreamCodec<RegistryFriendlyByteBuf, GiveRaveEffectPayload> CODEC = StreamCodec.composite(ByteBufCodecs.INT, GiveRaveEffectPayload::entityId, GiveRaveEffectPayload::new);


    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

}
