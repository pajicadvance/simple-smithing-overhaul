package me.pajic.simple_smithing_overhaul.recipe;

import me.pajic.simple_smithing_overhaul.SSO;
import me.pajic.simple_smithing_overhaul.items.ModItems;
import me.pajic.simple_smithing_overhaul.util.ModDataComponents;
import me.pajic.simple_smithing_overhaul.util.ModUtil;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.Optional;

//? >=26.1 {
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
//?} else {
/*import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.CraftingBookCategory;
*///?}

public class PortableItemRepairRecipe extends CustomRecipe {

    //? >=26.1 {
	public static final PortableItemRepairRecipe INSTANCE = new PortableItemRepairRecipe();
	public static final MapCodec<PortableItemRepairRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
	public static final StreamCodec<RegistryFriendlyByteBuf, PortableItemRepairRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	private final List<ItemStack> exampleInputs;
	private final ItemStack exampleOutput;

	private PortableItemRepairRecipe() {
		this(List.of(), ItemStack.EMPTY);
	}

	private PortableItemRepairRecipe(List<ItemStack> exampleInputs, ItemStack exampleOutput) {
		this.exampleInputs = exampleInputs.stream().map(ItemStack::copy).toList();
		this.exampleOutput = exampleOutput.copy();
	}

	public static @Nullable PortableItemRepairRecipe example(List<ItemStack> inputs, Level level) {
		ItemStack output = RecipeExamples.craft(INSTANCE, inputs, level);
		return output == null ? null : new PortableItemRepairRecipe(inputs, output);
	}

	public ItemStack exampleOutput() {
		return exampleOutput.copy();
	}

	@Override
	public @NotNull List<RecipeDisplay> display() {
		return exampleOutput.isEmpty() ? super.display() : RecipeExamples.display(exampleInputs, exampleOutput);
	}

	@Override
	public boolean isSpecial() {
		return exampleOutput.isEmpty();
	}
    //?} else {
    /*public PortableItemRepairRecipe() {
        super(CraftingBookCategory.MISC);
    }
    *///?}

    private record RepairPlan(ItemStack itemToRepair, ItemStack repairMaterial, List<ItemStack> repairableItems, int unitCost) {}

