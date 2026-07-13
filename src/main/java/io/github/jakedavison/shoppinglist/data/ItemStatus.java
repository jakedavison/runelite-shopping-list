package io.github.jakedavison.shoppinglist.data;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

public enum ItemStatus {
	NEEDED,
	PENDING,
	ACQUIRED;

	public static class Adapter extends TypeAdapter<ItemStatus> {
		@Override
		public void write(JsonWriter out, ItemStatus value) throws IOException {
			out.value(value == null ? ItemStatus.NEEDED.name() : value.name());
		}

		@Override
		public ItemStatus read(JsonReader in) throws IOException {
			try {
				return ItemStatus.valueOf(in.nextString());
			} catch (IllegalArgumentException | NullPointerException e) {
				return ItemStatus.NEEDED;
			}
		}
	}
}
