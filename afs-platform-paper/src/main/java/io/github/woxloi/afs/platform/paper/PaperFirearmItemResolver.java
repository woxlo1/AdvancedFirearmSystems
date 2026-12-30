package io.github.woxloi.afs.platform.paper;

import io.github.woxloi.afs.core.FirearmId;
import java.util.Optional;
import org.bukkit.inventory.ItemStack;

/**
 * Resolves a Paper item to an optional validated AFS firearm identity.
 */
@FunctionalInterface
public interface PaperFirearmItemResolver {

    /**
     * @param item item to inspect
     * @return identity when the item carries a valid firearm tag
     */
    Optional<FirearmId> read(ItemStack item);
}
