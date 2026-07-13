package io.github.jakedavison.shoppinglist.ui;

import io.github.jakedavison.shoppinglist.store.ShoppingListStore;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ItemEvent;

public class ListSelector extends JPanel {
	private final ShoppingListStore store;
	private final Runnable onChange;
	private final JComboBox<String> comboBox;

	public ListSelector(ShoppingListStore store, Runnable onChange) {
		this.store = store;
		this.onChange = onChange;
		setLayout(new BorderLayout(4, 4));
		setBorder(BorderFactory.createTitledBorder("Lists"));

		comboBox = new JComboBox<>();
		comboBox.addItemListener(e -> {
			if (e.getStateChange() == ItemEvent.SELECTED) {
				String selected = (String) comboBox.getSelectedItem();
				if (selected != null) {
					store.setActiveList(selected);
					onChange.run();
				}
			}
		});

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
		JButton add = new JButton("+");
		JButton del = new JButton("−");
		add.setToolTipText("Create new list");
		del.setToolTipText("Delete current list");
		add.addActionListener(e -> createList());
		del.addActionListener(e -> deleteCurrent());
		buttons.add(add);
		buttons.add(del);

		add(comboBox, BorderLayout.CENTER);
		add(buttons, BorderLayout.EAST);
	}

	public void refresh() {
		String active = store.get().getActiveListName();
		comboBox.removeAllItems();
		for (String name : store.get().getLists().keySet()) {
			comboBox.addItem(name);
		}
		if (active != null) {
			comboBox.setSelectedItem(active);
		}
	}

	private void createList() {
		String name = JOptionPane.showInputDialog(SwingUtilities.getWindowAncestor(this), "List name:", "New shopping list", JOptionPane.PLAIN_MESSAGE);
		if (name == null || name.trim().isEmpty()) {
			return;
		}
		name = name.trim();
		if (store.get().hasList(name)) {
			JOptionPane.showMessageDialog(this, "A list with that name already exists.", "Exists", JOptionPane.WARNING_MESSAGE);
			return;
		}
		store.addList(name);
		refresh();
		onChange.run();
	}

	private void deleteCurrent() {
		String current = (String) comboBox.getSelectedItem();
		if (current == null) {
			return;
		}
		int choice = JOptionPane.showConfirmDialog(this, "Delete list '" + current + "'?", "Confirm", JOptionPane.OK_CANCEL_OPTION);
		if (choice != JOptionPane.OK_OPTION) {
			return;
		}
		store.deleteList(current);
		refresh();
		onChange.run();
	}
}
