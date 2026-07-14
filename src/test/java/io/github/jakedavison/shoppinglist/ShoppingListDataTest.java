package io.github.jakedavison.shoppinglist;

import io.github.jakedavison.shoppinglist.data.ShoppingListData;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShoppingListDataTest {

	@Test
	public void addList_setsActive_whenNoneActive() {
		ShoppingListData data = new ShoppingListData();
		data.addList(" herbs");
		assertTrue(data.hasList(" herbs"));
		assertEquals(" herbs", data.getActiveListName());
	}

	@Test
	public void deleteList_fallsBackToRemainingList() {
		ShoppingListData data = new ShoppingListData();
		data.addList("A");
		data.addList("B");
		data.deleteList("A");
		assertFalse(data.hasList("A"));
		assertEquals("B", data.getActiveListName());
	}

	@Test
	public void renameList_preservesActive() {
		ShoppingListData data = new ShoppingListData();
		data.addList("old");
		data.renameList("old", "new");
		assertFalse(data.hasList("old"));
		assertTrue(data.hasList("new"));
		assertEquals("new", data.getActiveListName());
	}

	@Test
	public void deleteLastList_clearsActive() {
		ShoppingListData data = new ShoppingListData();
		data.addList("only");
		data.deleteList("only");
		assertNull(data.getActiveListName());
		assertTrue(data.getLists().isEmpty());
	}
}
