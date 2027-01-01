package rzk.wirelessredstone.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;

public class WorldOverlayRendererFabric {
	public static void render(WorldRenderContext context) {
		var world = context.world();
		var cameraPosition = context.camera().getPosition();
		var tickDelta = context.tickDelta();
		WorldOverlayRenderer.render(world, cameraPosition, tickDelta);
	}
}
