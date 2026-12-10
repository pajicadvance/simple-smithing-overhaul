package me.pajic.simple_smithing_overhaul.config;

import me.fzzyhmstrs.fzzy_config.annotations.Action;
import me.fzzyhmstrs.fzzy_config.annotations.ClientModifiable;
import me.fzzyhmstrs.fzzy_config.annotations.NonSync;
import me.fzzyhmstrs.fzzy_config.annotations.RequiresAction;
import me.fzzyhmstrs.fzzy_config.annotations.Version;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigAction;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.event.api.ServerUpdateContext;
import me.fzzyhmstrs.fzzy_config.util.AllowableStrings;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap;
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedAny;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import me.pajic.simple_smithing_overhaul.SSO;
import me.pajic.simple_smithing_overhaul.platform.MultiLoaderUtil;
import me.pajic.simple_smithing_overhaul.util.ChanceAndCount;
import me.pajic.simple_smithing_overhaul.util.ClientCallbacks;
import me.pajic.simple_smithing_overhaul.util.ModClientUtil;
import me.pajic.simple_smithing_overhaul.util.ModUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Version(version = 2)
public class ModConfig extends Config {

    public ModConfig() {
        super(SSO.id("config-v2"));
    }

	public StreamlinedRepairs streamlinedRepairs = new StreamlinedRepairs();
	public ItemDestructionPrevention itemDestructionPrevention = new ItemDestructionPrevention();
	public PortableItemRepair portableItemRepair = new PortableItemRepair();
	public MendingRework mendingRework = new MendingRework();
	public AnvilImprovements anvilImprovements = new AnvilImprovements();
	public GrindstoneImprovements grindstoneImprovements = new GrindstoneImprovements();
    public EnchantmentUpgrading enchantmentUpgrading = new EnchantmentUpgrading();
    public PinnacleEnchantment pinnacleEnchantment = new PinnacleEnchantment();
	public EnchantmentLimits enchantmentLimits = new EnchantmentLimits();
    public EnchantedBookLootTweaks enchantedBookLootTweaks = new EnchantedBookLootTweaks();
    public ImprovedExperienceBottle improvedExperienceBottle = new ImprovedExperienceBottle();
	public ModIntegration modIntegration = new ModIntegration();

    public static class EnchantmentUpgrading extends ConfigSection {
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean enableEnchantmentUpgrading = new ValidatedBoolean();
        public ValidatedBoolean upgradingHasExperienceCost = new ValidatedBoolean();
        public ValidatedInt upgradingBaseExperienceCost = new ValidatedInt(5, Integer.MAX_VALUE, 1);
        public ValidatedBoolean ignoreTooExpensive = new ValidatedBoolean();
    }

    public static class PinnacleEnchantment extends ConfigSection {
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean enablePinnacleEnchantment = new ValidatedBoolean();
        public ValidatedInt pinnacleBaseExperienceCost = new ValidatedInt(30, Integer.MAX_VALUE, 1);
        public ValidatedInt pinnacleExperienceCostIncrease = new ValidatedInt(5, Integer.MAX_VALUE, 1);
        public ValidatedInt maxPinnacleEnchantmentsOnItem = new ValidatedInt(1, Integer.MAX_VALUE, 1);
		public ValidatedEnum<PinnacleDuplicationMaterials> duplicationMaterial = new ValidatedEnum<>(PinnacleDuplicationMaterials.SCULK_CATALYST);
        public ValidatedBoolean colorPinnacleItemName = new ValidatedBoolean();
        public ValidatedString pinnacleItemNameColor = new ValidatedString("Light Purple", new AllowableStrings(ModUtil.colorNames::contains, () -> ModUtil.colorNames));
        public ValidatedList<Identifier> excludedFromMaxedOutCheck = new ValidatedIdentifier(Identifier.withDefaultNamespace("mending")).toList(
                Identifier.withDefaultNamespace("mending"),
                Identifier.withDefaultNamespace("thorns"),
                Identifier.withDefaultNamespace("fire_aspect"),
                Identifier.withDefaultNamespace("punch"),
                Identifier.withDefaultNamespace("knockback")
        );
        @ClientModifiable
        public ConfigAction exportEnchantmentInfo = new ConfigAction.Builder()
                .title(Component.translatable("simple_smithing_overhaul.config-v2.pinnacleEnchantment.exportEnchantmentInfo.button"))
                .desc(Component.translatable("simple_smithing_overhaul.config-v2.pinnacleEnchantment.exportEnchantmentInfo.desc"))
                .active(ClientCallbacks::isInWorld)
                .build(ClientCallbacks::exportEnchantmentInfo);
    }

