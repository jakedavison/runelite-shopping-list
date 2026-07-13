package io.github.jakedavison.shoppinglist.ui;

import io.github.jakedavison.shoppinglist.data.ItemStatus;
import io.github.jakedavison.shoppinglist.data.ShoppingListItem;
import io.github.jakedavison.shoppinglist.store.ShoppingListStore;
import net.runelite.client.game.ItemManager;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;

public class ItemRow extends JPanel {
	private static final Color NEEDED_BG = new Color(80, 60, 30);
	private static final Color PENDING_BG = new Color(110, 80, 20);
	private static final Color ACQUIRED_BG = new Color(30, 80, 40);

	private final ShoppingListStore store;
	private final ShoppingListItem item;
	private final ItemManager itemManager;
	private final Runnable onChange;
	private final JLabel qtyLabel;
	private final JLabel acquiredLabel;
	private final JLabel statusLabel;
	private final JButton checkButton;

	public ItemRow(ShoppingListStore store, ShoppingListItem item, ItemManager itemManager, Runnable onChange) {
		this.store = store;
		this.item = item;
		this.itemManager = itemManager;
		this.onChange = onChange;

		setLayout(new BorderLayout(4, 0));
		setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
		setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

		JLabel iconLabel = new JLabel();
		try {
			Image img = itemManager.getImage(item.getItemId());
			if (img != null) {
				iconLabel.setIcon(new ImageIcon(img));
			}
		} catch (Throwable ignored) {}

		JPanel left = new JPanel(new BorderLayout(4, 0));
		left.setOpaque(false);
		left.add(iconLabel, BorderLayout.WEST);

		JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
		info.setOpaque(false);
		JLabel nameLabel = new JLabel(item.getName());
		nameLabel.setForeground(Color.WHITE);
		info.add(nameLabel);

		qtyLabel = new JLabel("0/0");
		qtyLabel.setForeground(Color.LIGHT_GRAY);
		info.add(qtyLabel);

		acquiredLabel = new JLabel("");
		acquiredLabel.setForeground(Color.GRAY);
		info.add(acquiredLabel);

		statusLabel = new JLabel(" ");
		statusLabel.setOpaque(true);
		statusLabel.setPreferredSize(new Dimension(60, 16));
		statusLabel.setHorizontalAlignment(JLabel.CENTER);
		info.add(statusLabel);

		left.add(info, BorderLayout.CENTER);

		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 1, 0));
		right.setOpaque(false);

		JButton minus = new JButton("−");
		minus.setMargin(new java.awt.Insets(0, 2, 0, 2));
		minus.addActionListener(e -> {
			store.adjustTargetQty(item.getItemId(), -1);
			onChange.run();
		});
		JButton plus = new JButton("+");
		plus.setMargin(new java.awt.Insets(0, 2, 0, 2));
		plus.addActionListener(e -> {
			store.adjustTargetQty(item.getItemId(), 1);
			onChange.run();
		});
		checkButton = new JButton("✓");
		checkButton.setMargin(new java.awt.Insets(0, 2, 0, 2));
		JButton remove = new JButton("✕");
		remove.setMargin(new java.awt.Insets(0, 2, 0, 2));

		right.add(minus);
		right.add(plus);
		right.add(checkButton);
		right.add(remove);

		checkButton.addActionListener(e -> {
			if (item.getStatus() == ItemStatus.ACQUIRED) {
				store.manualUncheck(item.getItemId());
			} else {
				store.manualCheck(item.getItemId());
			}
			onChange.run();
		});
		remove.addActionListener(e -> {
			store.removeItemFromActive(item.getItemId());
			onChange.run();
		});

		add(left, BorderLayout.CENTER);
		add(right, BorderLayout.EAST);

		refresh();
	}

	public void refresh() {
		qtyLabel.setText(item.getTargetQty() + " target");
		acquiredLabel.setText("(" + item.getAcquiredQty() + " have)");
		ItemStatus s = item.getStatus();
		statusLabel.setText(s.name());
		switch (s) {
			case NEEDED:
				statusLabel.setBackground(NEEDED_BG);
				checkButton.setText("✓");
				break;
			case PENDING:
				statusLabel.setBackground(PENDING_BG);
				checkButton.setText("✓");
				break;
			case ACQUIRED:
				statusLabel.setBackground(ACQUIRED_BG);
				checkButton.setText("↺");
				break;
		}
		revalidate();
		repaint();
	}
}
