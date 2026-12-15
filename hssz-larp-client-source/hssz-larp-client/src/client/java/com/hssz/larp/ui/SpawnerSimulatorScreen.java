package com.hssz.larp.ui;

import com.hssz.larp.ConfigManager;
import com.hssz.larp.sim.FakeSpawnerSimulation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class SpawnerSimulatorScreen extends Screen {
    public SpawnerSimulatorScreen() {
        super(Text.literal("hssz larp client — Fake Spawner Simulator"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int left = center - 160;
        int top = height / 2 + 75;

        addDrawableChild(ButtonWidget.builder(Text.literal("‹ Mob"), b -> {
            FakeSpawnerSimulation.cycleMob(-1);
            clearAndInit();
        }).dimensions(left, top, 76, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Mob ›"), b -> {
            FakeSpawnerSimulation.cycleMob(1);
            clearAndInit();
        }).dimensions(left + 80, top, 76, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Spawner −"), b -> {
            FakeSpawnerSimulation.setSpawnerCount(FakeSpawnerSimulation.getSpawnerCount() - 1);
            clearAndInit();
        }).dimensions(left + 160, top, 76, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Spawner +"), b -> {
            FakeSpawnerSimulation.setSpawnerCount(FakeSpawnerSimulation.getSpawnerCount() + 1);
            clearAndInit();
        }).dimensions(left + 240, top, 76, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Sell All · LOCAL"), b -> {
            FakeSpawnerSimulation.sellAllLocally();
            clearAndInit();
        }).dimensions(left, top + 25, 155, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Drop Loot · LOCAL"), b -> {
            FakeSpawnerSimulation.dropLootLocally();
            clearAndInit();
        }).dimensions(left + 161, top + 25, 155, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Mine 1 · SIM"), b -> {
            FakeSpawnerSimulation.simulateMining(false);
            clearAndInit();
        }).dimensions(left, top + 50, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Crouch Mine 64 · SIM"), b -> {
            FakeSpawnerSimulation.simulateMining(true);
            clearAndInit();
        }).dimensions(left + 106, top + 50, 145, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Accumulation: " +
                (ConfigManager.get().accumulationEnabled ? "ON" : "OFF")), b -> {
            ConfigManager.get().accumulationEnabled = !ConfigManager.get().accumulationEnabled;
            ConfigManager.save();
            clearAndInit();
        }).dimensions(left, top + 75, 155, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(left + 257, top + 50, 59, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int center = width / 2;
        int left = center - 170;
        int top = height / 2 - 130;

        context.fill(left, top, left + 340, top + 270, 0xF0121722);
        context.fill(left, top, left + 340, top + 3, 0xFFB52B35);

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal("hssz larp client"),
                center, top + 12, 0xFFFFFFFF
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal(FakeSpawnerSimulation.getSpawnerCount() + " "
                        + FakeSpawnerSimulation.getMobType().displayName.toUpperCase()
                        + " SPAWNERS"),
                center, top + 31, 0xFFFFD36A
        );

        context.drawTextWithShadow(textRenderer, "LOCAL SIMULATION STORAGE",
                left + 16, top + 55, 0xFFE8EDF5);

        context.drawTextWithShadow(textRenderer,
                FakeSpawnerSimulation.getPrimaryLootName() + ": "
                        + FakeSpawnerSimulation.getPrimaryLoot(),
                left + 20, top + 76, 0xFFFFFFFF);

        if (!FakeSpawnerSimulation.getSecondaryLootName().isBlank()) {
            context.drawTextWithShadow(textRenderer,
                    FakeSpawnerSimulation.getSecondaryLootName() + ": "
                            + FakeSpawnerSimulation.getSecondaryLoot(),
                    left + 175, top + 76, 0xFFFFFFFF);
        }

        context.fill(left + 16, top + 105, left + 324, top + 115, 0xFF303844);

        int filled = (int) (308 * FakeSpawnerSimulation.fillPercent() / 100.0);

        if (filled > 0) {
            context.fill(left + 16, top + 105,
                    left + 16 + filled, top + 115, 0xFF3BBF9A);
        }

        context.drawTextWithShadow(textRenderer,
                "Storage: " + FakeSpawnerSimulation.fillPercent()
                        + "% full (" + FakeSpawnerSimulation.totalLoot()
                        + "/" + FakeSpawnerSimulation.capacity() + ")",
                left + 16, top + 122, 0xFFDCE5EF);

        context.drawTextWithShadow(textRenderer,
                "Fake spawner value: $" + FakeSpawnerSimulation.getFakeSpawnerValue(),
                left + 16, top + 142, 0xFFFFD36A);

        context.drawTextWithShadow(textRenderer,
                "Default: $" + ConfigManager.get().spawnerPrice + " each",
                left + 16, top + 158, 0xFFB8C1CC);

        context.drawTextWithShadow(textRenderer,
                "Loot accumulation: "
                        + (ConfigManager.get().accumulationEnabled ? "ON" : "OFF")
                        + " · local only",
                left + 16, top + 175, 0xFFB8C1CC);

        context.drawTextWithShadow(textRenderer,
                FakeSpawnerSimulation.getLastLocalNotice(),
                left + 16, top + 194, 0xFF90D8C0);

        context.drawTextWithShadow(textRenderer,
                "No real blocks, inventory, money, or server data are changed.",
                left + 16, top + 211, 0xFF8E9AA8);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
