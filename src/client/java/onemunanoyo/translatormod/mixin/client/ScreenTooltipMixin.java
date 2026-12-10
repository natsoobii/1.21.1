package onemunanoyo.translatormod.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import onemunanoyo.translatormod.TranslationHandler;
import onemunanoyo.translatormod.config.TranslatorConfig;
import onemunanoyo.translatormod.util.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.21.1: item tooltips are built by the static {@code Screen.getTooltipFromItem(MinecraftClient, ItemStack)}
 * (the instance overload used by HandledScreen delegates to it), so we hook that one.
 * {@code require = 0}: if the target ever goes missing, only tooltip translation is lost
 * instead of the whole mod failing to load.
 */
@Mixin(Screen.class)
public class ScreenTooltipMixin {

	@Inject(
			method = "getTooltipFromItem(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/item/ItemStack;)Ljava/util/List;",
			at = @At("RETURN"),
			cancellable = true,
			require = 0
	)
	private static void translateTooltip(MinecraftClient client, ItemStack stack, CallbackInfoReturnable<List<Text>> cir) {
		TranslatorConfig config = TranslatorConfig.getInstance();
		if (!config.enabled || !config.translateTooltips) return;
		if (config.resolveTargetLang() == null) return;

		List<Text> original = cir.getReturnValue();
		if (original == null || original.isEmpty()) return;

		List<Text> result = new ArrayList<>(original);
		for (int i = 0; i < result.size(); i++) {
			String text = result.get(i).getString();
			if (text.isBlank()) continue;
			String cached = TranslationHandler.getCachedTranslation(text);
			if (cached != null && !cached.equals(text)) {
				result.set(i, I18n.translate("translatormod.chat.tooltip_translated", text, cached));
			}
		}
		cir.setReturnValue(result);
	}
}
