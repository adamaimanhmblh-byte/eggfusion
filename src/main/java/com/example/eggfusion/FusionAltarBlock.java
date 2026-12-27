package com.example.eggfusion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class FusionAltarBlock extends Block {
    public FusionAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack first = player.getMainHandItem();
        ItemStack second = player.getOffhandItem();
        if (!(first.getItem() instanceof SpawnEggItem) || !(second.getItem() instanceof SpawnEggItem))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);

        if (level instanceof ServerLevel server) {
            var base = first.get(DataComponents.ENTITY_DATA);
            var donor = second.get(DataComponents.ENTITY_DATA);
            if (base == null || donor == null) return InteractionResult.FAIL;

            var spawned = ((EntityType<?>) base.type()).spawn(server, pos.above(), EntitySpawnReason.EVENT);
            if (!(spawned instanceof LivingEntity mob)) return InteractionResult.FAIL;

            String donorName = EntityType.getKey((EntityType<?>) donor.type()).getPath();
            var power = switch (donorName) {
                case "blaze", "magma_cube", "strider" -> MobEffects.FIRE_RESISTANCE;
                case "enderman", "horse", "wolf" -> MobEffects.SPEED;
                case "rabbit", "slime", "frog" -> MobEffects.JUMP_BOOST;
                case "iron_golem", "turtle", "armadillo" -> MobEffects.RESISTANCE;
                case "creeper", "zombie", "ravager" -> MobEffects.STRENGTH;
                case "axolotl", "allay" -> MobEffects.REGENERATION;
                default -> MobEffects.GLOWING;
            };
            mob.addEffect(new MobEffectInstance(power, -1, 1));
            mob.setCustomName(Component.literal(
                EntityType.getKey((EntityType<?>) base.type()).getPath() + " + " + donorName));

            server.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5,
                60, 0.4, 0.4, 0.4, 0.1);
            if (!player.getAbilities().instabuild) {
                first.shrink(1);
                second.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
