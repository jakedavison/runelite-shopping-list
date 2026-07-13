package io.github.jakedavison.shoppinglist.recipe;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {
	private int outputItemId;
	private String outputName;
	private List<Ingredient> ingredients = new ArrayList<>();
}
