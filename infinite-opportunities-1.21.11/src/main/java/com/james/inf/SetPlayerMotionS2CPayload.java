package com.james.inf;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public record SetPlayerMotionS2CPayload(Vec3 motion, Vec3 currentMotion) implements CustomPacketPayload {
		public static final Identifier SET_PLAYER_MOTION_ID = Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, "set_player_motion");
		public static final CustomPacketPayload.Type<SetPlayerMotionS2CPayload> ID = new CustomPacketPayload.Type<>(SET_PLAYER_MOTION_ID);
		public static final StreamCodec<RegistryFriendlyByteBuf, SetPlayerMotionS2CPayload> CODEC = StreamCodec.composite(Vec3.STREAM_CODEC, SetPlayerMotionS2CPayload::motion, Vec3.STREAM_CODEC, SetPlayerMotionS2CPayload::currentMotion, SetPlayerMotionS2CPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return ID;
		}
	}