package io.github.kvinterplay333.dickclient.network;

import io.github.kvinterplay333.dickclient.movement.ServerMovementController;
import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record MovementStateRequest(String moduleId, boolean enabled) {
    public static void encode(MovementStateRequest message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.moduleId(), 24);
        buffer.writeBoolean(message.enabled());
    }

    public static MovementStateRequest decode(FriendlyByteBuf buffer) {
        return new MovementStateRequest(buffer.readUtf(24), buffer.readBoolean());
    }

    public static void handle(MovementStateRequest message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            ServerMovementModule module = ServerMovementModule.byId(message.moduleId());
            if (sender != null && module != null) {
                ServerMovementController.setEnabled(sender, module, message.enabled());
            }
        });
        context.setPacketHandled(true);
    }
}
