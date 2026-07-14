package io.github.jakedavison.shoppinglist;

import io.github.jakedavison.shoppinglist.data.ShoppingList;
import io.github.jakedavison.shoppinglist.data.ShoppingListItem;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShoppingListMergeTest {

	@Test
	public void addItem_mergesQty_whenItemAlreadyPresent() {
		ShoppingList list = new ShoppingList("test");
		list.addItem(new ShoppingListItem(314, "Feather", 100));
		list.addItem(new ShoppingListItem(314, "Feather", 50));

		assertEquals(1, list.getItems().size());
		assertEquals(150, list.getItems().get(0).getTargetQty());
	}

	@Test
	public void addItem_distinctItems_keptSeparately() {
		ShoppingList list = new ShoppingList("test");
		list.addItem(new ShoppingListItem(314, "Feather", 100));
		list.addItem(new ShoppingListItem(560, "Mind rune", 500));

		assertEquals(2, list.getItems().size());
	}

	@Test
	public void addItemQty_adjustsExistingTarget() {
		ShoppingList list = new ShoppingList("test");
		list.addItem(new ShoppingListItem(314, "Feather", 100));
		list.addItemQty(314, 25);
		assertEquals(125, list.findItem(314).get().getTargetQty());
	}

	@Test
	public void removeItem_removesById() {
		ShoppingList list = new ShoppingList("test");
		list.addItem(new ShoppingListItem(314, "Feather", 100));
		list.removeItem(314);
		assertTrue(list.findItem(314).isEmpty());
	}
}
