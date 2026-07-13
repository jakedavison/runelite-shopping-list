package io.github.jakedavison.shoppinglist;

import io.github.jakedavison.shoppinglist.data.ShoppingList;
import io.github.jakedavison.shoppinglist.data.ShoppingListItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShoppingListMergeTest {

	@Test
	void addItem_mergesQty_whenItemAlreadyPresent() {
		ShoppingList list = new ShoppingList("test");
		list.addItem(new ShoppingListItem(314, "Feather", 100));
		list.addItem(new ShoppingListItem(314, "Feather", 50));

		assertEquals(1, list.getItems().size());
		assertEquals(150, list.getItems().get(0).getTargetQty());
	}

	@Test
	void addItem_distinctItems_keptSeparately() {
		ShoppingList list = new ShoppingList("test");
		list.addItem(new ShoppingListItem(314, "Feather", 100));
		list.addItem(new ShoppingListItem(560, "Mind rune", 500));

		assertEquals(2, list.getItems().size());
	}

	@Test
	void addItemQty_adjustsExistingTarget() {
		ShoppingList list = new ShoppingList("test");
		list.addItem(new ShoppingListItem(314, "Feather", 100));
		list.addItemQty(314, 25);
		assertEquals(125, list.findItem(314).get().getTargetQty());
	}

	@Test
	void removeItem_removesById() {
		ShoppingList list = new ShoppingList("test");
		list.addItem(new ShoppingListItem(314, "Feather", 100));
		list.removeItem(314);
		assertTrue(list.findItem(314).isEmpty());
	}
}
