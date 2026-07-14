package io.github.jakedavison.shoppinglist.ui;

import io.github.jakedavison.shoppinglist.data.ShoppingList;
import io.github.jakedavison.shoppinglist.data.ShoppingListItem;
import io.github.jakedavison.shoppinglist.recipe.RecipeService;
import io.github.jakedavison.shoppinglist.store.ShoppingListStore;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.PluginPanel;

import javax.inject.Inject;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;

@Slf4j
public class ShoppingListPanel extends PluginPanel {
	private final ShoppingListStore store;
	private final ItemManager itemManager;
	private final RecipeService recipeService;
	private final ListSelector listSelector;
	private final ItemSearchBox searchBox;
	private final JPanel itemContainer;
	private final JLabel emptyHint;

	@Inject
	public ShoppingListPanel(ShoppingListStore store, ItemManager itemManager, RecipeService recipeService) {
		super(false);
		this.store = store;
		this.itemManager = itemManager;
		this.recipeService = recipeService;

		setLayout(new BorderLayout(0, 6));

		JPanel top = new JPanel(new BorderLayout(0, 6));
		listSelector = new ListSelector(store, this::rebuild);
		top.add(listSelector, BorderLayout.NORTH);

		JPanel actions = new JPanel(new BorderLayout(4, 4));
		searchBox = new ItemSearchBox(itemManager, this::onItemPicked);
		JButton recipeButton = new JButton("Recipe");
		recipeButton.setToolTipText("Pick a crafted item; its ingredients are added to the active list");
		recipeButton.addActionListener(e -> openRecipeDialog());
		actions.add(searchBox, BorderLayout.CENTER);
		actions.add(recipeButton, BorderLayout.EAST);
		top.add(actions, BorderLayout.SOUTH);

		itemContainer = new JPanel();
		itemContainer.setLayout(new javax.swing.BoxLayout(itemContainer, javax.swing.BoxLayout.Y_AXIS));
		emptyHint = new JLabel("No items yet. Search above to add.");
		emptyHint.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		emptyHint.setForeground(java.awt.Color.GRAY);

		JPanel itemsPanel = new JPanel(new BorderLayout());
		itemsPanel.add(itemContainer, BorderLayout.NORTH);
		itemsPanel.add(emptyHint, BorderLayout.CENTER);

		JScrollPane scroll = new JScrollPane(itemsPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(BorderFactory.createEmptyBorder());

		add(top, BorderLayout.NORTH);
		add(scroll, BorderLayout.CENTER);

		store.setListener(d -> SwingUtilities.invokeLater(this::rebuild));
	}

	public void init() {
		listSelector.refresh();
		rebuild();
	}

	public void rebuild() {
		SwingUtilities.invokeLater(() -> {
			itemContainer.removeAll();
			ShoppingList active = store.get().getActiveList().orElse(null);
			if (active == null || active.getItems().isEmpty()) {
				emptyHint.setVisible(true);
			} else {
				emptyHint.setVisible(false);
				for (ShoppingListItem item : active.getItems()) {
					ItemRow row = new ItemRow(store, item, itemManager, this::rebuild);
					itemContainer.add(row);
				}
			}
			itemContainer.revalidate();
			itemContainer.repaint();
			listSelector.refresh();
		});
	}

	private void onItemPicked(ItemSearchBox.ItemPick pick) {
		String qtyStr = JOptionPane.showInputDialog(this, "Quantity for " + pick.name() + ":", "1");
		int qty;
		try {
			qty = qtyStr == null || qtyStr.trim().isEmpty() ? 1 : Integer.parseInt(qtyStr.trim());
		} catch (NumberFormatException e) {
			qty = 1;
		}
		if (qty < 1) qty = 1;
		store.addItemToActive(pick.itemId(), pick.name(), qty);
		rebuild();
	}

	private void openRecipeDialog() {
		Frame owner = findOwner();
		RecipeDialog dialog = new RecipeDialog(owner, itemManager, recipeService, store, this::rebuild);
		dialog.setVisible(true);
	}

	private Frame findOwner() {
		java.awt.Container c = getParent();
		while (c != null && !(c instanceof Frame)) {
			c = c.getParent();
		}
		return (Frame) c;
	}
}
