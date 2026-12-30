package io.github.woxloi.afs.platform.paper;

import io.github.woxloi.afs.core.FirearmId;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Reads and writes the plugin-owned firearm identity on an ItemStack.
 *
 * <p>The identity is stored as a PersistentDataContainer string named
 * firearm_id. It does not encode material, lore, resource-pack data, or
 * gameplay behavior.</p>
 */
public final class PaperFirearmItemIdentity implements PaperFirearmItemResolver {
    public static final String FIREARM_ID_KEY = "firearm_id";

    private final NamespacedKey key;

    public PaperFirearmItemIdentity(JavaPlugin plugin) {
        this(new NamespacedKey(
                Objects.requireNonNull(plugin, "plugin"),
                FIREARM_ID_KEY
        ));
    }

    public PaperFirearmItemIdentity(NamespacedKey key) {
        this.key = Objects.requireNonNull(key, "key");
    }

    /**
     * Writes a validated firearm ID to an item.
     *
     * @param item mutable item stack
     * @param firearmId validated firearm ID
     */
    public void write(ItemStack item, FirearmId firearmId) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(firearmId, "firearmId");

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            throw new IllegalArgumentException("item does not support item metadata");
        }
        write(meta.getPersistentDataContainer(), firearmId);
        item.setItemMeta(meta);
    }

    /**
     * Reads a valid firearm ID, if the item carries one.
     *
     * @param item item stack or null
     * @return valid identity, or empty when absent or malformed
     */
    @Override
    public Optional<FirearmId> read(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return Optional.empty();
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return Optional.empty();
        }
        return read(meta.getPersistentDataContainer());
    }

    /**
     * Writes a validated identity to a persistent data container.
     *
     * @param container persistent data container
     * @param firearmId validated firearm ID
     */
    public void write(
            org.bukkit.persistence.PersistentDataContainer container,
            FirearmId firearmId
    ) {
        Objects.requireNonNull(container, "container");
        Objects.requireNonNull(firearmId, "firearmId");
        container.set(key, PersistentDataType.STRING, firearmId.value());
    }

    /**
     * Reads an identity directly from a persistent data container.
     *
     * @param container persistent data container or null
     * @return valid identity, or empty when absent or type-invalid
     */
    public Optional<FirearmId> read(
            org.bukkit.persistence.PersistentDataContainer container
    ) {
        if (container == null) {
            return Optional.empty();
        }
        String raw = container.get(key, PersistentDataType.STRING);
        return parseFirearmId(raw);
    }

    /**
     * Parses the identity value without requiring a Paper item.
     *
     * @param raw stored value
     * @return valid firearm ID, or empty for absent/invalid input
     */
    public static Optional<FirearmId> parseFirearmId(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new FirearmId(raw));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    public NamespacedKey key() {
        return key;
    }
}
