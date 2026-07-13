package io.github.jakedavison.shoppinglist.data;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingListData {
	private Map<String, ShoppingList> lists = new LinkedHashMap<>();

	@SerializedName("activeList")
	private String activeListName;

	public Optional<ShoppingList> getActiveList() {
		if (activeListName == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(lists.get(activeListName));
	}

	public boolean hasList(String name) {
		return lists.containsKey(name);
	}

	public void addList(String name) {
		lists.computeIfAbsent(name, ShoppingList::new);
		if (activeListName == null) {
			activeListName = name;
		}
	}

	public void deleteList(String name) {
		lists.remove(name);
		if (name.equals(activeListName)) {
			activeListName = lists.isEmpty() ? null : lists.keySet().iterator().next();
		}
	}

	public void renameList(String oldName, String newName) {
		if (!lists.containsKey(oldName) || lists.containsKey(newName)) {
			return;
		}
		LinkedHashMap<String, ShoppingList> rebuilt = new LinkedHashMap<>();
		lists.forEach((k, v) -> {
			String key = k.equals(oldName) ? newName : k;
			if (k.equals(oldName)) {
				v.setName(newName);
			}
			rebuilt.put(key, v);
		});
		lists = rebuilt;
		if (oldName.equals(activeListName)) {
			activeListName = newName;
		}
	}

	public void setActiveList(String name) {
		if (lists.containsKey(name)) {
			this.activeListName = name;
		}
	}
}
