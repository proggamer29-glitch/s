
package com.hssz.larp;

import com.hssz.larp.sim.FakeSpawnerSimulation;
import com.hssz.larp.ui.SpawnerSimulatorScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class HsszLarpClient implements ClientModInitializer {
    private static KeyBinding openSpawnerKey;
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("hssz_larp", "main"));

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        FakeSpawnerSimulation.loadFromConfig();

        openSpawnerKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hssz_larp.open_spawner",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            FakeSpawnerSimulation.tick();
            while (openSpawnerKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new SpawnerSimulatorScreen());
                }
            }
        });
    }
}
