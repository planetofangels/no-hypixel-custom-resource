package estro.sense.client;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class TextureOverrideScreen extends Screen {

	private static final List<Item> ALL = BuiltInRegistries.ITEM.stream()
			.filter(it -> it != Items.AIR)
			.toList();

	private static final int COLS = 9;
	private static final int ROWS = 5;
	private static final int CELL = 18;
	private static final int PAGE = COLS * ROWS;
	private static final int ROW_H = 14;

	private EditBox nameBox;
	private EditBox searchBox;

	private List<Item> shown = ALL;
	private int page;
	private Item picked = Items.DANDELION;

	// left rule list
	private int listX, listY, listW, listH;
	private double listScroll;

	// item grid
	private int gridX, gridY;

	public TextureOverrideScreen() {
		super(Component.literal("Texture Overrides"));
	}

	public static void open() {
		Minecraft.getInstance().setScreenAndShow(new TextureOverrideScreen());
	}

	private int panelW() {
		return Math.min(this.width - 20, 950);
	}

	private int panelH() {
		return Math.min(this.height - 20, 330);
	}

	@Override
	protected void init() {
		int w = panelW();
		int h = panelH();
		int left = (this.width - w) / 2;
		int top = (this.height - h) / 2;

		listX = left + 10;
		listY = top + 36;
		listW = 240;
		listH = h - 46;

		int rx = left + 270;
		int rw = w - (rx - left) - 10;
		int inputW = Math.min(rw, 320);

		nameBox = new EditBox(this.font, rx, top + 30, inputW, 18, Component.literal("Item Name Contains"));
		nameBox.setMaxLength(128);
		addRenderableWidget(nameBox);

		searchBox = new EditBox(this.font, rx, top + 92, inputW, 18, Component.literal("Search items"));
		searchBox.setMaxLength(64);
		searchBox.setResponder(this::search);
		addRenderableWidget(searchBox);

		gridX = rx;
		gridY = top + 118;
		int gridBottom = gridY + ROWS * CELL;

		addRenderableWidget(Button.builder(Component.literal("<"), b -> flip(-1)).bounds(gridX, gridBottom + 4, 40, 18).build());
		addRenderableWidget(Button.builder(Component.literal(">"), b -> flip(1)).bounds(gridX + COLS * CELL - 40, gridBottom + 4, 40, 18).build());
		addRenderableWidget(Button.builder(Component.literal("Add Rule"), b -> add()).bounds(rx, gridBottom + 26, Math.min(rw, 160), 18).build());

		setFocused(nameBox);
	}

	private void search(String q) {
		q = q.toLowerCase(Locale.ROOT).trim();
		if (q.isEmpty()) {
			shown = ALL;
		} else {
			final String needle = q;
			shown = ALL.stream().filter(it ->
					BuiltInRegistries.ITEM.getKey(it).toString().contains(needle)
					|| it.getDefaultInstance().getHoverName().getString().toLowerCase(Locale.ROOT).contains(needle)
			).toList();
		}
		page = 0;
	}

	private void flip(int dir) {
		int max = Math.max(0, (shown.size() - 1) / PAGE);
		page = Math.max(0, Math.min(max, page + dir));
	}

	private void add() {
		String contains = nameBox.getValue().trim();
		if (contains.isEmpty()) return;
		TextureOverrides.addRule(contains, BuiltInRegistries.ITEM.getKey(picked));
		nameBox.setValue("");
	}

	private double maxScroll() {
		int content = TextureOverrides.rules().size() * ROW_H;
		return Math.max(0, content - listH);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float dt) {
		g.fill(0, 0, this.width, this.height, 0xC0101018);

		int w = panelW();
		int h = panelH();
		int left = (this.width - w) / 2;
		int top = (this.height - h) / 2;
		int rx = left + 270;

		g.fill(left, top, left + w, top + h, 0xF01A1A22);
		g.text(this.font, "Texture Overrides", left + 10, top + 6, 0xFFFFFFFF, false);

		// left list
		g.text(this.font, "Rules (click to remove)", listX, top + 24, 0xFFCFCFCF, false);
		g.fill(listX - 2, listY - 2, listX + listW + 2, listY + listH + 2, 0x40000000);

		List<TextureOverrides.Rule> rules = TextureOverrides.rules();
		g.enableScissor(listX, listY, listX + listW, listY + listH);
		for (int i = 0; i < rules.size(); i++) {
			int ry = listY + i * ROW_H - (int) listScroll;
			if (ry + ROW_H < listY || ry > listY + listH) continue;

			boolean hot = mx >= listX && mx < listX + listW && my >= ry && my < ry + ROW_H;
			if (hot) g.fill(listX, ry, listX + listW, ry + ROW_H, 0x40FF5555);

			TextureOverrides.Rule r = rules.get(i);
			g.text(this.font, r.nameContains + " > " + r.replaceWith, listX + 2, ry + 3, 0xFFFFFFFF, false);
		}
		g.disableScissor();

		// right side
		g.text(this.font, "Item Name Contains:", rx, top + 18, 0xFFCFCFCF, false);
		g.text(this.font, "Replace With:", rx, top + 54, 0xFFCFCFCF, false);

		ItemStack pick = picked.getDefaultInstance();
		g.item(pick, rx, top + 64);
		g.text(this.font, pick.getHoverName().getString(), rx + 22, top + 68, 0xFFFFFFFF, false);

		g.text(this.font, "Pick item:", rx, top + 82, 0xFFCFCFCF, false);

		int start = page * PAGE;
		for (int i = 0; i < PAGE; i++) {
			int idx = start + i;
			if (idx >= shown.size()) break;

			int x = gridX + (i % COLS) * CELL;
			int y = gridY + (i / COLS) * CELL;

			boolean hot = mx >= x && mx < x + 16 && my >= y && my < y + 16;
			g.fill(x - 1, y - 1, x + 17, y + 17, hot ? 0x80FFFFFF : 0x40000000);
			g.item(shown.get(idx).getDefaultInstance(), x, y);
		}

		int max = Math.max(0, (shown.size() - 1) / PAGE);
		g.text(this.font, "Page " + (page + 1) + "/" + (max + 1), gridX + COLS * CELL / 2 - 24, gridY + ROWS * CELL + 9, 0xFFAAAAAA, false);

		super.extractRenderState(g, mx, my, dt);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
		double mx = e.x();
		double my = e.y();

		// left list: click a row to remove it
		if (e.button() == 0 && mx >= listX && mx < listX + listW && my >= listY && my < listY + listH) {
			int row = (int) ((my - listY + listScroll) / ROW_H);
			if (row >= 0 && row < TextureOverrides.rules().size()) {
				TextureOverrides.removeRule(row);
				listScroll = Math.min(listScroll, maxScroll());
				return true;
			}
		}

		if (e.button() == 0) {
			int start = page * PAGE;
			for (int i = 0; i < PAGE; i++) {
				int idx = start + i;
				if (idx >= shown.size()) break;

				int x = gridX + (i % COLS) * CELL;
				int y = gridY + (i / COLS) * CELL;
				if (mx >= x && mx < x + 16 && my >= y && my < y + 16) {
					picked = shown.get(idx);
					return true;
				}
			}
		}
		return super.mouseClicked(e, dbl);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double sx, double sy) {
		if (mx >= listX && mx < listX + listW && my >= listY && my < listY + listH) {
			listScroll = Math.max(0, Math.min(maxScroll(), listScroll - sy * ROW_H));
			return true;
		}
		return super.mouseScrolled(mx, my, sx, sy);
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (e.key() == GLFW.GLFW_KEY_ESCAPE) {
			onClose();
			return true;
		}
		return super.keyPressed(e);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
