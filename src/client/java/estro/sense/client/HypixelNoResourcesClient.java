package estro.sense.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HypixelNoResourcesClient implements ClientModInitializer {

	public static final String MODID = "hypixel-no-resources";
	public static final Logger LOG = LoggerFactory.getLogger("noresources");

	private static final int OPEN_KEY = GLFW.GLFW_KEY_0;
	private boolean keyDownLast;

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MODID, path);
	}

	@Override
	public void onInitializeClient() {
		TextureOverrides.load();

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			long win = mc.getWindow().handle();
			boolean down = win != 0L && GLFW.glfwGetKey(win, OPEN_KEY) == GLFW.GLFW_PRESS;
			if (down && !keyDownLast && mc.player != null && mc.gui.screen() == null) {
				TextureOverrideScreen.open();
			}
			keyDownLast = down;
		});

		LOG.info("[Hypixel No Resources] Click 0 to open");
	}
}
