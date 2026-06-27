package estro.sense.client.mixin;

import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// null = vanilla tooltip bg
@Mixin(TooltipRenderUtil.class)
public class TooltipStyleRevertMixin {

	@ModifyVariable(method = "extractTooltipBackground", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private static Identifier hypixelNoResources$forceVanillaTooltip(Identifier style) {
		return null;
	}
}
