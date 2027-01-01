package rzk.wirelessredstone.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import rzk.wirelessredstone.config.WRConfig;
import rzk.wirelessredstone.item.LinkerItem;
import rzk.wirelessredstone.item.SnifferItem;
import rzk.wirelessredstone.registry.ModItems;

import static net.minecraft.util.FastColor.ARGB32;

public class WorldOverlayRenderer
{
	public static void render(Level level, Vec3 cameraPosition, float tickDelta) {
		var player = Minecraft.getInstance().player;
		var stack = player.getMainHandItem();
		if (stack.is(ModItems.frequencySniffer)) renderSnifferHighlights(level, player, stack, cameraPosition);
		else if (stack.is(ModItems.linker)) renderLinkerTarget(level, player, stack, cameraPosition, tickDelta);
	}

	private static void renderShapeAt(Level level, BlockPos pos, VertexConsumer consumer, Vec3 cameraPos, int argb) {
		var state = level.getBlockState(pos);
		var shape = state.getShape(level, pos);
		var offsetX = pos.getX() - cameraPos.x;
		var offsetY = pos.getY() - cameraPos.y;
		var offsetZ = pos.getZ() - cameraPos.z;
		RenderUtils.drawOutlineShape(consumer, shape, offsetX, offsetY, offsetZ, argb);
	}

	private static void renderSnifferHighlights(Level level, Player player, ItemStack stack, Vec3 cameraPos) {
		var coords = SnifferItem.getHighlightedBlocks(stack);
		if (coords == null) coords = SnifferItem.getHighlightedBlocks(player.getOffhandItem());
		if (coords == null) return;

		var color = ARGB32.opaque(WRConfig.highlightColor.value);
		var bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
		var consumer = bufferSource.getBuffer(ModRenderTypes.LINES_THROUGH_BLOCKS);

		for (var pos : coords) {
			if (!player.shouldRender(pos.getX(), pos.getY(), pos.getZ())) continue;
			renderShapeAt(level, pos, consumer, cameraPos, color);
		}

		bufferSource.endLastBatch();
	}

	private static void renderLinkerTarget(Level level, Player player, ItemStack stack, Vec3 cameraPos, float tickDelta) {
		BlockPos target = LinkerItem.getTarget(stack);
		if (target == null) target = LinkerItem.getTarget(player.getOffhandItem());
		if (target == null || !player.shouldRender(target.getX(), target.getY(), target.getZ())) return;

		var time = ((level.getGameTime() + tickDelta) % 40) / 20;
		float alpha;

		if (time <= 1) {
			alpha = (3 - 2 * time) * time * time;
		}
		else {
			time -= 1;
			alpha = 1 - (3 - 2 * time) * time * time;
		}

		var color = ARGB32.color(FastColor.as8BitChannel(alpha), WRConfig.linkerTargetColor.value);
		var bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
		var consumer = bufferSource.getBuffer(ModRenderTypes.LINES_THROUGH_BLOCKS);
		renderShapeAt(level, target, consumer, cameraPos, color);
		bufferSource.endLastBatch();
	}
}
