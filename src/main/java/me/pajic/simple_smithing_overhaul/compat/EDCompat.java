package me.pajic.simple_smithing_overhaul.compat;

import me.pajic.enchantmentdisabler.ED;
import me.pajic.enchantmentdisabler.util.EnchantmentSources;
import me.pajic.enchantmentdisabler.util.ModUtil;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.Enchantment;

public class EDCompat {
    public static boolean enchantmentEnabled(Holder<Enchantment> enchantment) {
		return ModUtil.filter(enchantment, ModUtil::allSourcesDisabled);
    }

	public static boolean isDisabledInLoot(Identifier enchantment) {
		if (ED.CONFIG.disabler.disabledEnchantments.contains(enchantment)) return true;
		EnchantmentSources sources = ED.CONFIG.disabler.disabledEnchantmentsV2.get(enchantment);
		return sources != null && !sources.loot.get();
	}
}
