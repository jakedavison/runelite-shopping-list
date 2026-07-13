package io.github.jakedavison.shoppinglist;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(ShoppingListConfig.CONFIG_GROUP)
public interface ShoppingListConfig extends Config {
	String CONFIG_GROUP = "shoppinglist";
	String LISTS_KEY = "lists";

	@ConfigItem(
		keyName = LISTS_KEY,
		name = "Lists JSON",
		description = "Serialized shopping list data",
		hidden = true
	)
	default String lists() { return ""; }
}
