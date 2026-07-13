package io.github.jakedavison.shoppinglist.recipe;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient {
	private int itemId;
	private String name;
	private int qty;
}
