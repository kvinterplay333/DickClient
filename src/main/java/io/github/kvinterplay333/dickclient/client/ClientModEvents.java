package io.github.kvinterplay333.dickclient.client;

import io.github.kvinterplay333.dickclient.DickClient;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(
        modid = DickClient.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ClientModEvents {
    public static final KeyMapping OPEN_GUI = new KeyMapping(
            "key.dickclient.open_gui",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_KP_0,
            "key.categories.dickclient"
    );

    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_GUI);
    }
}
