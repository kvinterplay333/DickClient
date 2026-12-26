package io.github.kvinterplay333.dickclient.network;

import io.github.kvinterplay333.dickclient.server.ServerDamageController;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UltraDamageRequest(boolean enabled, double multiplier) {
    public static void encode(UltraDamageRequest message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.enabled());
        buffer.writeDouble(message.multiplier());
    }

    public static UltraDamageRequest decode(FriendlyByteBuf buffer) {
        return new UltraDamageRequest(buffer.readBoolean(), buffer.readDouble());
    }

    public static void handle(UltraDamageRequest message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null) ServerDamageController.setEnabled(sender, message.enabled(), message.multiplier());
        });
        context.setPacketHandled(true);
    }
}