    @Override
    public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
        return plan(input) != null;
    }

    private static @Nullable RepairPlan plan(CraftingInput input) {
        List<ItemStack> whetstones = input.items().stream().filter(itemStack -> itemStack.is(ModItems.WHETSTONE)).toList();
        List<ItemStack> flint = input.items().stream().filter(itemStack -> itemStack.is(Items.FLINT)).toList();
        if ((whetstones.isEmpty() ^ flint.isEmpty()) && input.ingredientCount() <= 3) {
            if (whetstones.size() == 1) {
                ItemStack whetstone = whetstones.getFirst();
                List<ItemStack> repairableItems = input.items().stream().filter(itemStack ->
                        itemStack.isDamageableItem() && !itemStack.is(ModItems.WHETSTONE)).toList();
                if (!repairableItems.isEmpty()) {
                    ItemStack itemToRepair = repairableItems.getFirst();
                    if (itemToRepair.isDamaged() && canWhetstoneRepair(whetstone, itemToRepair)) {
                        return processRepair(input, itemToRepair, repairableItems, 0);
                    }
                }
            } else if (flint.size() == 1) {
                int flintCount = flint.getFirst().getCount();
                List<ItemStack> repairableItems = input.items().stream().filter(itemStack ->
                        itemStack.isDamageableItem() && !itemStack.is(Items.FLINT)).toList();
                if (!repairableItems.isEmpty()) {
                    ItemStack itemToRepair = repairableItems.getFirst();
                    if (itemToRepair.isDamaged() && !itemToRepair.isEnchanted()) {
                        return processRepair(input, itemToRepair, repairableItems, flintCount);
                    }
                }
            }
        }
        return null;
    }

    public static boolean canWhetstoneRepair(ItemStack whetstone, ItemStack item) {
        if (whetstone.getDamageValue() >= whetstone.getMaxDamage()) return false;
        ItemEnchantments whetstoneEnchantments = whetstone.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        return item.getEnchantments().entrySet().stream().allMatch(entry -> whetstoneEnchantments.getLevel(entry.getKey()) > 0);
    }

    @SuppressWarnings("DataFlowIssue")
    private static @Nullable RepairPlan processRepair(CraftingInput input, ItemStack itemToRepair, List<ItemStack> repairableItems, int flintCount) {
        int unitCost = ModUtil.determineUnitCost(itemToRepair);
        int damageRepairedPerUnit = Mth.ceil((float) itemToRepair.getMaxDamage() / unitCost);
        int unitsToMaxRepair = itemToRepair.getDamageValue() / damageRepairedPerUnit;
        ItemStack repairMaterial = input.items().stream().filter(itemStack ->
                ModUtil.isValidRepairItem(itemToRepair, itemStack)
        ).findFirst().orElse(ItemStack.EMPTY);
        boolean flintMaterialValid = false;
        if (flintCount > 0) for (String s : SSO.CONFIG.portableItemRepair.flintMaterialWhitelist.get()) {
			try {
				if (s.startsWith("#")) {
					if (repairMaterial.is(TagKey.create(Registries.ITEM, Identifier.tryParse(s.substring(1))))) {
						flintMaterialValid = true;
						break;
					}
				} else {
					Optional<Item> opt = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(s));
					if (opt.isPresent() && repairMaterial.is(opt.get())) {
						flintMaterialValid = true;
						break;
					}
				}
			} catch (Throwable t) {
				SSO.LOGGER.warn("Unable to load flint material whitelist entry {}, skipping: {}", s, t.getMessage());
			}
		}
		boolean valid = !repairMaterial.isEmpty() && ModUtil.count(repairMaterial) <= unitsToMaxRepair + 1 && (flintCount == 0 || (flintMaterialValid && flintCount >= ModUtil.count(repairMaterial)));
        return valid ? new RepairPlan(itemToRepair, repairMaterial, repairableItems, unitCost) : null;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingInput input/*? <26.1 {*//*, @Nullable HolderLookup.Provider registries*//*?}*/) {
        RepairPlan plan = plan(input);
        if (plan == null) return ItemStack.EMPTY;
        ItemStack outputItem = plan.itemToRepair().copy();
        outputItem.setDamageValue(
                outputItem.getDamageValue() - (Mth.ceil((float) outputItem.getMaxDamage() / plan.unitCost()) * ModUtil.count(plan.repairMaterial()))
        );
        outputItem.set(ModDataComponents.REPAIR_COUNT, outputItem.getOrDefault(ModDataComponents.REPAIR_COUNT, 0) + 1);
        return outputItem;
    }

    @Override
    public @NotNull NonNullList<ItemStack> getRemainingItems(@NotNull CraftingInput input) {
        RepairPlan plan = plan(input);
        NonNullList<ItemStack> remainingItems = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        if (plan == null) return remainingItems;
        ItemStack repairMaterial = plan.repairMaterial();
        List<ItemStack> repairableItems = plan.repairableItems();
        List<ItemStack> otherGear = repairableItems.subList(1, repairableItems.size());
        RandomSource random = RandomSource.create();
		int count = ModUtil.count(repairMaterial);
        for (int i = 0; i < remainingItems.size(); i++) {
            ItemStack itemStack = input.getItem(i);
            if (itemStack.is(ModItems.WHETSTONE)) {
                float degradationChance = SSO.CONFIG.anvilImprovements.modifyDegradationChance.get() ?
                        SSO.CONFIG.anvilImprovements.degradationChance.get() / 50 : 0.24F;
                for (int j = 0; j < count; j ++) if (random.nextFloat() < degradationChance) {
                    itemStack.setDamageValue(itemStack.getDamageValue() + 1);
                }
                remainingItems.set(i, itemStack.copy());
            } else if (itemStack.is(Items.FLINT)) {
                ItemStack updated = new ItemStack(Items.FLINT);
                updated.setCount(itemStack.getCount() - count);
                itemStack.setCount(0);
                remainingItems.set(i, updated);
            } else if (ItemStack.isSameItemSameComponents(itemStack, repairMaterial)) {
				ItemStack updated = new ItemStack(repairMaterial.getItem());
				updated.setCount(itemStack.getCount() - count);
				itemStack.setCount(0);
				remainingItems.set(i, updated);
			} else if (otherGear.contains(itemStack)) {
                remainingItems.set(i, itemStack.copy());
            } else if (!ItemStack.isSameItemSameComponents(itemStack, repairMaterial) && !itemStack.is(repairableItems.getFirst().getItem())) {
                remainingItems.set(i, new ItemStack(itemStack.getItem()));
            }
        }
        return remainingItems;
    }

    @Override
    public @NotNull RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipeSerializers.PORTABLE_ITEM_REPAIR;
    }

    //? <26.1 {
    /*@Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 4;
    }
    *///?}
}
