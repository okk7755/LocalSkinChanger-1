package de.chatgpt.localskinchanger;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class LocalSkinChangerClient implements ClientModInitializer {
    private static KeyBinding openScreenKey;
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("localskinchanger", "keybindings"));

    @Override
    public void onInitializeClient() {
        SkinStore.initialize();
        openScreenKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.localskinchanger.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openScreenKey.wasPressed()) {
                client.setScreen(new SkinEditorScreen());
            }
        });
    }

    public static void setStatusMessage(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(net.minecraft.text.Text.literal("[LocalSkin] " + message), false);
        }
    }
}
