package com.coriander.justarmour;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class JustArmourConfigScreen {

    public static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.of("JustArmour Config"));

        ConfigCategory general = builder.getOrCreateCategory(Text.of("General Settings"));
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        // Enable HUD toggle
        general.addEntry(entryBuilder.startBooleanToggle(Text.of("Enable HUD"), JustArmourClient.config.hudEnabled)
                .setDefaultValue(true)
                .setSaveConsumer(newValue -> {
                    JustArmourClient.config.hudEnabled = newValue;
                    JustArmourClient.saveConfig();
                })
                .build());

        // Durability text position toggle
        general.addEntry(entryBuilder.startBooleanToggle(Text.of("Durability Text on Right"), JustArmourClient.config.durabilityOnRight)
                .setDefaultValue(true)
                .setSaveConsumer(newValue -> {
                    JustArmourClient.config.durabilityOnRight = newValue;
                    JustArmourClient.saveConfig();
                })
                .build());

        // Durability warning toggle (added back)
        general.addEntry(entryBuilder.startBooleanToggle(Text.of("Enable Durability Warning"), JustArmourClient.config.warningEnabled)
                .setDefaultValue(true)
                .setSaveConsumer(newValue -> {
                    JustArmourClient.config.warningEnabled = newValue;
                    JustArmourClient.saveConfig();
                })
                .build());

        // Warning threshold int field (added back)
        general.addEntry(entryBuilder.startIntField(Text.of("Durability Warning Threshold"), JustArmourClient.config.warningThreshold)
                .setDefaultValue(40)
                .setMin(1)
                .setSaveConsumer(newValue -> {
                    JustArmourClient.config.warningThreshold = newValue;
                    JustArmourClient.saveConfig();
                })
                .build());

        return builder.build();
    }
}
