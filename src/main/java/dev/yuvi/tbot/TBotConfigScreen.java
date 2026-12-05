package dev.yuvi.tbot;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Compact in-game settings screen. H opens it; G toggles the module. */
public final class TBotConfigScreen extends Screen {
    private final Screen parent;
    private final TBotConfig cfg = TBotConfig.get();
    private int row;
    public TBotConfigScreen(Screen parent) { super(Text.literal("TriggerBot Settings")); this.parent = parent; }

    @Override protected void init() {
        clearChildren(); row = 0;
        int left = width / 2 - 155, right = width / 2 + 5, y = 42;
        addToggle(left, y, "Enabled", "enabled"); addToggle(right, y, "Work In Screen", "workInScreen"); y += 24;
        addToggle(left, y, "While Use", "whileUse"); addToggle(right, y, "On Left Click", "onLeftClick"); y += 24;
        addToggle(left, y, "All Items", "allItems"); addToggle(right, y, "Check Shield", "checkShield"); y += 24;
        addToggle(left, y, "Only Crit Sword", "onlyCritSword"); addToggle(right, y, "Only Crit Axe", "onlyCritAxe"); y += 24;
        addToggle(left, y, "Swing Hand", "swingHand"); addToggle(right, y, "While Ascending", "whileAscending"); y += 24;
        addToggle(left, y, "Click Simulation", "clickSimulation"); addToggle(right, y, "Stray Bypass", "strayBypass"); y += 24;
        addToggle(left, y, "All Entities", "allEntities"); addToggle(right, y, "Use Shield", "useShield"); y += 24;
        addToggle(left, y, "Same Player", "samePlayer");
        addStepper(right, y, "Shield Time", 10, 1000, 25, () -> cfg.shieldTime, v -> cfg.shieldTime = v); y += 24;
        addStepper(left, y, "Sword Delay min", 0, 2000, 10, () -> cfg.swordDelayMin, v -> cfg.swordDelayMin = v);
        addStepper(right, y, "Sword Delay max", 0, 2000, 10, () -> cfg.swordDelayMax, v -> cfg.swordDelayMax = v); y += 24;
        addStepper(left, y, "Axe Delay min", 0, 2500, 10, () -> cfg.axeDelayMin, v -> cfg.axeDelayMin = v);
        addStepper(right, y, "Axe Delay max", 0, 2500, 10, () -> cfg.axeDelayMax, v -> cfg.axeDelayMax = v);
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close()).dimensions(width / 2 - 50, height - 30, 100, 20).build());
    }

    private void addToggle(int x, int y, String label, String field) {
        addDrawableChild(ButtonWidget.builder(toggleText(label, field), b -> {
            try { var f = TBotConfig.class.getField(field); f.setBoolean(cfg, !f.getBoolean(cfg)); cfg.save(); b.setMessage(toggleText(label, field)); }
            catch (ReflectiveOperationException ignored) { }
        }).dimensions(x, y, 150, 20).build());
    }
    private Text toggleText(String label, String field) {
        try { return Text.literal(label + ": " + (TBotConfig.class.getField(field).getBoolean(cfg) ? "ON" : "OFF")); }
        catch (ReflectiveOperationException e) { return Text.literal(label); }
    }
    private interface Read { double get(); }
    private interface Write { void set(double value); }
    private void addStepper(int x, int y, String label, double min, double max, double step, Read read, Write write) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label + ": " + Math.round(read.get()) + " ms  [-]"), b -> {
            write.set(Math.max(min, read.get() - step)); cfg.save(); b.setMessage(Text.literal(label + ": " + Math.round(read.get()) + " ms  [-]"));
        }).dimensions(x, y, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
            write.set(Math.min(max, read.get() + step)); cfg.save();
            // Refresh to keep the displayed value synchronized.
            clearAndInit();
        }).dimensions(x + 152, y, 24, 20).build());
    }
    @Override public void close() { if (client != null) client.setScreen(parent); }
}