    public static class PortableItemRepair extends ConfigSection {
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean enableWhetstone = new ValidatedBoolean();
		public ValidatedList<String> flintMaterialWhitelist = itemOrItemTagList(
				"#minecraft:wooden_tool_materials",
				"#minecraft:stone_tool_materials",
				"#minecraft:copper_tool_materials",
				"#minecraft:iron_tool_materials",
				"#minecraft:repairs_leather_armor",
				"#minecraft:repairs_copper_armor",
				"#minecraft:repairs_chain_armor",
				"#minecraft:repairs_iron_armor",
				"minecraft:flint",
				"minecraft:string",
				"minecraft:feather",
				"minecraft:carrot",
				"minecraft:warped_fungus"
		);
    }

    @SuppressWarnings("rawtypes")
    public static class StreamlinedRepairs extends ConfigSection {
        @RequiresAction(action = Action.RESTART)
        public ValidatedEnum<NetheriteRepairMaterials> netheriteRepairMaterial = new ValidatedEnum<>(NetheriteRepairMaterials.DIAMOND);
        public ValidatedBoolean modifyAnvilRepairUnitCosts = new ValidatedBoolean();
        public Armor armor = new Armor();
        public Tools tools = new Tools();
        public UniqueItems uniqueItems = new UniqueItems();
		public ValidatedBoolean vanillaRepairables = new ValidatedBoolean();
        @SuppressWarnings("unchecked")
        public ValidatedMap<String, String> modRepairableItems = (new ValidatedMap.Builder())
                .keyHandler(new ValidatedString("", itemOrItemTagEntry()))
                .valueHandler(new ValidatedString("diamond", itemOrItemTagEntry()))
                .defaults(Map.of(
                        "rearm:netherite_shield", "minecraft:diamond",
                        "rearm:netherite_bow", "minecraft:diamond",
                        "rearm:netherite_crossbow", "minecraft:diamond",
                        "#chalk:chalks", "minecraft:calcite"
                ))
                .build();
        @SuppressWarnings("unchecked")
        public ValidatedMap<String, Integer> modItemUnitCosts = (new ValidatedMap.Builder())
                .keyHandler(new ValidatedString("", itemOrItemTagEntry()))
                .valueHandler(new ValidatedInt(1, 9, 1))
                .defaults(Map.of(
                        "#farmersdelight:tools/knives", 1,
                        "rearm:netherite_bow", 3,
                        "rearm:netherite_crossbow", 3,
                        "rearm:netherite_shield", 3,
                        "#chalk:chalks", 2
                ))
                .build();
    }

	public static class ItemDestructionPrevention extends ConfigSection {
		public ValidatedEnum<DestructionPreventMode> mode = new ValidatedEnum<>(DestructionPreventMode.ALL);
		public ValidatedList<String> allowList = itemOrItemTagList();
	}

	public static class MendingRework extends ConfigSection {
		public ValidatedBoolean enabled = new ValidatedBoolean();
		public ValidatedBoolean repairOnShiftUse = new ValidatedBoolean();
		public ValidatedBoolean autoRepairOnBreak = new ValidatedBoolean();
		public ValidatedBoolean enableRegularMendingBehavior = new ValidatedBoolean(false);
	}

    public static class AnvilImprovements extends ConfigSection {
        public ValidatedBoolean modifyDegradationChance = new ValidatedBoolean();
        public ValidatedFloat degradationChance = new ValidatedFloat(6.0F, 100.0F, 0);
        public ValidatedBoolean freeUnenchantedRepairs = new ValidatedBoolean();
        public ValidatedBoolean noWorkCostIncreaseOnRepair = new ValidatedBoolean();
        public ValidatedBoolean noPriorWorkCost = new ValidatedBoolean(false);
        public ValidatedBoolean freeRenames = new ValidatedBoolean();
        public ValidatedBoolean noTooExpensive = new ValidatedBoolean();
        public ValidatedBoolean brokenAnvilState = new ValidatedBoolean();
        public ValidatedBoolean ironBlockAnvilRepair = new ValidatedBoolean();
    }

    public static class GrindstoneImprovements extends ConfigSection {
        public ValidatedBoolean repairCostReductionRecipe = new ValidatedBoolean();
        public ValidatedBoolean increasedDisenchantXpGain = new ValidatedBoolean();
    }

