package de.f1shiyy.styles;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Einstieg: Taste K öffnet das f1shiyy-styles-Menü. */
public class F1shiyyStylesClient implements ClientModInitializer {
    public static final String MOD_ID = "f1shiyy_styles";
    private static KeyMapping open;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        open = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.f1shiyy_styles.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, cat));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.setScreen(new StylesScreen());
        });
    }
}
