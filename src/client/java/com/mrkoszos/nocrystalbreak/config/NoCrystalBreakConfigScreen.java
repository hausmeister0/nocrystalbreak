package com.mrkoszos.nocrystalbreak.config;

import com.mrkoszos.nocrystalbreak.client.ClientCompatibility;
import com.mrkoszos.nocrystalbreak.client.NoCrystalBreakClient;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class NoCrystalBreakConfigScreen {

        private static final boolean SHOW_DEVELOPER_OPTIONS = false;

	public static Screen create(Screen parent) {
		ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(Component.literal("Safe Crystals Config"));

		ConfigEntryBuilder entryBuilder = builder.entryBuilder();
		ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));

		NoCrystalBreakConfig config = AutoConfig
				.getConfigHolder(NoCrystalBreakConfig.class)
				.getConfig();

		general.addEntry(
				entryBuilder.startBooleanToggle(
								Component.literal("Enable mod"),
								config.enabled
						)
						.setDefaultValue(true)
						.setTooltip(Component.literal("If enabled, players cannot punch obsidian while holding an End Crystal."))
						.setSaveConsumer(value -> config.enabled = value)
						.build()
		);

		general.addEntry(
				entryBuilder.startBooleanToggle(
								Component.literal("Show actionbar messages"),
								config.showActionbarMessages
						)
						.setDefaultValue(true)
						.setTooltip(Component.literal("Shows an actionbar message when toggling the mod with the keybind."))
						.setSaveConsumer(value -> config.showActionbarMessages = value)
						.build()
		);

                if (SHOW_DEVELOPER_OPTIONS) {
                        general.addEntry(
                                        entryBuilder.startBooleanToggle(
                                                                        Component.literal("Developer logs"),
                                                                        config.developerLogs
                                                        )
                                                        .setDefaultValue(false)
                                                        .setTooltip(Component.literal("Prints extra Safe Crystals debug messages to the game log."))
                                                        .setSaveConsumer(value -> config.developerLogs = value)
                                                        .build()
                        );
                }

                general.addEntry(
                                entryBuilder.startKeyCodeField(
                                                                Component.literal("Toggle Safe Crystals"),
                                                                NoCrystalBreakClient.getToggleKey()
                                                )
                                                .setDefaultValue(ClientCompatibility.defaultToggleKey())
                                                .setTooltip(Component.literal("Changes the key used to toggle Safe Crystals."))
                                                .setKeySaveConsumer(NoCrystalBreakClient::setToggleKey)
                                                .build()
                );

		builder.setSavingRunnable(() ->
				AutoConfig.getConfigHolder(NoCrystalBreakConfig.class).save()
		);

		return builder.build();
	}
}
