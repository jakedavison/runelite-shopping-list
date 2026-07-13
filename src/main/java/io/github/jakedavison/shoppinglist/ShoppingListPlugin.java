package io.github.jakedavison.shoppinglist;

import com.google.inject.Provides;
import io.github.jakedavison.shoppinglist.ge.GrandExchangeWatcher;
import io.github.jakedavison.shoppinglist.recipe.RecipeService;
import io.github.jakedavison.shoppinglist.store.ShoppingListStore;
import io.github.jakedavison.shoppinglist.ui.ShoppingListPanel;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

import javax.inject.Inject;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@PluginDescriptor(
	name = "Shopping List",
	description = "Shopping lists with GE prices, auto-check-off on inventory, GE pending status, and recipe expansion",
	tags = {"ge", "grand exchange", "shopping", "recipes", "crafting"}
)
public class ShoppingListPlugin extends Plugin {
	@Inject private Client client;
	@Inject private ClientToolbar clientToolbar;
	@Inject private ItemManager itemManager;
	@Inject private ConfigManager configManager;
	@Inject private ShoppingListStore store;
	@Inject private ShoppingListPanel panel;
	@Inject private GrandExchangeWatcher geWatcher;
	@Inject private RecipeService recipeService;
	@Inject private ClientThread clientThread;

	private NavigationButton navButton;

	@Provides
	ShoppingListConfig provideConfig(ConfigManager configManager) {
		return configManager.getConfig(ShoppingListConfig.class);
	}

	@Override
	protected void startUp() throws Exception {
		store.load();
		store.setListener(d -> clientThread.invokeLater(() -> panel.rebuild()));
		panel.init();

		navButton = NavigationButton.builder()
			.tooltip("Shopping List")
			.icon(createIcon())
			.priority(10)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		log.info("Shopping List plugin started");
	}

	@Override
	protected void shutDown() throws Exception {
		if (navButton != null) {
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
		store.save();
		geWatcher.reset();
		log.info("Shopping List plugin stopped");
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event) {
		if (event.getContainerId() != InventoryID.INVENTORY.getId()) {
			return;
		}
		ItemContainer container = event.getItemContainer();
		if (container == null) {
			return;
		}
		Map<Integer, Integer> counts = new HashMap<>();
		for (Item item : container.getItems()) {
			if (item.getId() <= 0) continue;
			counts.merge(item.getId(), item.getQuantity(), Integer::sum);
		}
		for (var list : store.get().getLists().values()) {
			for (var listItem : list.getItems()) {
				int have = counts.getOrDefault(listItem.getItemId(), 0);
				if (have != listItem.getAcquiredQty()) {
					list.setAcquiredQty(listItem.getItemId(), have);
				}
			}
		}
		store.save();
		clientThread.invokeLater(() -> panel.rebuild());
	}

	@Subscribe
	public void onGameTick(GameTick tick) {
		geWatcher.onGameTick(tick);
	}

	private BufferedImage createIcon() {
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		try {
			g.setColor(new Color(220, 160, 0));
			g.fillRoundRect(2, 3, 12, 9, 2, 2);
			g.setColor(new Color(60, 40, 0));
			g.drawRoundRect(2, 3, 12, 9, 2, 2);
			g.setColor(new Color(220, 160, 0));
			g.fillArc(5, 8, 3, 3, 0, 360);
			g.fillArc(10, 8, 3, 3, 0, 360);
		} finally {
			g.dispose();
		}
		return img;
	}
}
