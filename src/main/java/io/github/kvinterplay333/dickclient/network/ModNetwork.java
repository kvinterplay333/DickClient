package io.github.kvinterplay333.dickclient.network;

import io.github.kvinterplay333.dickclient.DickClient;
import io.github.kvinterplay333.dickclient.movement.ServerMovementModule;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    private static final java.util.function.Predicate<String> OPTIONAL_PROTOCOL =
            NetworkRegistry.acceptMissingOr(PROTOCOL);

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DickClient.MOD_ID, "permissions"),
            () -> PROTOCOL,
            OPTIONAL_PROTOCOL,
            OPTIONAL_PROTOCOL
    );
    private static boolean registered;

    private ModNetwork() {}

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(0, PermissionRequest.class,
                PermissionRequest::encode, PermissionRequest::decode, PermissionRequest::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, PermissionResponse.class,
                PermissionResponse::encode, PermissionResponse::decode, PermissionResponse::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2, MovementStateRequest.class,
                MovementStateRequest::encode, MovementStateRequest::decode, MovementStateRequest::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(3, CreativeModeRequest.class,
                CreativeModeRequest::encode, CreativeModeRequest::decode, CreativeModeRequest::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(4, FullCommandRequest.class,
                FullCommandRequest::encode, FullCommandRequest::decode, FullCommandRequest::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(5, ItemUtilityRequest.class,
                ItemUtilityRequest::encode, ItemUtilityRequest::decode, ItemUtilityRequest::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static boolean isRemotePresent(Connection connection) {
        return connection != null && CHANNEL.isRemotePresent(connection);
    }

    public static void requestPermissions() {
        CHANNEL.sendToServer(new PermissionRequest());
    }

    public static void setMovementModuleState(ServerMovementModule module, boolean enabled) {
        CHANNEL.sendToServer(new MovementStateRequest(module.getId(), enabled));
    }

    public static void setCreativeState(boolean enabled) {
        CHANNEL.sendToServer(new CreativeModeRequest(enabled));
    }

    public static void sendFullCommand(String command) {
        CHANNEL.sendToServer(new FullCommandRequest(command));
    }

    public static void requestItemDupe() {
        CHANNEL.sendToServer(new ItemUtilityRequest("dupe", 0));
    }

    public static void requestEnchantPlus(int level) {
        CHANNEL.sendToServer(new ItemUtilityRequest("enchant", level));
    }

    public static void sendPermissions(ServerPlayer player, int allowedMask) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new PermissionResponse(allowedMask));
    }
}
