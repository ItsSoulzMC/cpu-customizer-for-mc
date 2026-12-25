package de.soulzmc.cpucustomizer;

import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.option.OptionFlag;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class SodiumPage implements ConfigEntryPoint {
    private static Component text(String key, Object... args) {
        return Component.translatable("cpucustomizer." + key, args);
    }
    private static Identifier id(String s) { return Identifier.fromNamespaceAndPath("cpucustomizer", s); }

    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        Settings.load();
        int threads = Math.max(1, Runtime.getRuntime().availableProcessors());

        var workers = builder.createIntegerOption(id("c2me_workers"))
                .setName(text("workers", threads))
                .setTooltip(text("workers.tooltip", threads))
                .setRange(0, threads, 1)
                .setDefaultValue(0)
                .setValueFormatter(v -> v == 0 ? text("default") : text("workers.value", v, threads))
                .setBinding(v -> Settings.workers = v, () -> Math.min(Settings.workers, threads))
                .setStorageHandler(Settings::save)
                .setFlags(OptionFlag.REQUIRES_GAME_RESTART)
                .setEnabled(Settings.hasWorkerSetting());

        var core = builder.createIntegerOption(id("main_core"))
                .setName(text("core"))
                .setTooltip(text("core.tooltip"))
                .setRange(0, threads, 1)
                .setDefaultValue(0)
                .setValueFormatter(v -> v == 0 ? text("all") : text("core.value", v))
                .setBinding(v -> { Settings.core = v; Affinity.apply(v); }, () -> Math.min(Settings.core, threads))
                .setStorageHandler(Settings::save);

        var priorities = builder.createBooleanOption(id("priorities"))
                .setName(text("priorities"))
                .setTooltip(text("priorities.tooltip"))
                .setDefaultValue(false)
                .setBinding(v -> Settings.priorities = v, () -> Settings.priorities)
                .setStorageHandler(Settings::save);

        builder.registerOwnModOptions()
                .addPage(builder.createOptionPage()
                        .setName(text("page"))
                        .addOptionGroup(builder.createOptionGroup().addOption(workers))
                        .addOptionGroup(builder.createOptionGroup().addOption(core).addOption(priorities)));
    }
}
