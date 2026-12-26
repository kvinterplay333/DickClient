package io.github.kvinterplay333.dickclient.network;

import io.github.kvinterplay333.dickclient.server.ServerItemUtilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ItemUtilityRequest(String action, int value, String option) {
    public static void encode(ItemUtilityRequest message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.action(), 16);
        buffer.writeVarInt(message.value());
        buffer.writeUtf(message.option() == null ? "" : message.option(), 128);
    }

    public static ItemUtilityRequest decode(FriendlyByteBuf buffer) {
        return new ItemUtilityRequest(buffer.readUtf(16), buffer.readVarInt(), buffer.readUtf(128));
    }

    public static void handle(ItemUtilityRequest message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null) {
                ServerItemUtilities.execute(sender, message.action(), message.value(), message.option());
            }
        });
        context.setPacketHandled(true);
    }
}
