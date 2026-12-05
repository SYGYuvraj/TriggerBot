package dev.yuvi.tbot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent settings; defaults are explicitly provisional where the original
 * saved config/default state was not included in the supplied archive. */
public final class TBotConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("tbot.json");
    private static TBotConfig INSTANCE;

    public boolean enabled = false;
    public boolean workInScreen = false;
    public boolean whileUse = false;
    public boolean onLeftClick = false;
    public boolean allItems = false;
    public double swordDelayMin = 540.0, swordDelayMax = 550.0;
    public double axeDelayMin = 780.0, axeDelayMax = 800.0;
    public boolean checkShield = false;
    public boolean onlyCritSword = false;
    public boolean onlyCritAxe = false;
    public boolean swingHand = true;
    public boolean whileAscending = false;
    public boolean clickSimulation = false;
    public boolean strayBypass = false;
    public boolean allEntities = false;
    public boolean useShield = false;
    public double shieldTime = 350.0;
    public boolean samePlayer = false;

    public static TBotConfig get() {
        if (INSTANCE == null) { INSTANCE = new TBotConfig(); INSTANCE.load(); }
        return INSTANCE;
    }
    public void save() {
        try { Files.createDirectories(FILE.getParent()); try (Writer w = Files.newBufferedWriter(FILE)) { GSON.toJson(this, w); } }
        catch (Exception e) { System.err.println("[TBot] Could not save config: " + e.getMessage()); }
    }
    private void load() {
        if (!Files.exists(FILE)) { save(); return; }
        try (Reader r = Files.newBufferedReader(FILE)) { TBotConfig loaded = GSON.fromJson(r, TBotConfig.class); if (loaded != null) INSTANCE = loaded; }
        catch (Exception e) { System.err.println("[TBot] Could not load config: " + e.getMessage()); }
    }
}
