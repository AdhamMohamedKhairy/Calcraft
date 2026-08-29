package net.aboelkhyr.calcraft;

import net.aboelkhyr.calcraft.items.ModItems;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class Calcraft implements ModInitializer {
	public static final String MOD_ID = "calcraft";

	private static final long CHECK = 1200;

	private long ticks = 0;
	private boolean frozen = false;
	private MinecraftServer server;

	private final Map<ServerPlayer, Vec3> frozenpl = new HashMap<>();


	private static final Random rand = new Random();

	public static String[] op = {"+", "-", "*"};

    @Override
	public void onInitialize() {
		ModItems.registerModItems();

		PayloadTypeRegistry.clientboundPlay().register(FreezePayload.TYPE, FreezePayload.CODEC);
		ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);

		ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
			String ans = message.signedContent();

			if (frozen) {
				try {
					int x = Integer.parseInt(ans);
					if (x == sol) {
						unfreeze(server);
						ServerPlayer player = sender;
						rewardCorrect(player);
					}
				} catch (NumberFormatException e) {
					holdInPlace(server);
				}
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

	int sol;
	public void freeze(MinecraftServer server){
		frozen = true;
		frozenpl.clear();

		int p = rand.nextInt(1000);
		int q = rand.nextInt(1000);

		int index = rand.nextInt(op.length);
		String chosenOp = op[index];


		if (Objects.equals(chosenOp, "+")){
			sol = p + q;
		} else if (Objects.equals(chosenOp, "-")) {
			sol = p - q;
		} else {
			sol	= p * q;
		}

		for (ServerPlayer player : server.getPlayerList().getPlayers()){
			frozenpl.put(player, player.position());
			player.sendSystemMessage(Component.literal("§b❄ Frozen! " + String.valueOf(p) + chosenOp + String.valueOf(q)));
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

			Vec3 currentPos = player.position();
			Vec3 velocity = player.getDeltaMovement();

			player.setDeltaMovement(0, velocity.y, 0);

			double dx = currentPos.x - pos.x;
			double dz = currentPos.z - pos.z;
			if ((dx * dx + dz * dz) > 0.001) {
				player.teleportTo(pos.x, currentPos.y, pos.z);
			}
		}
	}

	private void rewardCorrect(ServerPlayer player){
		boolean diffSword = false;

		for (ItemStack stack : player.getInventory().getNonEquipmentItems()){
			if (stack.getItem() == ModItems.DIFF_SWORD){
				diffSword = true;
				boostDamage(stack, 0.1f);
				break;
			}
		}

		if(!diffSword) player.getInventory()
				.add(new ItemStack(ModItems.DIFFERENTIAL));
	}

	private void boostDamage(ItemStack sword, float v) {
		var ex = sword.get(DataComponents.ATTRIBUTE_MODIFIERS);
		var builder = ex != null
				? ex.withModifierAdded(
				Attributes.ATTACK_DAMAGE,
				new AttributeModifier(
						Calcraft.id("diff_boost_" + System.nanoTime()),
						v,
						AttributeModifier.Operation.ADD_VALUE
				),
				EquipmentSlotGroup.MAINHAND
		) : ItemAttributeModifiers.EMPTY;

		sword.set(DataComponents.ATTRIBUTE_MODIFIERS, builder);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
