package net.aboelkhyr.calcraft.items;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Optional;


public class DiffSwordItem extends Item {
    private static final double RANGE = 50.0;
    private static final int COOLDOWN = 10;

    public DiffSwordItem(Properties properties){
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand){
        ItemStack stack = player.getItemInHand(hand);

        if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
        if (level instanceof ServerLevel serverLevel) {
            shoot(serverLevel, player);
        }

        player.getCooldowns().addCooldown(stack, COOLDOWN);
        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS, 1.0F, 1.5F
        );

        return InteractionResult.SUCCESS;
    }

    private void shoot(ServerLevel serverLevel, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 angle = player.getLookAngle();
        Vec3 end = start.add(angle.scale(RANGE));

        BlockHitResult blockHitResult = serverLevel.clip(
                new ClipContext(
                        start, end,
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE, player
                )
        );

        Vec3 travelEnd =
                blockHitResult.getType() ==
                        HitResult.Type.BLOCK ? blockHitResult.getLocation() : end;

        Entity entity = findEntityHit(serverLevel, player, start, travelEnd);
        if (entity instanceof LivingEntity living){
            living.hurt(serverLevel.damageSources().playerAttack(player), 10.0F);
            travelEnd = entity.position();
        }
        trail(serverLevel, start, end);
    }

    private void trail(ServerLevel serverLevel, Vec3 start, Vec3 end) {
        double distance = start.distanceTo(end);
        int step = (int) Math.max(1, distance*4);

        DustParticleOptions blackDust = new DustParticleOptions(0x000000, 1.0f);

        for (int i=0; i <= step; i++){
            double t = i / (double) step;
            Vec3 point = start.lerp(end,t);
            serverLevel.sendParticles(blackDust, point.x, point.y, point.z, 1, 0,0, 0, 0);
        }
    }

    private Entity findEntityHit(ServerLevel serverLevel, Player player, Vec3 start, Vec3 end) {
        double closestDistSqr = Double.MAX_VALUE;
        Entity closest =  null;

        for (Entity entity : serverLevel.getEntities(player,
                player
                        .getBoundingBox()
                        .expandTowards(end.subtract(start))
                        .inflate(1.0)
        ))
        {
            if(!(entity instanceof LivingEntity) || entity == player) continue;
            Optional<Vec3> hit = entity.getBoundingBox().inflate(0.3).clip(start, end);

            if (hit.isPresent()){
                double distSqr = start.distanceToSqr(hit.get());
                if (distSqr < closestDistSqr){
                    closestDistSqr = distSqr;
                    closest = entity;
                }
            }
        }
        return closest;
    }
}
