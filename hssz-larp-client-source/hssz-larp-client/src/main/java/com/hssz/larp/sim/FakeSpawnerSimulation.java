package com.hssz.larp.sim;

import com.hssz.larp.ConfigManager;

/**
 * Isolated local simulation state. This package intentionally has no references
 * to networking, packets, player inventory, block states, or server transactions.
 */
public final class FakeSpawnerSimulation {
    public enum MobType {
        SKELETON("Skeleton", "Bones", "Arrows", 12, 8),
        ZOMBIE("Zombie", "Rotten Flesh", "Iron", 10, 1),
        CREEPER("Creeper", "Gunpowder", "String", 9, 2),
        SPIDER("Spider", "String", "Spider Eyes", 10, 2),
        IRON_GOLEM("Iron Golem", "Iron Ingots", "Poppies", 8, 3),
        BLAZE("Blaze", "Blaze Rods", "Glowstone Dust", 7, 5),
        ENDERMAN("Enderman", "Ender Pearls", "", 6, 0);

        public final String displayName;
        public final String primaryLoot;
        public final String secondaryLoot;
        public final int primaryPerMinute;
        public final int secondaryPerMinute;

        MobType(String displayName, String primaryLoot, String secondaryLoot, int primaryPerMinute, int secondaryPerMinute) {
            this.displayName = displayName;
            this.primaryLoot = primaryLoot;
            this.secondaryLoot = secondaryLoot;
            this.primaryPerMinute = primaryPerMinute;
            this.secondaryPerMinute = secondaryPerMinute;
        }
    }

    private static MobType mobType = MobType.SKELETON;
    private static int spawnerCount = 4;
    private static int primaryLoot;
    private static int secondaryLoot;
    private static long ticks;
    private static String lastLocalNotice = "Local simulation ready";

    private FakeSpawnerSimulation() {}

    public static void loadFromConfig() { ConfigManager.get().sanitize(); }

    public static void tick() {
        if (!ConfigManager.get().accumulationEnabled || isFull()) return;
        ticks++;
        if (ticks % 1200 != 0) return;

        int primaryAdd = mobType.primaryPerMinute * spawnerCount;
        int secondaryAdd = mobType.secondaryPerMinute * spawnerCount;
        int room = Math.max(0, capacity() - totalLoot());
        int requested = primaryAdd + secondaryAdd;
        if (requested <= 0 || room <= 0) return;
        if (requested > room) {
            primaryAdd = (int) Math.floor((double) primaryAdd * room / requested);
            secondaryAdd = room - primaryAdd;
        }
        primaryLoot += primaryAdd;
        secondaryLoot += secondaryAdd;
        lastLocalNotice = "LOCAL SIMULATION: loot accumulated";
    }

    public static int capacity() { return spawnerCount * ConfigManager.get().capacityPerSpawner; }
    public static int totalLoot() { return primaryLoot + secondaryLoot; }
    public static int fillPercent() {
        int cap = capacity();
        return cap <= 0 ? 0 : Math.min(100, (int) Math.round(totalLoot() * 100.0 / cap));
    }
    public static boolean isFull() { return totalLoot() >= capacity(); }
    public static int getPrimaryLoot() { return primaryLoot; }
    public static int getSecondaryLoot() { return secondaryLoot; }
    public static String getPrimaryLootName() { return mobType.primaryLoot; }
    public static String getSecondaryLootName() { return mobType.secondaryLoot; }
    public static MobType getMobType() { return mobType; }
    public static int getSpawnerCount() { return spawnerCount; }
    public static long getFakeSpawnerValue() { return (long) spawnerCount * ConfigManager.get().spawnerPrice; }
    public static String getLastLocalNotice() { return lastLocalNotice; }

    public static void cycleMob(int direction) {
        MobType[] values = MobType.values();
        mobType = values[Math.floorMod(mobType.ordinal() + direction, values.length)];
        primaryLoot = 0;
        secondaryLoot = 0;
        ticks = 0;
        lastLocalNotice = "LOCAL SIMULATION: changed type to " + mobType.displayName;
    }

    public static void setSpawnerCount(int count) {
        spawnerCount = Math.max(0, Math.min(64, count));
        trimToCapacity();
    }

    /** Simulates removal only in this local model; it never mines a world block. */
    public static int simulateMining(boolean crouching) {
        int removed = Math.min(spawnerCount, crouching ? 64 : 1);
        spawnerCount -= removed;
        primaryLoot = 0;
        secondaryLoot = 0;
        trimToCapacity();
        lastLocalNotice = "LOCAL SIMULATION: removed " + removed + " fake spawner(s); simulated stored loot was lost";
        return removed;
    }

    public static long sellAllLocally() {
        // Example-only display valuation; these values never become server currency.
        long value = (long) primaryLoot * 12L + (long) secondaryLoot * 8L;
        int oldPrimary = primaryLoot;
        int oldSecondary = secondaryLoot;
        primaryLoot = 0;
        secondaryLoot = 0;
        lastLocalNotice = "LOCAL SIMULATION: cleared " + oldPrimary + " " + mobType.primaryLoot
                + " + " + oldSecondary + " " + mobType.secondaryLoot + " (fake value $" + value + ")";
        return value;
    }

    public static void dropLootLocally() {
        int oldPrimary = primaryLoot;
        int oldSecondary = secondaryLoot;
        primaryLoot = 0;
        secondaryLoot = 0;
        lastLocalNotice = "LOCAL VISUAL: simulated " + oldPrimary + " " + mobType.primaryLoot
                + " and " + oldSecondary + " " + mobType.secondaryLoot + " dropping";
    }

    private static void trimToCapacity() {
        int cap = capacity();
        int excess = Math.max(0, totalLoot() - cap);
        int trimSecondary = Math.min(secondaryLoot, excess);
        secondaryLoot -= trimSecondary;
        excess -= trimSecondary;
        primaryLoot = Math.max(0, primaryLoot - excess);
    }
}
