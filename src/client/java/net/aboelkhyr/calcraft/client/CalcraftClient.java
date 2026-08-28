package net.aboelkhyr.calcraft.client;

import net.aboelkhyr.calcraft.Calcraft;
import net.aboelkhyr.calcraft.FreezePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class CalcraftClient implements ClientModInitializer {
	private static volatile boolean frozen1 = false;

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(FreezePayload.TYPE, (payload, context) -> {
			context.client().execute(() -> frozen1 = payload.frozen());
        });

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(Calcraft.MOD_ID, "freeze_client"),
				CalcraftClient::renderBanner
		);
	}

	private static void renderBanner(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		if (!frozen1) return;

		Minecraft client = Minecraft.getInstance();

		int screen = client.getWindow().getGuiScaledWidth();
		String msg = "Frozen, Type smth";
		int msgLen = client.font.width(msg);
		int x = (screen - msgLen) / 2;
		int y = 20;
		
		graphics.text(client.font, msg, x, y, 0x55CCFF, true);
	}
}