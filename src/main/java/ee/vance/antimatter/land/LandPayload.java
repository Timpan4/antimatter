package ee.vance.antimatter.land;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** One packet of the land's own protocol ({@link LandServer}). The bytes are the whole payload, without a length in front. */
public record LandPayload(byte[] data) implements CustomPacketPayload {
    public static final Type<LandPayload> TYPE = new Type<>(ResourceLocation.parse(LandServer.CHANNEL));
    public static final StreamCodec<RegistryFriendlyByteBuf, LandPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeBytes(payload.data()),
            buf -> {
                byte[] data = new byte[buf.readableBytes()];
                buf.readBytes(data);
                return new LandPayload(data);
            });

    @Override
    public Type<LandPayload> type() {
        return TYPE;
    }
}
