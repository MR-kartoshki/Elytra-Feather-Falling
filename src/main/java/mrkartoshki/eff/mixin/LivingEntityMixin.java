package mrkartoshki.eff.mixin;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "getEffectiveGravity()D", at = @At("RETURN"), cancellable = true)
	private void eff$scaleFallFlyingGravity(CallbackInfoReturnable<Double> cir) {
		if (!((Object) this instanceof Player player)
			|| !player.isFallFlying()
			|| player.isSpectator()
			|| player.isCreative()
			|| player.getAbilities().flying
			|| player.hasEffect(MobEffects.SLOW_FALLING)) {
			return;
		}

		ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
		HolderGetter<Enchantment> enchantments = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
		int level = EnchantmentHelper.getItemEnchantmentLevel(enchantments.getOrThrow(Enchantments.FEATHER_FALLING), chest);
		if (level <= 0) {
			return;
		}

		double gravity = cir.getReturnValue();
		double factor = 1.0D - (0.15D * level);
		factor = Math.max(0.2D, factor);
		cir.setReturnValue(gravity * factor);
	}
}
