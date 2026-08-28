package net.aboelkhyr.calcraft;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record FreezePayload(boolean frozen) implements CustomPacketPayload {

    public static final Identifier FREEZE_ID = Identifier.fromNamespaceAndPath(Calcraft.MOD_ID, "freeze_state");

    public static final CustomPacketPayload.Type<FreezePayload> TYPE =
            new CustomPacketPayload.Type<>(FREEZE_ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, FreezePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    FreezePayload::frozen,
                    FreezePayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type(){
        return TYPE;
    }
}
