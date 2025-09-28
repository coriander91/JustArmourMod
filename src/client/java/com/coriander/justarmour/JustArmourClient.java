package com.coriander.justarmour;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class JustArmourClient implements ClientModInitializer {

    public static JustArmourConfigData config;
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final File configFile = new File(MinecraftClient.getInstance().runDirectory, "config/justarmour_config.json");

    // Keybinds
    private static KeyBinding toggleHudKeybind;
    private static KeyBinding openHudEditorKeybind;

    @Override
    public void onInitializeClient() {
        loadConfig();

        HudRenderCallback.EVENT.register((context, delta) -> {
            if (config.hudEnabled) {
                renderArmorHUD(context, config.hudX, config.hudY);
            }
        });

        registerKeybinds();
    }

    private void registerKeybinds() {
        // Toggle HUD keybind (G)
        toggleHudKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "justarmourtoggleKey",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "justarmour"
        ));

        // HUD Editor keybind (J)
        openHudEditorKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "justarmourhudEditorKey",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "justarmour"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Toggle HUD
            while (toggleHudKeybind.wasPressed()) {
                config.hudEnabled = !config.hudEnabled;
                saveConfig();

                if (client.player != null) {
                    String message = "Armor HUD " + (config.hudEnabled ? "on" : "off");
                    client.player.sendMessage(Text.literal(message), false);
                }
            }

            // Open HUD Editor
            while (openHudEditorKeybind.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new HudEditorScreen());
                }
            }
        });
    }

    // Updated render method with warning symbol
    public static void renderArmorHUD(DrawContext context, int baseX, int baseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int x = baseX;
        int y = baseY;

        for (int i = 0; i < 4; i++) {
            ItemStack stack = client.player.getInventory().armor.get(i);
            if (!stack.isEmpty()) {
                int iconX = config.durabilityOnRight ? x - 10 : x + 10;
                context.drawItem(stack, iconX, y);

                int durability = stack.getMaxDamage() - stack.getDamage();
                int max = stack.getMaxDamage();
                int color;

                if (durability == max) {
                    color = 0x55FF55;
                } else if (durability == max - 1) {
                    color = 0xFFFFFF;
                } else if (durability <= 71) {
                    color = 0xFF5555;
                } else if (durability <= 149) {
                    color = 0xFFA500;
                } else if (durability <= 281) {
                    color = 0xFFFF55;
                } else {
                    color = 0xFFFFFF;
                }

                String text = String.valueOf(durability);
                int textWidth = client.textRenderer.getWidth(text);

                int textX;
                if (config.durabilityOnRight) {
                    textX = x + 10;
                } else {
                    textX = x - textWidth + 6;
                }
                context.drawText(client.textRenderer, text, textX, y + 4, color, true);

                // ⚠ warning symbol if enabled + durability under threshold
                if (config.warningEnabled && durability <= config.warningThreshold) {
                    String warning = "⚠";
                    int warnX;
                    if (config.durabilityOnRight) {
                        warnX = textX + textWidth + 6; // right side
                    } else {
                        warnX = textX - 12; // left side
                    }
                    context.drawText(client.textRenderer, warning, warnX, y + 4, 0xFF0000, true);
                }

                y -= 16;
            }
        }
    }

    public static void loadConfig() {
        try {
            if (!configFile.exists()) {
                config = new JustArmourConfigData();
                saveConfig();
                return;
            }
            FileReader reader = new FileReader(configFile);
            config = gson.fromJson(reader, JustArmourConfigData.class);
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
            config = new JustArmourConfigData();
        }
    }

    public static void saveConfig() {
        try {
            configFile.getParentFile().mkdirs();
            FileWriter writer = new FileWriter(configFile);
            gson.toJson(config, writer);
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
