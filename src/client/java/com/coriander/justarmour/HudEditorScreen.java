package com.coriander.justarmour;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;

public class HudEditorScreen extends Screen {
    private int dragOffsetX, dragOffsetY;
    private boolean dragging = false;

    protected HudEditorScreen() {
        super(Text.literal("HUD Editor"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.textRenderer == null) return;

        // Clamp HUD position
        JustArmourClient.config.hudX = Math.max(0, Math.min(JustArmourClient.config.hudX, client.getWindow().getScaledWidth() - 20));
        JustArmourClient.config.hudY = Math.max(0, Math.min(JustArmourClient.config.hudY, client.getWindow().getScaledHeight() - 20));

        JustArmourClient.renderArmorHUD(context, JustArmourClient.config.hudX, JustArmourClient.config.hudY);

        context.drawText(this.textRenderer, "Drag to move the HUD. Press ESC to save.", 10, 10, 0xFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int hudX = JustArmourClient.config.hudX;
            int hudY = JustArmourClient.config.hudY;
            int slotSize = 16;
            int totalSlots = 4;
            int topY = hudY - slotSize * (totalSlots - 1);
            int bottomY = hudY + 1;

            int hitboxXStart, hitboxXEnd;
            if (JustArmourClient.config.durabilityOnRight) {
                hitboxXStart = hudX - 10;
                hitboxXEnd = hudX + slotSize + 20;
            } else {
                hitboxXStart = hudX - 20;
                hitboxXEnd = hudX + slotSize + 2;
            }

            if (mouseX >= hitboxXStart && mouseX <= hitboxXEnd &&
                    mouseY >= topY && mouseY <= bottomY) {
                dragging = true;
                dragOffsetX = (int) mouseX - hudX;
                dragOffsetY = (int) mouseY - hudY;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging && button == 0) {
            JustArmourClient.config.hudX = (int) mouseX - dragOffsetX;
            JustArmourClient.config.hudY = (int) mouseY - dragOffsetY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && dragging) {
            dragging = false;
            JustArmourClient.saveConfig();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        super.close();
        JustArmourClient.saveConfig();
    }
}
