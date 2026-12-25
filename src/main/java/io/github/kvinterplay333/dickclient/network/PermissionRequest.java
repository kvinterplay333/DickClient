package io.github.kvinterplay333.dickclient.network;

import io.github.kvinterplay333.dickclient.permission.ServerPermissions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record PermissionRequest() {
    public static void encode(PermissionRequest message, FriendlyByteBuf buffer) {}

    public static PermissionRequest decode(FriendlyByteBuf buffer) {
        return new PermissionRequest();
    }

    public static void handle(PermissionRequest message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null) {
                // Automatically authorize the integrated singleplayer owner only.
                // Other LAN players still require an explicit operator grant.
                var server = sender.getServer();
                var owner = server == null ? null : server.getSingleplayerProfile();
                if (server != null && server.isSingleplayer() && owner != null
                        && owner.getId() != null && owner.getId().equals(sender.getUUID())) {
                    ServerPermissions.grantAll(sender.getUUID());
                }
                ModNetwork.sendPermissions(sender, ServerPermissions.getMask(sender.getUUID()));
            }
        });
        context.setPacketHandled(true);
    }
}
