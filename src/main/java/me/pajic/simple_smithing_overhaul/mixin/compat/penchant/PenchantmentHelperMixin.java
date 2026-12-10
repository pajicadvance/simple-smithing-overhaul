package me.pajic.simple_smithing_overhaul.mixin.compat.penchant;

//? fabric && >=26.1 {

import archives.tater.penchant.util.PenchantmentHelper;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import me.pajic.simple_smithing_overhaul.SSO;
import me.pajic.simple_smithing_overhaul.compat.penchant.PenchantRequirements;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("penchant")
@Mixin(PenchantmentHelper.class)
public class PenchantmentHelperMixin {

	@WrapMethod(method = "getXpLevelCost")
	private static int applyTierXpCost(Holder<Enchantment> enchantment, Operation<Integer> original) {
		return PenchantRequirements.getTierValue(
				enchantment,
				SSO.CONFIG.modIntegration.penchant.tierXpCosts.get(),
				original.call(enchantment)
		);
	}

	@WrapMethod(method = "getBookRequirement")
	private static int applyTierBookRequirement(Holder<Enchantment> enchantment, Operation<Integer> original) {
		return PenchantRequirements.getTierValue(
				enchantment,
				SSO.CONFIG.modIntegration.penchant.tierBookRequirements.get(),
				original.call(enchantment)
		);
	}
}
//?}
