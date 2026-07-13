package io.github.jakedavison.shoppinglist.ui;

import io.github.jakedavison.shoppinglist.data.ShoppingListItem;
import io.github.jakedavison.shoppinglist.recipe.Ingredient;
import io.github.jakedavison.shoppinglist.recipe.Recipe;
import io.github.jakedavison.shoppinglist.recipe.RecipeService;
import io.github.jakedavison.shoppinglist.store.ShoppingListStore;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.game.ItemManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;
import java.util.Optional;

@Slf4j
public class RecipeDialog extends JDialog {
	private final ItemManager itemManager;
	private final RecipeService recipeService;
	private final ShoppingListStore store;
	private final Runnable onChange;
	private final ItemSearchBox searchBox;
	private final JLabel statusLabel;
	private ItemSearchBox.ItemPick pendingPick;

	public RecipeDialog(Frame owner, ItemManager itemManager, RecipeService recipeService, ShoppingListStore store, Runnable onChange) {
		super(owner, "Add Recipe Ingredients", true);
		this.itemManager = itemManager;
		this.recipeService = recipeService;
		this.store = store;
		this.onChange = onChange;

		setLayout(new BorderLayout(8, 8));
		setSize(420, 160);
		setLocationRelativeTo(owner);
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		JPanel top = new JPanel(new BorderLayout(4, 4));
		top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
		top.add(new JLabel("Search crafted item:"), BorderLayout.NORTH);
		searchBox = new ItemSearchBox(itemManager, this::onPick);
		top.add(searchBox, BorderLayout.SOUTH);

		statusLabel = new JLabel(" ");
		JPanel center = new JPanel(new BorderLayout());
		center.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		center.add(statusLabel, BorderLayout.CENTER);

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 4));
		JButton addBtn = new JButton("Add ingredients");
		JButton cancelBtn = new JButton("Close");
		addBtn.addActionListener(e -> expand());
		cancelBtn.addActionListener(e -> dispose());
		buttons.add(addBtn);
		buttons.add(cancelBtn);

		add(top, BorderLayout.NORTH);
		add(center, BorderLayout.CENTER);
		add(buttons, BorderLayout.SOUTH);
	}

	private void onPick(ItemSearchBox.ItemPick pick) {
		pendingPick = pick;
		statusLabel.setText("Selected: " + pick.name());
	}

	private void expand() {
		if (pendingPick == null) {
			statusLabel.setText("Pick an item first.");
			return;
		}
		final ItemSearchBox.ItemPick pick = pendingPick;
		statusLabel.setText("Fetching recipe...");
		SwingWorker<Optional<Recipe>, Void> worker = new SwingWorker<>() {
			@Override
			protected Optional<Recipe> doInBackground() {
				return recipeService.getRecipe(pick.itemId(), pick.name());
			}

			@Override
			protected void done() {
				try {
					Optional<Recipe> r = get();
					if (r.isEmpty()) {
						statusLabel.setText("No recipe found for " + pick.name());
						return;
					}
					Recipe recipe = r.get();
					if (recipe.getIngredients().isEmpty()) {
						statusLabel.setText("Recipe has no ingredients.");
						return;
					}
					int added = 0;
					for (Ingredient ing : recipe.getIngredients()) {
						int ingItemId = resolveItemId(ing.getName());
						store.addItemToActive(ingItemId, ing.getName(), ing.getQty());
						added++;
					}
					statusLabel.setText("Added " + added + " ingredients.");
					onChange.run();
				} catch (Exception e) {
					log.warn("Recipe expand failed", e);
					statusLabel.setText("Failed: " + e.getMessage());
				}
			}
		};
		worker.execute();
	}

	private int resolveItemId(String name) {
		try {
			List<net.runelite.http.api.item.ItemPrice> results = itemManager.search(name);
			if (results != null && !results.isEmpty()) {
				return results.get(0).getId();
			}
		} catch (Throwable ignored) {}
		return -1;
	}
}
