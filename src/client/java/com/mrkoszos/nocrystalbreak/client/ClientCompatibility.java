package com.mrkoszos.nocrystalbreak.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
//? >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else if >=1.21.9 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
//? >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}

/** Small adapters for Minecraft APIs that changed between supported releases. */
public final class ClientCompatibility {
	private ClientCompatibility() {}

	//? >=1.21.9 {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			//? >=1.21.11 {
			Identifier.fromNamespaceAndPath(NoCrystalBreakClient.MOD_ID, "safe_crystals")
			//?} else {
			/*ResourceLocation.fromNamespaceAndPath(NoCrystalBreakClient.MOD_ID, "safe_crystals")
			*///?}
	);
	//?} else {
	/*private static final String CATEGORY = "key.category.nocrystalbreak.safe_crystals";
	*///?}

	public static InputConstants.Type keyboardType() {
		//? >=26.3 {
		return InputConstants.Type.KEYBOARD;
		//?} else {
		/*return InputConstants.Type.KEYSYM;
		*///?}
	}

	public static InputConstants.Key defaultToggleKey() {
		return keyboardType().getOrCreate(InputConstants.KEY_B);
	}

	public static KeyMapping registerKeyMapping(KeyMapping mapping) {
		//? >=26.1 {
		return KeyMappingHelper.registerKeyMapping(mapping);
		//?} else {
		/*return KeyBindingHelper.registerKeyBinding(mapping);
		*///?}
	}

	public static KeyMapping createToggleKeyMapping() {
		return registerKeyMapping(new KeyMapping(
				"key.nocrystalbreak.toggle", keyboardType(), InputConstants.KEY_B, CATEGORY
		));
	}
}
