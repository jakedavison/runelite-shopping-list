package io.github.jakedavison.shoppinglist.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingList {
	private String name;
	private List<ShoppingListItem> items = new ArrayList<>();

	public ShoppingList(String name) {
		this.name = name;
		this.items = new ArrayList<>();
	}

	public Optional<ShoppingListItem> findItem(int itemId) {
		return items.stream().filter(i -> i.getItemId() == itemId).findFirst();
	}

	public void addItem(ShoppingListItem item) {
		Optional<ShoppingListItem> existing = findItem(item.getItemId());
		if (existing.isPresent()) {
			ShoppingListItem e = existing.get();
			e.setTargetQty(e.getTargetQty() + item.getTargetQty());
		} else {
			items.add(item);
		}
	}

	public void removeItem(int itemId) {
		items.removeIf(i -> i.getItemId() == itemId);
	}

	public void addItemQty(int itemId, int qty) {
		findItem(itemId).ifPresent(i -> i.addTargetQty(qty));
	}

	public void setAcquiredQty(int itemId, int acquiredQty) {
		findItem(itemId).ifPresent(i -> {
			i.setAcquiredQty(acquiredQty);
			if (acquiredQty >= i.getTargetQty() && i.getTargetQty() > 0) {
				i.setStatus(ItemStatus.ACQUIRED);
			} else if (i.getStatus() == ItemStatus.ACQUIRED && acquiredQty < i.getTargetQty()) {
				i.setStatus(ItemStatus.NEEDED);
			}
		});
	}

	public void markItemAcquired(int itemId) {
		findItem(itemId).ifPresent(ShoppingListItem::markAcquired);
	}

	public void uncheckItem(int itemId) {
		findItem(itemId).ifPresent(ShoppingListItem::uncheck);
	}

	public void markItemPending(int itemId) {
		findItem(itemId).ifPresent(ShoppingListItem::markPending);
	}
}
