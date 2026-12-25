package io.github.kvinterplay333.dickclient.network;

import io.github.kvinterplay333.dickclient.server.ServerCreativeController;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record CreativeModeRequest(boolean enabled) {
    public static void encode(CreativeModeRequest message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.enabled());
    }

    public static CreativeModeRequest decode(FriendlyByteBuf buffer) {
        return new CreativeModeRequest(buffer.readBoolean());
    }

    public static void handle(CreativeModeRequest message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null) ServerCreativeController.setEnabled(sender, message.enabled());
        });
        context.setPacketHandled(true);
    }
}
