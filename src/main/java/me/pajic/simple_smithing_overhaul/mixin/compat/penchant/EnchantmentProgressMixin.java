package me.pajic.simple_smithing_overhaul.mixin.compat.penchant;

//? fabric && >=26.1 {

import archives.tater.penchant.component.EnchantmentProgress;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import me.pajic.simple_smithing_overhaul.compat.penchant.PenchantLevelUps;
import me.pajic.simple_smithing_overhaul.criterion.ModCriteria;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

@IfModLoaded("penchant")
@Mixin(EnchantmentProgress.class)
public class EnchantmentProgressMixin {

	@WrapOperation(
			method = "updateEnchantmentsForStack",
			at = @At(
					value = "INVOKE",
					target = "Larchives/tater/penchant/component/EnchantmentProgress;updateEnchantments(Larchives/tater/penchant/component/EnchantmentProgress$Mutable;Lnet/minecraft/world/item/enchantment/ItemEnchantments$Mutable;Lnet/minecraft/core/component/DataComponentGetter;)Ljava/util/Set;"
			)
	)
	private static Set<Holder<Enchantment>> triggerLevelUps(
			EnchantmentProgress.Mutable progress,
			ItemEnchantments.Mutable enchantments,
			DataComponentGetter components,
			Operation<Set<Holder<Enchantment>>> original,
			@Local(argsOnly = true) @Nullable LivingEntity user
	) {
		Set<Holder<Enchantment>> changed = original.call(progress, enchantments, components);
		if (!changed.isEmpty() && user instanceof ServerPlayer player) ModCriteria.ENCHANTMENT_LEVEL_UP.trigger(player);
		return changed;
	}

	@WrapMethod(method = "updateEnchantments")
	private static Set<Holder<Enchantment>> holdLevelUps(
			EnchantmentProgress.Mutable progress,
			ItemEnchantments.Mutable enchantments,
			DataComponentGetter components,
			Operation<Set<Holder<Enchantment>>> original
	) {
		if (!PenchantLevelUps.isEnabled()) return original.call(progress, enchantments, components);
		PenchantLevelUps.capProgress(progress, enchantments, components);
		return Set.of();
	}

	@WrapMethod(method = "updateEnchantmentsForStack")
	private static void notifyLevelUpReady(
			EnchantmentProgress.Mutable progress,
			ItemEnchantments enchantments,
			ItemStack stack,
			@Nullable LivingEntity user,
			Operation<Void> original
	) {
		if (!PenchantLevelUps.isEnabled() || !(user instanceof ServerPlayer player)) {
			original.call(progress, enchantments, stack, user);
			return;
		}
		EnchantmentProgress oldProgress = EnchantmentProgress.getProgress(stack);
		original.call(progress, enchantments, stack, user);
		for (Holder<Enchantment> enchantment : enchantments.keySet()) {
			int level = enchantments.getLevel(enchantment);
			int pendingBefore = PenchantLevelUps.getPendingLevels(enchantment, level, oldProgress.getProgress(enchantment), stack);
			int pendingAfter = PenchantLevelUps.getPendingLevels(enchantment, level, progress.getProgress(enchantment), stack);
			if (pendingAfter > pendingBefore) {
				PenchantLevelUps.notifyLevelUpReady(player, stack, enchantment, level + pendingAfter);
			}
		}
	}
}
//?}
