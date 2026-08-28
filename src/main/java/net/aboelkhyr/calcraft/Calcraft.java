package net.aboelkhyr.calcraft;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class Calcraft implements ModInitializer {
	public static final String MOD_ID = "calcraft";

	private static final long CHECK = 1200;

	private long ticks = 0;
	private boolean frozen = false;
	private MinecraftServer server;

	private final Map<ServerPlayer, Vec3> frozenpl = new HashMap<>();

    @Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(FreezePayload.TYPE, FreezePayload.CODEC);
		ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);

		ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
			if (frozen) {
				unfreeze(server);
			}
		});
	}

	public void onServerTick(MinecraftServer server){
		this.server = server;
		ticks++;

		if (!frozen && ticks >= CHECK){
			freeze(server);
			ticks = 0;
		} else if (frozen) {
			holdInPlace(server);
		}
	}

	public void freeze(MinecraftServer server){
		frozen = true;
		frozenpl.clear();

		for (ServerPlayer player : server.getPlayerList().getPlayers()){
			frozenpl.put(player, player.position());
			player.sendSystemMessage(Component.literal("§b❄ Frozen! Type in chat to unfreeze.§r"));
			ServerPlayNetworking.send(player, new FreezePayload(true));
		}
	}

	public void unfreeze(MinecraftServer server){
		frozen = false;
		frozenpl.clear();

		for (ServerPlayer player : server.getPlayerList().getPlayers()){
			player.sendSystemMessage(Component.literal("§a▶ Unfrozen!§r"));
			ServerPlayNetworking.send(player, new FreezePayload(false));
		}
	}

	public void holdInPlace(MinecraftServer server){
		for (ServerPlayer player : server.getPlayerList().getPlayers()){
			Vec3 pos = frozenpl.get(player);
			if (pos == null) continue;

			if (player.hurtTime > 0){
				frozenpl.put(player, player.position());
				continue;
			}

			player.setDeltaMovement(Vec3.ZERO);
			if (player.position().distanceToSqr(pos) > 0.001){
				player.teleportTo(pos.x, pos.y, pos.z);
			}
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
