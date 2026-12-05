package dev.yuvi.tbot;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Custom-drawn dark client-style settings screen; no vanilla ButtonWidgets. */
public final class TBotConfigScreen extends Screen {
    private final Screen parent;
    private final TBotConfig cfg = TBotConfig.get();
    private int scroll;
    private int contentTop;
    private int contentBottom;
    private int draggingSlider = -1;
    private static final int ROW_H = 31;

    public TBotConfigScreen(Screen parent) {
        super(Text.literal("TriggerBot"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        contentTop = 66;
        contentBottom = height - 38;
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
    }

    private int maxScroll() {
        return Math.max(0, (18 * ROW_H + 90) - (contentBottom - contentTop));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(0, 0, width, height, 0xD9101420);
        int panelL = Math.max(12, width / 2 - 190);
        int panelR = Math.min(width - 12, width / 2 + 190);
        ctx.fill(panelL, 12, panelR, height - 12, 0xF019202D);
        ctx.fill(panelL, 12, panelR, 14, 0xFF55C7FF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("TRIGGERBOT"), panelL + 16, 24, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Fabric 1.21.11  •  CLIENT SETTINGS"), panelL + 16, 39, 0xFF8C9AAF);

        ctx.enableScissor(panelL + 8, contentTop, panelR - 8, contentBottom);
        int y = contentTop - scroll;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "Enabled", "enabled", "Master switch"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "Work In Screen", "workInScreen", "Allow operation while a screen is open"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "While Use", "whileUse", "Allow operation while using an item"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "On Left Click", "onLeftClick", "Require the physical left mouse button"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "All Items", "allItems", "Use sword delay for items beyond swords and axes"); y += ROW_H;
        drawSlider(ctx, panelL + 12, y, panelR - panelL - 24, "Sword Delay", cfg.swordDelayMin, cfg.swordDelayMax, 0, 2000); y += ROW_H;
        drawSlider(ctx, panelL + 12, y, panelR - panelL - 24, "Axe Delay", cfg.axeDelayMin, cfg.axeDelayMax, 0, 2500); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "Check Shield", "checkShield", "Skip blocking players when the shield check rejects them"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "Only Crit Sword", "onlyCritSword", "Apply the sword critical-hit gate"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "Only Crit Axe", "onlyCritAxe", "Apply the axe critical-hit gate"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "Swing Hand", "swingHand", "Swing the main hand after attacking"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "While Ascending", "whileAscending", "Original setting: restrict hits while rising"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "Click Simulation", "clickSimulation", "Native mouse simulation bridge is not yet ported"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "Stray Bypass", "strayBypass", "Original entity condition still needs final mapping"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "All Entities", "allEntities", "Allow non-player target types supported by the original"); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "Use Shield", "useShield", "Use an offhand shield when the original timer path permits"); y += ROW_H;
        drawSlider(ctx, panelL + 12, y, panelR - panelL - 24, "Shield Time", cfg.shieldTime, cfg.shieldTime, 1, 1000); y += ROW_H;
        drawToggle(ctx, panelL + 12, y, panelR - panelL - 24, "Same Player", "samePlayer", "Only hit the player most recently attacked");
        ctx.disableScissor();

        ctx.fill(panelL + 8, height - 34, panelR - 8, height - 13, 0xFF242E3D);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Scroll to view settings  •  G: toggle  •  H: settings"), panelL + 16, height - 27, 0xFF9BAAC0);
        ctx.drawTextWithShadow(textRenderer, Text.literal("DONE  [ESC]"), panelR - 84, height - 27, 0xFF65D6FF);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawToggle(DrawContext ctx, int x, int y, int w, String label, String key, String hint) {
        boolean on = getBool(key);
        ctx.fill(x, y, x + w, y + 27, 0xFF222C3A);
        ctx.drawTextWithShadow(textRenderer, Text.literal(label), x + 9, y + 5, 0xFFE7EDF6);
        ctx.drawTextWithShadow(textRenderer, Text.literal(hint), x + 9, y + 16, 0xFF8797AC);
        int sx = x + w - 48;
        ctx.fill(sx, y + 6, sx + 38, y + 22, on ? 0xFF167B91 : 0xFF465365);
        ctx.fill(on ? sx + 22 : sx + 2, y + 8, on ? sx + 34 : sx + 14, y + 20, 0xFFF3FAFF);
    }

    private void drawSlider(DrawContext ctx, int x, int y, int w, String label, double minValue, double maxValue, double min, double max) {
        ctx.fill(x, y, x + w, y + 27, 0xFF222C3A);
        String value = label.equals("Shield Time") ? Math.round(cfg.shieldTime) + " ms" : Math.round(minValue) + "–" + Math.round(maxValue) + " ms";
        ctx.drawTextWithShadow(textRenderer, Text.literal(label), x + 9, y + 5, 0xFFE7EDF6);
        ctx.drawTextWithShadow(textRenderer, Text.literal(value), x + w - textRenderer.getWidth(value) - 9, y + 5, 0xFF65D6FF);
        int bx = x + 9, by = y + 19, bw = w - 18;
        ctx.fill(bx, by, bx + bw, by + 3, 0xFF465365);
        double v = label.equals("Shield Time") ? cfg.shieldTime : (minValue + maxValue) / 2.0;
        int knob = bx + (int)(Math.max(0, Math.min(1, (v - min) / (max - min))) * bw);
        ctx.fill(bx, by, knob, by + 3, 0xFF35BFE8);
        ctx.fill(knob - 3, by - 3, knob + 4, by + 6, 0xFFEAF8FF);
    }

    private boolean getBool(String k) {
        return switch (k) {
            case "enabled" -> cfg.enabled; case "workInScreen" -> cfg.workInScreen; case "whileUse" -> cfg.whileUse;
            case "onLeftClick" -> cfg.onLeftClick; case "allItems" -> cfg.allItems; case "checkShield" -> cfg.checkShield;
            case "onlyCritSword" -> cfg.onlyCritSword; case "onlyCritAxe" -> cfg.onlyCritAxe; case "swingHand" -> cfg.swingHand;
            case "whileAscending" -> cfg.whileAscending; case "clickSimulation" -> cfg.clickSimulation; case "strayBypass" -> cfg.strayBypass;
            case "allEntities" -> cfg.allEntities; case "useShield" -> cfg.useShield; case "samePlayer" -> cfg.samePlayer; default -> false;
        };
    }

    private void flip(String k) {
        switch (k) {
            case "enabled" -> cfg.enabled = !cfg.enabled; case "workInScreen" -> cfg.workInScreen = !cfg.workInScreen;
            case "whileUse" -> cfg.whileUse = !cfg.whileUse; case "onLeftClick" -> cfg.onLeftClick = !cfg.onLeftClick;
            case "allItems" -> cfg.allItems = !cfg.allItems; case "checkShield" -> cfg.checkShield = !cfg.checkShield;
            case "onlyCritSword" -> cfg.onlyCritSword = !cfg.onlyCritSword; case "onlyCritAxe" -> cfg.onlyCritAxe = !cfg.onlyCritAxe;
            case "swingHand" -> cfg.swingHand = !cfg.swingHand; case "whileAscending" -> cfg.whileAscending = !cfg.whileAscending;
            case "clickSimulation" -> cfg.clickSimulation = !cfg.clickSimulation; case "strayBypass" -> cfg.strayBypass = !cfg.strayBypass;
            case "allEntities" -> cfg.allEntities = !cfg.allEntities; case "useShield" -> cfg.useShield = !cfg.useShield;
            case "samePlayer" -> cfg.samePlayer = !cfg.samePlayer;
        }
        cfg.save();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x(), mouseY = click.y();
        int button = click.button();
        if (button != GLFW.GLFW_MOUSE_BUTTON_1) return super.mouseClicked(click, doubled);
        int panelL = Math.max(12, width / 2 - 190), panelR = Math.min(width - 12, width / 2 + 190);
        if (mouseY >= height - 36 && mouseX > panelR - 100) { close(); return true; }
        if (mouseY < contentTop || mouseY >= contentBottom || mouseX < panelL + 12 || mouseX > panelR - 12) return super.mouseClicked(click, doubled);
        int index = (int)((mouseY - contentTop + scroll) / ROW_H);
        String[] toggles = {"enabled","workInScreen","whileUse","onLeftClick","allItems",null,null,"checkShield","onlyCritSword","onlyCritAxe","swingHand","whileAscending","clickSimulation","strayBypass","allEntities","useShield",null,"samePlayer"};
        if (index >= 0 && index < toggles.length && toggles[index] != null) { flip(toggles[index]); return true; }
        if (index == 5 || index == 6 || index == 16) {
            draggingSlider = index;
            updateSliderFromMouse(index, mouseX, panelL + 12, panelR - panelL - 24);
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    private void updateSliderFromMouse(int index, double mouseX, int x, int w) {
        double t = Math.max(0.0, Math.min(1.0, (mouseX - (x + 9.0)) / (w - 18.0)));
        if (index == 16) {
            cfg.shieldTime = Math.round(1.0 + t * 999.0);
        } else if (index == 5) {
            double center = t * 2000.0;
            double range = Math.max(10.0, cfg.swordDelayMax - cfg.swordDelayMin);
            cfg.swordDelayMin = Math.max(0.0, Math.round(center - range / 2.0));
            cfg.swordDelayMax = Math.min(2000.0, Math.round(center + range / 2.0));
        } else if (index == 6) {
            double center = t * 2500.0;
            double range = Math.max(10.0, cfg.axeDelayMax - cfg.axeDelayMin);
            cfg.axeDelayMin = Math.max(0.0, Math.round(center - range / 2.0));
            cfg.axeDelayMax = Math.min(2500.0, Math.round(center + range / 2.0));
        }
        cfg.save();
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mouseX = click.x();
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_1 && draggingSlider >= 0) {
            int panelL = Math.max(12, width / 2 - 190);
            int panelR = Math.min(width - 12, width / 2 + 190);
            updateSliderFromMouse(draggingSlider, mouseX, panelL + 12, panelR - panelL - 24);
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_1) draggingSlider = -1;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int)(verticalAmount * ROW_H * 3)));
        return true;
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
}
