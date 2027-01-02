package rzk.wirelessredstone.mixin;

import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.ItemStackComponentizationFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(ItemStackComponentizationFix.class)
public abstract class ItemStackComponentizationFixMixin {
	@Inject(method = "fixItemStack", at = @At("TAIL"), remap = false)
	private static void onFixItemStack(ItemStackComponentizationFix.ItemStackData itemStackData, Dynamic<?> tag, CallbackInfo ci) {
		// Fix frequency component
		if (itemStackData.is(Set.of(
			"wirelessredstone:remote",
			"wirelessredstone:frequency_sniffer",
			"wirelessredstone:frequency_tool"
		))) {
			itemStackData.moveTagToComponent("frequency", "wirelessredstone:frequency");
			return;
		}

		// Fix target component
		if (itemStackData.is("wirelessredstone:linker")) {
			itemStackData.moveTagToComponent("target", "wirelessredstone:target");
			return;
		}
	}

	@Inject(method = "fixBlockEntityTag", at = @At("TAIL"), remap = false, cancellable = true)
	private static <T> void onFixBlockEntityTag(ItemStackComponentizationFix.ItemStackData itemStackData, Dynamic<T> tag, String entityId, CallbackInfoReturnable<Dynamic<T>> cir) {
		cir.setReturnValue(switch (entityId) {
			// Fix frequency component
			case "wirelessredstone:redstone_transmitter_block_entity",
				 "wirelessredstone:redstone_receiver_block_entity" -> {
				itemStackData.setComponent("wirelessredstone:frequency", tag.get("frequency"));
				yield tag.remove("frequency");
			}
			default -> tag;
		});
	}
}
