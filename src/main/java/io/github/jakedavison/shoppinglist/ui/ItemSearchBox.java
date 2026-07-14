package io.github.jakedavison.shoppinglist.ui;

import lombok.extern.slf4j.Slf4j;
import net.runelite.client.game.ItemManager;
import net.runelite.http.api.item.ItemPrice;

import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
public class ItemSearchBox extends JTextField {
	private final ItemManager itemManager;
	private final Consumer<ItemPick> onPick;
	private SwingWorker<List<ItemPick>, ItemPick> worker;

	public ItemSearchBox(ItemManager itemManager, Consumer<ItemPick> onPick) {
		super(15);
		this.itemManager = itemManager;
		this.onPick = onPick;
		setBorder(new EmptyBorder(4, 4, 4, 4));
		setToolTipText("Search item to add");

		getDocument().addDocumentListener(new DocumentListener() {
			@Override public void insertUpdate(DocumentEvent e) { schedule(); }
			@Override public void removeUpdate(DocumentEvent e) { schedule(); }
			@Override public void changedUpdate(DocumentEvent e) { schedule(); }
		});

		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					commitFirst();
				}
			}
		});

		addFocusListener(new FocusListener() {
			@Override public void focusGained(FocusEvent e) { selectAll(); }
			@Override public void focusLost(FocusEvent e) {}
		});
	}

	private void schedule() {
		String query = getText().trim();
		if (query.length() < 2) {
			return;
		}
		if (worker != null && !worker.isDone()) {
			worker.cancel(true);
		}
		worker = new SwingWorker<List<ItemPick>, ItemPick>() {
			@Override
			protected List<ItemPick> doInBackground() {
				return search(query);
			}

			@Override
			protected void done() {
				if (isCancelled()) return;
				try {
					List<ItemPick> picks = get();
					if (!picks.isEmpty()) {
						showPickerPopup(picks);
					}
				} catch (Exception ignored) {
				}
			}
		};
		worker.execute();
	}

	private List<ItemPick> search(String query) {
		try {
			List<ItemPrice> results = itemManager.search(query);
			if (results == null) {
				return new ArrayList<>();
			}
			List<ItemPick> picks = new ArrayList<>(Math.min(20, results.size()));
			for (int i = 0; i < results.size() && i < 20; i++) {
				ItemPrice r = results.get(i);
				picks.add(new ItemPick(r.getId(), r.getName()));
			}
			return picks;
		} catch (Throwable t) {
			log.debug("Item search failed for '{}': {}", query, t.toString());
			return new ArrayList<>();
		}
	}

	private void commitFirst() {
		String query = getText().trim();
		if (query.isEmpty()) return;
		List<ItemPick> picks = search(query);
		if (!picks.isEmpty()) {
			firePick(picks.get(0));
		}
	}

	private void showPickerPopup(List<ItemPick> picks) {
		javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
		menu.setFocusable(false);
		for (ItemPick p : picks) {
			javax.swing.JMenuItem item = new javax.swing.JMenuItem(p.name() + " (#" + p.itemId() + ")");
			item.setFocusable(false);
			item.addActionListener(e -> firePick(p));
			menu.add(item);
		}
		menu.show(this, 0, getHeight());
		requestFocusInWindow();
	}

	private void firePick(ItemPick pick) {
		SwingUtilities.invokeLater(() -> {
			setText("");
			onPick.accept(pick);
		});
	}

	public static class ItemPick {
		private final int itemId;
		private final String name;

		public ItemPick(int itemId, String name) {
			this.itemId = itemId;
			this.name = name;
		}

		public int itemId() { return itemId; }
		public String name() { return name; }
	}
}
