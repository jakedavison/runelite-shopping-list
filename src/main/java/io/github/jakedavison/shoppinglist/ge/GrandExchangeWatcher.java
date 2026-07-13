package io.github.jakedavison.shoppinglist.ge;

import io.github.jakedavison.shoppinglist.store.ShoppingListStore;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GrandExchangeOffer;
import net.runelite.api.GrandExchangeOfferState;
import net.runelite.api.events.GameTick;

import javax.inject.Inject;
import javax.inject.Singleton;

@Slf4j
@Singleton
public class GrandExchangeWatcher {
	private final Client client;
	private final ShoppingListStore store;
	private GrandExchangeOfferState[] previousStates;

	@Inject
	public GrandExchangeWatcher(Client client, ShoppingListStore store) {
		this.client = client;
		this.store = store;
	}

	public void onGameTick(GameTick tick) {
		GrandExchangeOffer[] slots = client.getGrandExchangeOffers();
		if (slots == null) {
			return;
		}

		if (previousStates == null || previousStates.length != slots.length) {
			previousStates = new GrandExchangeOfferState[slots.length];
			for (int i = 0; i < slots.length; i++) {
				previousStates[i] = slots[i] != null ? slots[i].getState() : GrandExchangeOfferState.EMPTY;
			}
			return;
		}

		for (int i = 0; i < slots.length; i++) {
			GrandExchangeOffer offer = slots[i];
			GrandExchangeOfferState current = offer != null ? offer.getState() : GrandExchangeOfferState.EMPTY;
			GrandExchangeOfferState previous = previousStates[i];

			if (isOfferPlaced(previous, current) && offer != null && offer.getItemId() > 0) {
				log.debug("GE offer created for item id {}", offer.getItemId());
				store.markItemPending(offer.getItemId());
			}
			previousStates[i] = current;
		}
	}

	private boolean isOfferPlaced(GrandExchangeOfferState previous, GrandExchangeOfferState current) {
		if (previous == GrandExchangeOfferState.EMPTY && current != GrandExchangeOfferState.EMPTY) {
			return true;
		}
		if (previous == null && current != null && current != GrandExchangeOfferState.EMPTY) {
			return true;
		}
		return false;
	}

	public void reset() {
		previousStates = null;
	}
}
