package io.github.jakedavison.shoppinglist;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import io.github.jakedavison.shoppinglist.data.ItemStatus;
import io.github.jakedavison.shoppinglist.data.ShoppingList;
import io.github.jakedavison.shoppinglist.data.ShoppingListData;
import io.github.jakedavison.shoppinglist.data.ShoppingListItem;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.*;

public class StoreSerializationTest {

	private Gson gson() {
		return new GsonBuilder()
			.registerTypeAdapter(ItemStatus.class, new ItemStatus.Adapter())
			.create();
	}

	@Test
	public void roundTrip_preservesAllFields() {
		ShoppingListData original = new ShoppingListData();
		original.addList("Herbs");
		original.addList("Runes");

		ShoppingList herbs = original.getLists().get("Herbs");
		herbs.addItem(new ShoppingListItem(314, "Feather", 100));
		herbs.addItem(new ShoppingListItem(201, "Eye of newt", 50));
		herbs.findItem(314).get().markPending();

		original.setActiveList("Herbs");

		Gson gson = gson();
		String json = gson.toJson(original);
		assertNotNull(json);
		assertFalse(json.isEmpty());

		ShoppingListData parsed = gson.fromJson(json, ShoppingListData.class);
		assertNotNull(parsed);
		assertEquals(2, parsed.getLists().size());
		assertEquals("Herbs", parsed.getActiveListName());

		ShoppingList parsedHerbs = parsed.getLists().get("Herbs");
		assertEquals(2, parsedHerbs.getItems().size());
		assertEquals(100, parsedHerbs.findItem(314).get().getTargetQty());
		assertEquals(ItemStatus.PENDING, parsedHerbs.findItem(314).get().getStatus());
	}

	@Test
	public void roundTrip_emptyData_doesNotThrow() {
		ShoppingListData data = new ShoppingListData();
		Gson gson = gson();
		String json = gson.toJson(data);
		ShoppingListData parsed = gson.fromJson(json, ShoppingListData.class);
		assertNotNull(parsed);
		assertTrue(parsed.getLists().isEmpty());
	}

	@Test
	public void parse_malformedJson_adapterReturnsDefault() throws Exception {
		final ItemStatus.Adapter adapter = new ItemStatus.Adapter();
		JsonReader reader = new JsonReader(new StringReader("\"GARBAGE\""));
		ItemStatus result = adapter.read(reader);
		assertEquals(ItemStatus.NEEDED, result);
	}
}
