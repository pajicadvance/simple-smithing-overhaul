package me.pajic.simple_smithing_overhaul.compat.penchant;

//? fabric && >=26.1 {

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import me.pajic.simple_smithing_overhaul.SSO;
import me.pajic.simple_smithing_overhaul.compat.EDCompat;
import me.pajic.simple_smithing_overhaul.mixson.MixsonHelper;
import me.pajic.simple_smithing_overhaul.util.CompatFlags;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class PenchantLootBooks {

	public static void init() {
		MixsonHelper.registerMultiJson(
				"Replace disabled enchanted books in Penchant loot modifications with random enchanted books",
				index -> index.id().getNamespace().equals("penchant") && index.id().getPath().startsWith("penchant/loot_modification/"),
				context -> {
					if (!CompatFlags.ED_LOADED || !SSO.CONFIG.modIntegration.penchant.replaceDisabledLootBooks.get()) return;
					JsonArray pools = context.getFile().getAsJsonObject().getAsJsonArray("pools");
					if (pools == null) return;
					for (JsonElement pool : pools) {
						JsonArray entries = pool.getAsJsonObject().getAsJsonArray("entries");
						if (entries == null) continue;
						for (JsonElement element : entries) {
							JsonObject entry = element.getAsJsonObject();
							if (!entry.has("name") || !entry.get("name").getAsString().equals("minecraft:book")) continue;
							if (!hasOnlyDisabledEnchantments(entry.get("modifier"))) continue;
							JsonObject modifier = new JsonObject();
							modifier.addProperty("type", "minecraft:enchant_randomly");
							modifier.addProperty("options", "#minecraft:on_random_loot");
							entry.add("modifier", modifier);
						}
					}
				}
		);
	}

	private static boolean hasOnlyDisabledEnchantments(@Nullable JsonElement modifier) {
		if (modifier == null) return false;
		List<JsonObject> functions = new ArrayList<>();
		if (modifier.isJsonArray()) modifier.getAsJsonArray().forEach(e -> functions.add(e.getAsJsonObject()));
		else functions.add(modifier.getAsJsonObject());
		boolean found = false;
		for (JsonObject function : functions) {
			if (!function.has("type") || !function.get("type").getAsString().equals("minecraft:set_enchantments")) continue;
			JsonObject enchantments = function.getAsJsonObject("enchantments");
			if (enchantments == null) continue;
			for (String id : enchantments.keySet()) {
				Identifier identifier = Identifier.tryParse(id);
				if (identifier == null || !EDCompat.isDisabledInLoot(identifier)) return false;
				found = true;
			}
		}
		return found;
	}
}
//?}
