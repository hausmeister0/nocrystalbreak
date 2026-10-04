package com.mrkoszos.nocrystalbreak.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrkoszos.nocrystalbreak.config.NoCrystalBreakConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NoCrystalBreakClient implements ClientModInitializer {
	public static final String MOD_ID = "nocrystalbreak";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final InputConstants.Key DEFAULT_TOGGLE_KEY =
			ClientCompatibility.defaultToggleKey();

	private static KeyMapping toggleKeyMapping;

	@Override
	public void onInitializeClient() {
		AutoConfig.register(NoCrystalBreakConfig.class, GsonConfigSerializer::new);

		registerKeybind();
		registerBlockAttackProtection();

		log("Safe Crystals client initialized.");
	}

	private static void registerKeybind() {
		toggleKeyMapping = ClientCompatibility.createToggleKeyMapping();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKeyMapping.consumeClick()) {
				NoCrystalBreakConfig config = getConfig();

				config.enabled = !config.enabled;
				AutoConfig.getConfigHolder(NoCrystalBreakConfig.class).save();

				log("Safe Crystals toggled: " + (config.enabled ? "enabled" : "disabled"));

				if (config.showActionbarMessages) {
					showActionbarMessage(client, config.enabled);
				}
			}
		});
	}

	private static void registerBlockAttackProtection() {
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			NoCrystalBreakConfig config = getConfig();

			if (!config.enabled) {
				return InteractionResult.PASS;
			}

			BlockState state = level.getBlockState(pos);

			if (state.getBlock() == Blocks.OBSIDIAN && player.getItemInHand(hand).getItem() == Items.END_CRYSTAL) {
				log("Prevented obsidian attack while holding an End Crystal.");
				return InteractionResult.FAIL;
			}

			return InteractionResult.PASS;
		});
	}

	private static void showActionbarMessage(Minecraft client, boolean enabled) {
		if (client.player == null) {
			return;
		}

		Component message = Component
				.literal("Safe Crystals: " + (enabled ? "Enabled" : "Disabled"))
				.withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED);

		client.player.connection.setActionBarText(
				new ClientboundSetActionBarTextPacket(message)
		);
	}

	public static InputConstants.Key getToggleKey() {
		if (toggleKeyMapping == null) {
			return DEFAULT_TOGGLE_KEY;
		}

		return InputConstants.getKey(toggleKeyMapping.saveString());
	}

	public static void setToggleKey(InputConstants.Key key) {
		if (toggleKeyMapping == null) {
			return;
		}

		toggleKeyMapping.setKey(key);
		KeyMapping.resetMapping();

		Minecraft client = Minecraft.getInstance();

		if (client.options != null) {
			client.options.save();
		}
	}

	private static NoCrystalBreakConfig getConfig() {
		return AutoConfig.getConfigHolder(NoCrystalBreakConfig.class).getConfig();
	}

	private static void log(String message) {
		if (getConfig().developerLogs) {
			LOGGER.info(message);
		}
	}
}
