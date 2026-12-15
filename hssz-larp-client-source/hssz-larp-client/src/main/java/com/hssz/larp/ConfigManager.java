package com.hssz.larp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("hssz-larp-client");
    private static final Path FILE = DIR.resolve("config.json");
    private static Config config = new Config();

    private ConfigManager() {}

    public static synchronized void load() {
        try {
            Files.createDirectories(DIR);
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE)) {
                    Config loaded = GSON.fromJson(reader, Config.class);
                    if (loaded != null) config = loaded;
                }
            } else {
                save();
            }
            config.sanitize();
        } catch (Exception exception) {
            config = new Config();
            try {
                Files.createDirectories(DIR);
                // Replace malformed config with safe defaults; do not create backup clutter.
                save();
            } catch (Exception ignored) {
                // Keep safe in-memory defaults if storage is unavailable.
            }
        }
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(DIR);
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(config, writer);
            }
        } catch (Exception ignored) {
            // Config remains usable for this session if disk writes fail.
        }
    }

    public static Config get() { return config; }

    public static final class Config {
        public int spawnerPrice = 1000;
        public int capacityPerSpawner = 576;
        public int bonesPerMinute = 90;
        public int arrowsPerMinute = 60;
        public boolean accumulationEnabled = true;

        public void sanitize() {
            spawnerPrice = clamp(spawnerPrice, 0, 2_000_000_000);
            capacityPerSpawner = clamp(capacityPerSpawner, 64, 5760);
            bonesPerMinute = clamp(bonesPerMinute, 0, 10000);
            arrowsPerMinute = clamp(arrowsPerMinute, 0, 10000);
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }
    }
}
