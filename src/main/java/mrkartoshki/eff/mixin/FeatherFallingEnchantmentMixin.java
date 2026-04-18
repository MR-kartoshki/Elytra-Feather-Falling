package mrkartoshki.eff.mixin;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public abstract class FeatherFallingEnchantmentMixin {
	@Inject(method = "canEnchant(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"), cancellable = true)
	private void eff$allowFeatherFallingOnElytra(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ()
			|| !stack.is(item -> item.value() == Items.ELYTRA)
			|| !eff$isFeatherFalling((Enchantment) (Object) this)) {
			return;
		}

		cir.setReturnValue(true);
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static boolean eff$isFeatherFalling(Enchantment enchantment) {
		Optional<Holder.Reference<? extends Registry<?>>> maybeRegistry =
			(Optional) BuiltInRegistries.REGISTRY.get(Registries.ENCHANTMENT.identifier());
		if (maybeRegistry.isEmpty()) {
			return false;
		}

		Registry<Enchantment> enchantmentRegistry = (Registry<Enchantment>) maybeRegistry.get().value();
		return enchantmentRegistry.wrapAsHolder(enchantment).is(Enchantments.FEATHER_FALLING);
	}
}
