package me.pajic.simple_smithing_overhaul.mixin.client.penchant;

//? fabric && >=26.1 {

import archives.tater.penchant.client.gui.screen.PenchantmentScreen;
import archives.tater.penchant.client.gui.widget.EnchantmentSlotWidget;
import archives.tater.penchant.menu.PenchantmentMenu;
import archives.tater.penchant.util.PenchantmentHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import me.pajic.simple_smithing_overhaul.compat.penchant.PenchantLevelUpSlotWidget;
import me.pajic.simple_smithing_overhaul.compat.penchant.PenchantLevelUps;
import net.minecraft.client.Minecraft;
//? >=26.4-alpha {
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
//?} else {
/*import net.minecraft.client.gui.components.events.GuiEventListener;
*///?}
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Objects;

@IfModLoaded("penchant")
@Mixin(PenchantmentScreen.class)
public class PenchantmentScreenMixin {

	//? >=26.4-alpha {
	@WrapOperation(
			method = "init",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"
			)
	)
	private LayoutElement useLevelUpWidget(LinearLayout instance, LayoutElement widget, Operation<LayoutElement> original) {
		return original.call(instance, replaceWidget((PenchantmentScreen) (Object) this, widget));
	}
	//?} else {
	/*@WrapOperation(
			method = "init",
			at = @At(
					value = "INVOKE",
					target = "Larchives/tater/penchant/client/gui/screen/PenchantmentScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"
			)
	)
	private GuiEventListener useLevelUpWidget(PenchantmentScreen instance, GuiEventListener widget, Operation<GuiEventListener> original) {
		return original.call(instance, replaceWidget(instance, widget));
	}
	*///?}

	@Unique
	@SuppressWarnings("unchecked")
	private static <T> T replaceWidget(PenchantmentScreen screen, T widget) {
		PenchantmentMenu menu = screen.getMenu();
		if (PenchantLevelUps.isEnabled() && !menu.isDisenchanting() && widget instanceof EnchantmentSlotWidget slotWidget) {
			Holder<Enchantment> enchantment = ((EnchantmentSlotWidgetAccessor) slotWidget).sso$getEnchantment();
			ItemStack stack = menu.getEnchantingStack();
			int pendingLevels = PenchantLevelUps.getPendingLevels(stack, enchantment);
			if (pendingLevels > 0) {
				boolean hasEnoughXp = Objects.requireNonNull(Minecraft.getInstance().player).hasInfiniteMaterials()
						|| PenchantmentHelper.getXpLevelCost(enchantment) <= menu.getPlayerXp();
				return (T) new PenchantLevelUpSlotWidget(
						slotWidget.getX(),
						slotWidget.getY(),
						enchantment,
						stack.getEnchantments().getLevel(enchantment),
						pendingLevels,
						hasEnoughXp
				);
			}
		}
		return widget;
	}
}
//?}
