package io.github.jakedavison.shoppinglist;

import io.github.jakedavison.shoppinglist.data.ItemStatus;
import io.github.jakedavison.shoppinglist.data.ShoppingList;
import io.github.jakedavison.shoppinglist.data.ShoppingListItem;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShoppingListItemTest {

	@Test
	public void newItem_isNeeded() {
		ShoppingListItem item = new ShoppingListItem(314, "Feather", 100);
		assertEquals(ItemStatus.NEEDED, item.getStatus());
		assertEquals(0, item.getAcquiredQty());
	}

	@Test
	public void markPending_setsStatusFromNeeded() {
		ShoppingListItem item = new ShoppingListItem(314, "Feather", 100);
		item.markPending();
		assertEquals(ItemStatus.PENDING, item.getStatus());
	}

	@Test
	public void markPending_doesNotOverrideAcquired() {
		ShoppingListItem item = new ShoppingListItem(314, "Feather", 100);
		item.markAcquired();
		item.markPending();
		assertEquals(ItemStatus.ACQUIRED, item.getStatus());
	}

	@Test
	public void markAcquired_setsAcquiredQtyToTarget() {
		ShoppingListItem item = new ShoppingListItem(314, "Feather", 100);
		item.markAcquired();
		assertEquals(100, item.getAcquiredQty());
		assertEquals(ItemStatus.ACQUIRED, item.getStatus());
	}

	@Test
	public void uncheck_resetsToNeeded() {
		ShoppingListItem item = new ShoppingListItem(314, "Feather", 100);
		item.markAcquired();
		item.uncheck();
		assertEquals(ItemStatus.NEEDED, item.getStatus());
		assertEquals(0, item.getAcquiredQty());
	}

	@Test
	public void setAcquiredQty_meetsTarget_marksAcquired() {
		ShoppingList list = new ShoppingList("test");
		list.addItem(new ShoppingListItem(314, "Feather", 100));

		list.setAcquiredQty(314, 50);
		assertEquals(ItemStatus.NEEDED, list.findItem(314).get().getStatus());

		list.setAcquiredQty(314, 100);
		assertEquals(ItemStatus.ACQUIRED, list.findItem(314).get().getStatus());

		list.setAcquiredQty(314, 99);
		assertEquals(ItemStatus.NEEDED, list.findItem(314).get().getStatus());
	}

	@Test
	public void addTargetQty_neverGoesNegative() {
		ShoppingListItem item = new ShoppingListItem(314, "Feather", 5);
		item.addTargetQty(-100);
		assertEquals(0, item.getTargetQty());
	}
}
