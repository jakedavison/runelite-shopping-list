# RuneLite Shopping List Plugin

A RuneLite external plugin for maintaining named shopping lists of OSRS items with live GE prices, automatic inventory check-off, GE offer pending detection, and recipe-driven ingredient expansion.

## Features

- **Multiple named lists** — create, rename, delete arbitrary lists
- **Searchable items** — autocomplete against the full OSRS item DB
- **Live GE prices** — uses RuneLite's `ItemManager` (Wiki Real-time Prices fallback)
- **Target quantities** — items track a desired quantity, not just a boolean
- **Auto check-off** — items flip to ACQUIRED as the matching qty enters your inventory
- **GE pending** — when a buy offer is created on the GE, the item is marked PENDING within one tick
- **Recipe expansion** — pick a crafted output, get its ingredients added to the list automatically (sourced from the Weird Gloop Bucket API)

## Build

```sh
./gradlew shadowJar
```

Produces `build/libs/shopping-list-<version>-all.jar`. Sideload via RuneLite's external plugin loader.

## Status State Machine

```
NEEDED  --GE buy offer created-->  PENDING
NEEDED  --inventory >= target-->   ACQUIRED
PENDING --inventory >= target-->   ACQUIRED
any     --manual check button-->   ACQUIRED
ACQUIRED --manual uncheck-->       NEEDED
```

## Recipe Data

Crafting recipes are fetched at runtime from the [Weird Gloop API](https://api.weirdgloop.org/) and cached in-memory for the session. If the API is unavailable, recipe expansion silently returns empty results.

## License

MIT — see [LICENSE](LICENSE).
