package me.pajic.simple_smithing_overhaul.mixin.client.penchant;

//? fabric && >=26.1 {

import archives.tater.penchant.PenchantClient;
import archives.tater.penchant.client.FontUtils;
import archives.tater.penchant.component.EnchantmentProgress;
import archives.tater.penchant.network.EnchantmentLevelUpPayload;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import me.pajic.simple_smithing_overhaul.compat.penchant.PenchantLevelUps;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@IfModLoaded("penchant")
@Mixin(PenchantClient.class)
public class PenchantClientMixin {

	@WrapMethod(method = "getProgressTooltip")
	private static Component showPendingLevelUps(
			EnchantmentProgress progress,
			Holder<Enchantment> enchantment,
			int level,
			DataComponentGetter components,
			Operation<Component> original
	) {
		if (PenchantLevelUps.isEnabled()) {
			int pendingLevels = PenchantLevelUps.getPendingLevels(enchantment, level, progress.getProgress(enchantment), components);
			if (pendingLevels > 0) return Component.literal("   ")
                    .append(FontUtils.getBar(PenchantClient.getBarWidth(), PenchantClient.getBarWidth()))
                    .append(" ")
                    .append(Component.translatable(
								"tooltip.simple_smithing_overhaul.penchant_level_up_ready",
								Component.translatable("enchantment.level." + (level + pendingLevels))
						))
                    .withStyle(ChatFormatting.YELLOW);
		}
		return original.call(progress, enchantment, level, components);
	}

	@ModifyArg(
			method = "lambda$onInitializeClient$2",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"
			),
			index = 0
	)
	private static String levelUpReadyNotification(String key, @Local(argsOnly = true) EnchantmentLevelUpPayload payload) {
		return PenchantLevelUps.isPending(payload.stack(), payload.enchantment(), payload.level()) ?
                "message.simple_smithing_overhaul.penchant_level_up_ready" : key;
	}
}
//?}
