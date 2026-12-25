package io.github.kvinterplay333.dickclient.network;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.permission.ClientFeaturePermissions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record PermissionResponse(int allowedMask) {
    public static void encode(PermissionResponse message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.allowedMask());
    }

    public static PermissionResponse decode(FriendlyByteBuf buffer) {
        return new PermissionResponse(buffer.readVarInt());
    }

    public static void handle(PermissionResponse message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ClientFeaturePermissions.applyMask(message.allowedMask());
            DickClient.MODULES.disableUnauthorized();
        });
        context.setPacketHandled(true);
    }
}
