package com.mrkoszos.nocrystalbreak.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "nocrystalbreak")
public class NoCrystalBreakConfig implements ConfigData {

	@ConfigEntry.Gui.Tooltip
	public boolean enabled = true;

	@ConfigEntry.Gui.Tooltip
	public boolean showActionbarMessages = true;

	@ConfigEntry.Gui.Tooltip
	public boolean developerLogs = false;
}