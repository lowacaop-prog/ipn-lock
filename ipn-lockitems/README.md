# IPN Lock Items

Prevents [Inventory Profiles Next](https://modrinth.com/mod/inventory-profiles-next) from sorting or moving blacklisted items in containers.

Useful for servers that use items as UI buttons (e.g. stained glass panes that trigger commands), which IPN would otherwise move or sort like regular items.

## Requirements

- Minecraft 26.1.2
- Fabric Loader 0.19.2+
- Inventory Profiles Next

## Config

On first launch, `config/ipn-lockitems.txt` is created automatically:

```
blockeditemids;
minecraft:gray_stained_glass_pane

blockeditemnames;
```

- **blockeditemids** — exact item IDs to block (one per line)
- **blockeditemnames** — substrings to match against item display names (one per line), checks both the vanilla name and any custom name set on the item

Restart required after editing the config.