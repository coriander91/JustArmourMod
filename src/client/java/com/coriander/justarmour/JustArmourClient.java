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
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class JustArmourClient implements ClientModInitializer {

    public static JustArmourConfigData config;
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final File configFile = new File(MinecraftClient.getInstance().runDirectory, "config/justarmour_config.json");

    private static KeyBinding toggleHudKeybind;
    private static KeyBinding openHudEditorKeybind;

    @Override
    public void onInitializeClient() {
        loadConfig();

        // HUD callback
        HudRenderCallback.EVENT.register((context, delta) -> {
            if (config.hudEnabled && MinecraftClient.getInstance().player != null) {
                renderArmorHUD(context, config.hudX, config.hudY);
            }
        });

        registerKeybinds();
    }

    private void registerKeybinds() {
        toggleHudKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "justarmourtoggleKey",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "justarmour"
        ));

        openHudEditorKeybind = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "justarmourhudEditorKey",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "justarmour"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHudKeybind.wasPressed()) {
                if (client.player != null) {
                    config.hudEnabled = !config.hudEnabled;
                    saveConfig();
                    client.player.sendMessage(Text.literal("Armor HUD " + (config.hudEnabled ? "on" : "off")), false);
                }
            }

            while (openHudEditorKeybind.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new HudEditorScreen());
                }
            }
        });
    }

    public static void renderArmorHUD(DrawContext context, int baseX, int baseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null || client.textRenderer == null || client.options.hudHidden) return;

        int x = Math.max(0, Math.min(baseX, client.getWindow().getScaledWidth() - 20));
        int y = Math.max(0, Math.min(baseY, client.getWindow().getScaledHeight() - 20));

        ItemStack[] armorStacks = new ItemStack[4];
        armorStacks[0] = player.getEquippedStack(EquipmentSlot.FEET);
        armorStacks[1] = player.getEquippedStack(EquipmentSlot.LEGS);
        armorStacks[2] = player.getEquippedStack(EquipmentSlot.CHEST);
        armorStacks[3] = player.getEquippedStack(EquipmentSlot.HEAD);

        for (int i = 0; i < 4; i++) {
            ItemStack stack = armorStacks[i];
            if (!stack.isEmpty()) {
                int iconX = config.durabilityOnRight ? x - 10 : x + 10;
                context.drawItem(stack, iconX, y);

                int durability = stack.getMaxDamage() - stack.getDamage();
                int color = getDurabilityColor(durability, stack.getMaxDamage());

                String text = String.valueOf(durability);
                int textWidth = client.textRenderer.getWidth(text);
                int textX = config.durabilityOnRight ? x + 10 : x - textWidth + 6;

                context.drawText(client.textRenderer, text, textX, y + 4, color, true);

                if (config.warningEnabled && durability <= config.warningThreshold) {
                    String warning = "⚠";
                    int warnX = config.durabilityOnRight ? textX + textWidth + 6 : textX - 12;
                    context.drawText(client.textRenderer, warning, warnX, y + 4, 0xFF0000, true);
                }

                y -= 16;
            }
        }
    }

    private static int getDurabilityColor(int durability, int max) {
        if (durability == max) return 0x55FF55;
        if (durability == max - 1) return 0xFFFFFF;
        if (durability <= 71) return 0xFF5555;
        if (durability <= 149) return 0xFFA500;
        if (durability <= 281) return 0xFFFF55;
        return 0xFFFFFF;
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
