package io.github.kvinterplay333.dickclient.network;

import io.github.kvinterplay333.dickclient.permission.ServerFeature;
import io.github.kvinterplay333.dickclient.permission.ServerPermissions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record FullCommandRequest(String command) {
    public static void encode(FullCommandRequest message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.command(), 2048);
    }

    public static FullCommandRequest decode(FriendlyByteBuf buffer) {
        return new FullCommandRequest(buffer.readUtf(2048));
    }

    public static void handle(FullCommandRequest message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) return;

            if ((ServerPermissions.getMask(sender.getUUID()) & ServerFeature.COMMAND_EXECUTION.getMask()) == 0) {
                sender.sendSystemMessage(Component.literal("FullCommand: this LAN/server has not granted command permission."));
                return;
            }

            String command = message.command() == null ? "" : message.command().trim();
            if (command.startsWith("/")) command = command.substring(1).trim();
            if (command.isEmpty() || command.length() > 2048
                    || command.indexOf('\n') >= 0 || command.indexOf('\r') >= 0) {
                sender.sendSystemMessage(Component.literal("FullCommand: invalid command."));
                return;
            }

            // Execute as the real player: this permission does not elevate vanilla command levels.
            sender.getServer().getCommands().performPrefixedCommand(sender.createCommandSourceStack(), command);
        });
        context.setPacketHandled(true);
    }
}
