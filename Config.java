package dev.hx;

import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private Config() { }

    public static String theme = "Polska";
    public static final Setting.Num SCALE = new Setting.Num("Skala GUI", 1.0, 0.6, 1.6, 0.05);
    /** Skala faktycznie uzywana przez GUI; aktualizowana dopiero po puszczeniu suwaka. */
    public static double applied = 1.0;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("hxclient.properties"); }

    public static void load(ModuleManager mm) {
        Path f = file();
        if (!Files.exists(f)) return;
        Properties pr = new Properties();
        try (BufferedReader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
            pr.load(r);
        } catch (IOException e) {
            HxClient.LOGGER.warn("Nie udalo sie wczytac konfiguracji", e);
            return;
        }
        theme = pr.getProperty("theme", theme);
        SCALE.load(pr.getProperty("scale", SCALE.save()));
        applied = SCALE.get();
        for (Module m : mm.all()) {
            for (Setting s : m.settings()) {
                String v = pr.getProperty("mod." + m.name() + "." + s.name);
                if (v != null) s.load(v);
            }
        }
    }

    public static void save(ModuleManager mm) {
        Properties pr = new Properties();
        pr.setProperty("theme", theme);
        pr.setProperty("scale", SCALE.save());
        for (Module m : mm.all()) {
            for (Setting s : m.settings()) pr.setProperty("mod." + m.name() + "." + s.name, s.save());
        }
        try (BufferedWriter w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            pr.store(w, "HX Client");
        } catch (IOException e) {
            HxClient.LOGGER.warn("Nie udalo sie zapisac konfiguracji", e);
        }
    }
}
