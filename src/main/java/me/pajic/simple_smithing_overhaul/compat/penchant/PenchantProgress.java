package me.pajic.simple_smithing_overhaul.compat.penchant;

//? fabric && >=26.1 {

import archives.tater.penchant.component.EnchantmentProgress;
import archives.tater.penchant.registry.PenchantComponents;
import me.pajic.simple_smithing_overhaul.SSO;
import me.pajic.simple_smithing_overhaul.config.ModConfig;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class PenchantProgress {

	private static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/knife"));
	private static final TagKey<Item> ARMORS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "armors"));

	public static void init() {
		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, killer, victim, _) -> {
			if (!SSO.CONFIG.modIntegration.penchant.progressOnHostileKill.get()) return;
			if (!(killer instanceof Player player) || victim instanceof EnderDragon) return;
			ItemStack weapon = player.getWeaponItem();
			int xp = victim.getExperienceReward(level, killer);
			if (victim instanceof Enemy) {
				Arrays.stream(EquipmentSlot.values()).filter(EquipmentSlot::isArmor).forEach(slot ->
						EnchantmentProgress.addToProgress(player.getItemBySlot(slot), xp / 3, player)
				);
				if (weapon.is(ConventionalItemTags.MELEE_WEAPON_TOOLS) || weapon.is(ConventionalItemTags.RANGED_WEAPON_TOOLS)) {
					EnchantmentProgress.addToProgress(weapon, Math.max(1, xp / 3), player);
				}
			}
			if (victim instanceof Animal && weapon.is(KNIVES)) {
				EnchantmentProgress.addToProgress(weapon, Math.max(1, xp), player);
			}
		});
		DefaultItemComponentEvents.MODIFY.register(context -> {
			ModConfig.Penchant config = SSO.CONFIG.modIntegration.penchant;
			if (!config.overrideProgressCostFactors.get()) return;
			int factor = config.progressCostFactor.get();
			int armorFactor = config.armorProgressCostFactor.get();
			Set<Item> armors = new HashSet<>();
			boolean[] resolved = {false};
			context.modify(_ -> true, (builder, registries, item) -> {
				//? >=26.2 {
				Integer maxDamage = builder.get(DataComponents.MAX_DAMAGE);
				boolean enchantable = builder.get(DataComponents.ENCHANTABLE) != null;
				//?} else {
				/*Integer maxDamage = item.components().get(DataComponents.MAX_DAMAGE);
				boolean enchantable = item.components().has(DataComponents.ENCHANTABLE);
				*///?}
				if ((maxDamage == null || maxDamage <= 0) && !enchantable) return;
				if (!resolved[0]) {
					resolveArmors(registries, armors);
					resolved[0] = true;
				}
				builder.set(PenchantComponents.ENCHANTMENT_PROGRESS_COST_FACTOR, armors.contains(item) ? armorFactor : factor);
			});
		});
	}

	private static void resolveArmors(HolderLookup.Provider registries, Set<Item> armors) {
		registries.lookupOrThrow(Registries.ITEM).get(ARMORS).ifPresent(tag -> tag.forEach(holder -> armors.add(holder.value())));
	}
}
//?}
