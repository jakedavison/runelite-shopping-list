package io.github.jakedavison.shoppinglist.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingListItem {
	private int itemId;
	private String name;
	private int targetQty;
	private int acquiredQty;
	private ItemStatus status;

	public ShoppingListItem(int itemId, String name, int targetQty) {
		this.itemId = itemId;
		this.name = name;
		this.targetQty = targetQty;
		this.acquiredQty = 0;
		this.status = ItemStatus.NEEDED;
	}

	public void addTargetQty(int delta) {
		this.targetQty = Math.max(0, this.targetQty + delta);
	}

	public void markAcquired() {
		this.acquiredQty = this.targetQty;
		this.status = ItemStatus.ACQUIRED;
	}

	public void uncheck() {
		this.acquiredQty = 0;
		this.status = ItemStatus.NEEDED;
	}

	public void markPending() {
		if (this.status != ItemStatus.ACQUIRED) {
			this.status = ItemStatus.PENDING;
		}
	}
}
