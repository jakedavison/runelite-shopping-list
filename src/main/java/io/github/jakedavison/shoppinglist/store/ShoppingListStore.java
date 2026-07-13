package io.github.jakedavison.shoppinglist.store;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.github.jakedavison.shoppinglist.ShoppingListConfig;
import io.github.jakedavison.shoppinglist.data.ItemStatus;
import io.github.jakedavison.shoppinglist.data.ShoppingList;
import io.github.jakedavison.shoppinglist.data.ShoppingListData;
import io.github.jakedavison.shoppinglist.data.ShoppingListItem;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Map;
import java.util.function.Consumer;

@Slf4j
@Singleton
public class ShoppingListStore {
	private final ConfigManager configManager;
	private final Gson gson;
	private ShoppingListData data;
	private Consumer<ShoppingListData> listener;

	@Inject
	public ShoppingListStore(ConfigManager configManager) {
		this.configManager = configManager;
		this.gson = new GsonBuilder()
			.setPrettyPrinting()
			.registerTypeAdapter(ItemStatus.class, new ItemStatus.Adapter())
			.create();
		this.data = new ShoppingListData();
	}

	public void load() {
		String json = configManager.getConfiguration(ShoppingListConfig.CONFIG_GROUP, ShoppingListConfig.LISTS_KEY);
		if (json == null || json.isEmpty()) {
			data = new ShoppingListData();
			return;
		}
		try {
			ShoppingListData parsed = gson.fromJson(json, ShoppingListData.class);
			data = parsed != null ? parsed : new ShoppingListData();
			if (data.getLists() == null) {
				data.setLists(new java.util.LinkedHashMap<>());
			}
		} catch (Exception e) {
			log.warn("Failed to parse shopping list data; resetting", e);
			data = new ShoppingListData();
		}
	}

	public void save() {
		try {
			String json = gson.toJson(data);
			configManager.setConfiguration(ShoppingListConfig.CONFIG_GROUP, ShoppingListConfig.LISTS_KEY, json);
		} catch (Exception e) {
			log.error("Failed to save shopping list data", e);
		}
	}

	public ShoppingListData get() { return data; }

	public void commit(Runnable mutation) {
		mutation.run();
		save();
		if (listener != null) {
			listener.accept(data);
		}
	}

	public void setListener(Consumer<ShoppingListData> listener) {
		this.listener = listener;
	}

	public void addList(String name) {
		commit(() -> data.addList(name));
	}

	public void deleteList(String name) {
		commit(() -> data.deleteList(name));
	}

	public void renameList(String oldName, String newName) {
		commit(() -> data.renameList(oldName, newName));
	}

	public void setActiveList(String name) {
		commit(() -> data.setActiveList(name));
	}

	public void addItemToActive(int itemId, String name, int qty) {
		commit(() -> {
			ShoppingList active = data.getActiveList().orElse(null);
			if (active == null) {
				return;
			}
			active.addItem(new ShoppingListItem(itemId, name, qty));
		});
	}

	public void removeItemFromActive(int itemId) {
		commit(() -> {
			ShoppingList active = data.getActiveList().orElse(null);
			if (active != null) {
				active.removeItem(itemId);
			}
		});
	}

	public void adjustTargetQty(int itemId, int delta) {
		commit(() -> {
			ShoppingList active = data.getActiveList().orElse(null);
			if (active != null) {
				active.addItemQty(itemId, delta);
			}
		});
	}

	public void manualCheck(int itemId) {
		commit(() -> {
			ShoppingList active = data.getActiveList().orElse(null);
			if (active != null) {
				active.markItemAcquired(itemId);
			}
		});
	}

	public void manualUncheck(int itemId) {
		commit(() -> {
			ShoppingList active = data.getActiveList().orElse(null);
			if (active != null) {
				active.uncheckItem(itemId);
			}
		});
	}

	public void setAcquiredQty(int itemId, int acquiredQty) {
		commit(() -> {
			for (ShoppingList list : data.getLists().values()) {
				list.setAcquiredQty(itemId, acquiredQty);
			}
		});
	}

	public void markItemPending(int itemId) {
		commit(() -> {
			for (ShoppingList list : data.getLists().values()) {
				list.markItemPending(itemId);
			}
		});
	}
}
