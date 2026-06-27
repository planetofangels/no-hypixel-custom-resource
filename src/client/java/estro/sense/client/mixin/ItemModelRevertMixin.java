package estro.sense.client.mixin;

import estro.sense.client.TextureOverrides;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemModelResolver.class)
public class ItemModelRevertMixin {

	@Redirect(
		method = "appendItemLayers",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
		)
	)
	private Object hypixelNoResources$revertItemModel(ItemStack stack, DataComponentType<?> type) {
		if (type != DataComponents.ITEM_MODEL || stack.has(DataComponents.PROFILE)) {
			return stack.get(type);
		}

		Identifier override = TextureOverrides.modelFor(stack);
		if (override != null) {
			return override;
		}

		Identifier vanilla = stack.getItem().components().get(DataComponents.ITEM_MODEL);
		return vanilla != null ? vanilla : stack.get(type);
	}
}
