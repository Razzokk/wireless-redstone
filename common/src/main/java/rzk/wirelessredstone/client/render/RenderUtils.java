package rzk.wirelessredstone.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RenderUtils {
	public static void drawLine(VertexConsumer consumer, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int argb) {
		var lenX = maxX - minX;
		var lenY = maxY - minY;
		var lenZ = maxZ - minZ;
		var len = Mth.sqrt(lenX * lenX + lenY * lenY + lenZ * lenZ);

		lenX /= len;
		lenY /= len;
		lenZ /= len;

		// TODO: replace with more efficient normal variant (no calc with sqrt)
		consumer.vertex(minX, minY, minZ)
			.color(argb)
			.normal(lenX, lenY, lenZ)
			.endVertex();

		consumer.vertex(maxX, maxY, maxZ)
			.color(argb)
			.normal(lenX, lenY, lenZ)
			.endVertex();
	}

	public static void drawOutlineShape(VertexConsumer consumer, VoxelShape shape, double offsetX, double offsetY, double offsetZ, int argb) {
		shape.forAllEdges((minX, minY, minZ, maxX, maxY, maxZ) ->
			drawLine(consumer,
				(float) (minX + offsetX),
				(float) (minY + offsetY),
				(float) (minZ + offsetZ),
				(float) (maxX + offsetX),
				(float) (maxY + offsetY),
				(float) (maxZ + offsetZ),
				argb)
		);
	}
}
