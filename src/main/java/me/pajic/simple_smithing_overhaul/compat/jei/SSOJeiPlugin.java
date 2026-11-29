package me.pajic.simple_smithing_overhaul.compat.jei;

import dev.kikugie.fletching_table.annotation.fabric.Entrypoint;
import me.pajic.simple_smithing_overhaul.SSO;
import me.pajic.simple_smithing_overhaul.items.ModItems;
import me.pajic.simple_smithing_overhaul.recipe.PortableItemRepairRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

//? >=26.1 {
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//?} else {
/*import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
*///?}

@JeiPlugin
@Entrypoint("jei_mod_plugin")
public class SSOJeiPlugin implements IModPlugin {

    @Override
    public @NotNull Identifier getPluginUid() {
        return SSO.id("jei");
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
        //? <26.1 {
        /*PortableItemRepairRecipe repairRecipe = new PortableItemRepairRecipe();
        *///?}
        for (Item tool : List.of(Items.IRON_PICKAXE, Items.IRON_SWORD, Items.IRON_CHESTPLATE)) {
            ItemStack damaged = new ItemStack(tool);
            damaged.setDamageValue(damaged.getMaxDamage() * 3 / 4);
            String name = BuiltInRegistries.ITEM.getKey(tool).getPath();
            for (Item repairer : List.of(ModItems.WHETSTONE, Items.FLINT)) {
                List<ItemStack> inputs = List.of(new ItemStack(repairer), damaged.copy(), new ItemStack(Items.IRON_INGOT));
                String path = "portable_repair/" + BuiltInRegistries.ITEM.getKey(repairer).getPath() + "/" + name;
                //? >=26.1 {
                PortableItemRepairRecipe recipe = PortableItemRepairRecipe.example(inputs, level);
                if (recipe != null) recipes.add(holder(path, recipe));
                //?} else {
                /*CraftingInput input = CraftingInput.of(inputs.size(), 1, inputs.stream().map(ItemStack::copy).toList());
                if (!repairRecipe.matches(input, level)) continue;
                ItemStack output = repairRecipe.assemble(input, level.registryAccess());
                if (output.isEmpty()) continue;
                NonNullList<Ingredient> ingredients = NonNullList.create();
                inputs.forEach(stack -> ingredients.add(Ingredient.of(stack)));
                recipes.add(holder(path, new ShapelessRecipe("", CraftingBookCategory.MISC, output, ingredients)));
                *///?}
            }
        }
        registration.addRecipes(RecipeTypes.CRAFTING, recipes);
    }

    private static RecipeHolder<CraftingRecipe> holder(String path, CraftingRecipe recipe) {
        //? >=26.1 {
        return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, SSO.id("jei/" + path)), recipe);
        //?} else {
        /*return new RecipeHolder<>(SSO.id("jei/" + path), recipe);
        *///?}
    }
}