    @SuppressWarnings("rawtypes")
    public static class EnchantedBookLootTweaks extends ConfigSection {
        public ValidatedBoolean weightedLevels = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean additionalChestLoot = new ValidatedBoolean();
        @SuppressWarnings("unchecked") @RequiresAction(action = Action.RESTART)
        public ValidatedMap<Identifier, ChanceAndCount> bookLootLocations = (new ValidatedMap.Builder())
                .keyHandler(new ValidatedIdentifier(Identifier.withDefaultNamespace("chests/simple_dungeon")))
                .valueHandler(new ValidatedAny<>(new ChanceAndCount()))
                .defaults(Map.<Identifier, ChanceAndCount>ofEntries(
                        Map.entry(Identifier.parse("minecraft:chests/abandoned_mineshaft"), new ChanceAndCount(25, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/simple_dungeon"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/pillager_outpost"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/underwater_ruin_small"), new ChanceAndCount(20, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/underwater_ruin_big"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/shipwreck_treasure"), new ChanceAndCount(25, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/igloo_chest"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/desert_pyramid"), new ChanceAndCount(40, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/jungle_temple"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/buried_treasure"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/stronghold_corridor"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/stronghold_crossing"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/stronghold_library"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/woodland_mansion"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/ancient_city"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/nether_bridge"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/bastion_other"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/bastion_treasure"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("minecraft:chests/end_city_treasure"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("deeper_delvings:chests/crimson_mineshaft"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("deeper_delvings:chests/warped_mineshaft"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("deeper_delvings:chests/ocean_monument"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("deeper_delvings:chests/woodland_mansion"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("clifftree:chests/beached_treasure"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("trailiertales:chests/catacombs/corridor"), new ChanceAndCount(25, 1)),
                        Map.entry(Identifier.parse("trailiertales:chests/catacombs/coffin"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/bedroom"), new ChanceAndCount(25, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/altar"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/armory"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/garden"), new ChanceAndCount(35, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/mansion"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/secret"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/library"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("enderscape:mirestone_ruins/chest"), new ChanceAndCount(25, 1)),
                        Map.entry(Identifier.parse("enderscape:end_haven/chest"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("enderscape:end_city/vault"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("enderscape:end_city/elytra_vault"), new ChanceAndCount(50, 1))
                ))
                .build();
    }

    @SuppressWarnings("rawtypes")
    public static class ImprovedExperienceBottle extends ConfigSection {
        public ValidatedBoolean modifyXpReward = new ValidatedBoolean();
        public ValidatedInt minXp = new ValidatedInt(30, Integer.MAX_VALUE, 1);
        public ValidatedInt maxXp = new ValidatedInt(50, Integer.MAX_VALUE, 1);
        @RequiresAction(action = Action.RESTART) @NonSync @ClientModifiable
        public ValidatedBoolean renameToExperienceBottle = new ValidatedBoolean();
        @RequiresAction(action = Action.RESTART)
        public ValidatedBoolean additionalChestLoot = new ValidatedBoolean();
        @SuppressWarnings("unchecked") @RequiresAction(action = Action.RESTART)
        public ValidatedMap<Identifier, ChanceAndCount> bottleLootLocations = (new ValidatedMap.Builder())
                .keyHandler(new ValidatedIdentifier(Identifier.withDefaultNamespace("chests/simple_dungeon")))
                .valueHandler(new ValidatedAny<>(new ChanceAndCount()))
                .defaults(Map.<Identifier, ChanceAndCount>ofEntries(
                        Map.entry(Identifier.parse("minecraft:chests/abandoned_mineshaft"), new ChanceAndCount(75, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/simple_dungeon"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/desert_pyramid"), new ChanceAndCount(75, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/jungle_temple"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("minecraft:chests/pillager_outpost"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/igloo_chest"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/ruined_portal"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/village/village_temple"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/abandoned_camp_secret_chest"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/underwater_ruin_small"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/underwater_ruin_big"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/shipwreck_treasure"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/buried_treasure"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("minecraft:chests/trial_chambers/corridor"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/trial_chambers/reward"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/trial_chambers/reward_ominous"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("minecraft:chests/stronghold_corridor"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/stronghold_crossing"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/stronghold_library"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("minecraft:chests/woodland_mansion"), new ChanceAndCount(100, 3)),
                        Map.entry(Identifier.parse("minecraft:chests/ancient_city"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/nether_bridge"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/bastion_bridge"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/bastion_hoglin_stable"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/bastion_other"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("minecraft:chests/bastion_treasure"), new ChanceAndCount(100, 3)),
                        Map.entry(Identifier.parse("minecraft:chests/end_city_treasure"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("deeper_delvings:chests/ocean_monument"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("deeper_delvings:chests/woodland_mansion"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("deeper_delvings:chests/crimson_mineshaft"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("deeper_delvings:chests/warped_mineshaft"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("clifftree:chests/beached_treasure"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("trailiertales:chests/catacombs/corridor"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("trailiertales:chests/catacombs/coffin"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/altar"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/bedroom"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/mansion"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/library"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/armory"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/garden"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("enderscape:stronghold/chest/secret"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("enderscape:mirestone_ruins/chest"), new ChanceAndCount(50, 1)),
                        Map.entry(Identifier.parse("enderscape:end_haven/chest"), new ChanceAndCount(100, 1)),
                        Map.entry(Identifier.parse("enderscape:end_city/vault"), new ChanceAndCount(100, 2)),
                        Map.entry(Identifier.parse("enderscape:end_city/elytra_vault"), new ChanceAndCount(100, 2))
                ))
                .build();
    }

    public static class EnchantmentLimits extends ConfigSection {
        public ValidatedBoolean limitEnchantingTablePower = new ValidatedBoolean();
        public ValidatedInt enchantingTablePowerLimit = new ValidatedInt(10, 15, 1);
        public ValidatedBoolean limitEnchantedLootPower = new ValidatedBoolean();
        public ValidatedInt enchantedLootPowerLimit = new ValidatedInt(20, 50, 1);
        public ValidatedBoolean limitBookTradeLevel = new ValidatedBoolean();
        public ValidatedInt bookTradeLevelLimit = new ValidatedInt(1, Integer.MAX_VALUE, 1);
        public ValidatedBoolean limitBookTradeUses = new ValidatedBoolean();
        public ValidatedInt bookTradeUsesLimit = new ValidatedInt(3, Integer.MAX_VALUE, 1);
    }

	public static class ModIntegration extends ConfigSection {
		public Penchant penchant = new Penchant();
	}

	public static class Penchant extends ConfigSection {
		@RequiresAction(action = Action.RESTART)
		public ValidatedBoolean enableIntegration = new ValidatedBoolean();
		public ValidatedBoolean enableEnchantmentTiers = new ValidatedBoolean(true);
		public ValidatedList<Integer> tierXpCosts = new ValidatedInt(0, Integer.MAX_VALUE, 0)
                .toList(TAX_FREE_LEVELS_LOADED ? TFL_TIER_XP_COSTS : VANILLA_TIER_XP_COSTS);
		public ValidatedList<Integer> tierBookRequirements = new ValidatedInt(0, Integer.MAX_VALUE, 0)
                .toList(0, 3, 8, 13, 18);
		@SuppressWarnings({"unchecked", "rawtypes"})
		public ValidatedMap<Identifier, Integer> enchantmentTiers = (new ValidatedMap.Builder())
				.keyHandler(new ValidatedIdentifier(Identifier.withDefaultNamespace("efficiency")))
				.valueHandler(new ValidatedInt(1, Integer.MAX_VALUE, 1))
				.defaults(vanillaEnchantmentTiers())
				.build();
		public ValidatedBoolean countUniqueEnchantedBooks = new ValidatedBoolean(true);
		public ValidatedBoolean levelUpsRequireXp = new ValidatedBoolean(true);
		public ValidatedBoolean progressOnHostileKill = new ValidatedBoolean(true);
		@RequiresAction(action = Action.RESTART)
		public ValidatedBoolean overrideProgressCostFactors = new ValidatedBoolean(true);
		@RequiresAction(action = Action.RESTART)
		public ValidatedInt progressCostFactor = new ValidatedInt(16, Integer.MAX_VALUE, 1);
		@RequiresAction(action = Action.RESTART)
		public ValidatedInt armorProgressCostFactor = new ValidatedInt(32, Integer.MAX_VALUE, 1);
		public ValidatedBoolean replaceDisabledLootBooks = new ValidatedBoolean(true);

		public boolean adaptTierXpCostsToTaxFreeLevels() {
			List<Integer> otherDefaults = TAX_FREE_LEVELS_LOADED ? VANILLA_TIER_XP_COSTS : TFL_TIER_XP_COSTS;
			if (!tierXpCosts.get().equals(otherDefaults)) return false;
			tierXpCosts.validateAndSet(TAX_FREE_LEVELS_LOADED ? TFL_TIER_XP_COSTS : VANILLA_TIER_XP_COSTS);
			return true;
		}
	}

	private static final boolean TAX_FREE_LEVELS_LOADED = MultiLoaderUtil.INSTANCE.isModLoaded("taxfreelevels");
	private static final List<Integer> VANILLA_TIER_XP_COSTS = List.of(3, 5, 8, 11, 15);
	private static final List<Integer> TFL_TIER_XP_COSTS = List.of(4, 7, 10, 14, 18);

	private static Map<Identifier, Integer> vanillaEnchantmentTiers() {
		Map<Identifier, Integer> tiers = new LinkedHashMap<>();
		List<List<String>> enchantmentsByTier = List.of(
				List.of("efficiency", "knockback", "punch", "binding_curse", "vanishing_curse"),
				List.of(
						"protection", "fire_protection", "projectile_protection", "blast_protection",
						"feather_falling", "respiration", "aqua_affinity", "smite", "bane_of_arthropods",
						"flame", "lure", "mending", "unbreaking"
				),
				List.of(
						"sharpness", "sweeping_edge", "fire_aspect", "lunge", "power", "piercing",
						"quick_charge", "loyalty", "impaling", "silk_touch", "fortune", "looting",
						"luck_of_the_sea", "depth_strider", "frost_walker", "thorns", "infinity"
				),
				List.of("soul_speed", "multishot", "riptide", "channeling", "density", "breach"),
				List.of("swift_sneak", "wind_burst")
		);
		for (int i = 0; i < enchantmentsByTier.size(); i++) {
			for (String enchantment : enchantmentsByTier.get(i)) tiers.put(Identifier.withDefaultNamespace(enchantment), i + 1);
		}
		return tiers;
	}

    public static class Armor extends ConfigSection {
        public ValidatedInt headArmorUnits = new ValidatedInt(5, 9, 1);
        public ValidatedInt chestArmorUnits = new ValidatedInt(8, 9, 1);
        public ValidatedInt legArmorUnits = new ValidatedInt(7, 9, 1);
        public ValidatedInt footArmorUnits = new ValidatedInt(4, 9, 1);
        public ValidatedInt horseArmorUnits = new ValidatedInt(6, 9, 1);
        public ValidatedInt wolfArmorUnits = new ValidatedInt(6, 9, 1);
    }

    public static class Tools extends ConfigSection {
        public ValidatedInt pickaxeUnits = new ValidatedInt(3, 9, 1);
        public ValidatedInt axeUnits = new ValidatedInt(3, 9, 1);
        public ValidatedInt hoeUnits = new ValidatedInt(2, 9, 1);
        public ValidatedInt swordUnits = new ValidatedInt(2, 9, 1);
        public ValidatedInt shovelUnits = new ValidatedInt(1, 9, 1);
    }

    public static class UniqueItems extends ConfigSection {
        public ValidatedInt shieldUnits = new ValidatedInt(6, 9, 1);
        public ValidatedInt elytraUnits = new ValidatedInt(2, 9, 1);
        public ValidatedInt maceUnits = new ValidatedInt(2, 9, 1);
        public ValidatedInt whetstoneUnits = new ValidatedInt(6, 9, 1);
        public ValidatedInt bowUnits = new ValidatedInt(3, 9, 1);
        public ValidatedInt crossbowUnits = new ValidatedInt(3, 9, 1);
        public ValidatedInt flintAndSteelUnits = new ValidatedInt(1, 9, 1);
        public ValidatedInt shearsUnits = new ValidatedInt(2, 9, 1);
        public ValidatedInt tridentUnits = new ValidatedInt(3, 9, 1);
        public ValidatedInt brushUnits = new ValidatedInt(1, 9, 1);
        public ValidatedInt fishingRodUnits = new ValidatedInt(2, 9, 1);
        public ValidatedInt carrotOnAStickUnits = new ValidatedInt(1, 9, 1);
        public ValidatedInt warpedFungusOnAStickUnits = new ValidatedInt(1, 9, 1);
    }

    private static ValidatedList<String> itemOrItemTagList(String... defaults) {
        return new ValidatedString("", itemOrItemTagEntry()).toList(defaults);
    }

    private static AllowableStrings itemOrItemTagEntry() {
        return new AllowableStrings(ItemSuggestions.get()::contains, ItemSuggestions::get);
    }

    @Override
    public void onUpdateServer(@NotNull ServerUpdateContext context) {
        ModUtil.onUpdateConfig(context.getServer());
    }

    @Override
    public void onUpdateClient() {
        ModClientUtil.onUpdateConfig();
    }
}
