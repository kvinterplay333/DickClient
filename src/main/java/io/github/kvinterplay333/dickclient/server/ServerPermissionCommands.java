package io.github.kvinterplay333.dickclient.server;

import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.kvinterplay333.dickclient.movement.ServerMovementController;
import io.github.kvinterplay333.dickclient.network.ModNetwork;
import io.github.kvinterplay333.dickclient.permission.ServerFeature;
import io.github.kvinterplay333.dickclient.permission.ServerPermissions;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;

@Mod.EventBusSubscriber(modid = "dickclient", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ServerPermissionCommands {
    private ServerPermissionCommands() {}

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("dickclient")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("grant")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("feature", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                Arrays.stream(ServerFeature.values()).map(ServerFeature::getId), builder))
                                        .executes(context -> updatePermission(
                                                context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                StringArgumentType.getString(context, "feature"), true)))))
                .then(Commands.literal("revoke")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("feature", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                Arrays.stream(ServerFeature.values()).map(ServerFeature::getId), builder))
                                        .executes(context -> updatePermission(
                                                context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                StringArgumentType.getString(context, "feature"), false)))))
        );
    }

    private static int updatePermission(
            net.minecraft.commands.CommandSourceStack source,
            ServerPlayer target,
            String featureId,
            boolean grant
    ) {
        ServerFeature feature = ServerFeature.byId(featureId);
        if (feature == null) {
            source.sendFailure(Component.literal("Unknown feature. Use combat, player, movement or world."));
            return 0;
        }

        if (grant) {
            ServerPermissions.grant(target.getUUID(), feature);
        } else {
            ServerPermissions.revoke(target.getUUID(), feature);
            ServerMovementController.clearFeatureState(target, feature);
        }

        ModNetwork.sendPermissions(target, ServerPermissions.getMask(target.getUUID()));
        String action = grant ? "granted" : "revoked";
        source.sendSuccess(() -> Component.literal("DickClient permission " + action + ": "
                + feature.getId() + " for " + target.getGameProfile().getName()), true);
        return 1;
    }
}
