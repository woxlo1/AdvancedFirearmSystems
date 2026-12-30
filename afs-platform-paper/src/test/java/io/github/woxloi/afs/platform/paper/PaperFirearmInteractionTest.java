package io.github.woxloi.afs.platform.paper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.bukkit.event.block.Action;
import org.junit.jupiter.api.Test;

public final class PaperFirearmInteractionTest {

    @Test
    void mapsPrimaryLeftClickToFire() {
        assertEquals(
                PaperFirearmInteraction.FIRE,
                PaperFirearmInteraction.from(Action.LEFT_CLICK_AIR, false)
        );
        assertEquals(
                PaperFirearmInteraction.FIRE,
                PaperFirearmInteraction.from(Action.LEFT_CLICK_BLOCK, false)
        );
    }

    @Test
    void mapsSneakingRightClickToReload() {
        assertEquals(
                PaperFirearmInteraction.RELOAD,
                PaperFirearmInteraction.from(Action.RIGHT_CLICK_AIR, true)
        );
        assertEquals(
                PaperFirearmInteraction.RELOAD,
                PaperFirearmInteraction.from(Action.RIGHT_CLICK_BLOCK, true)
        );
    }

    @Test
    void leavesOtherInteractionsUntouched() {
        for (Action action : Action.values()) {
            if (action != Action.LEFT_CLICK_AIR
                    && action != Action.LEFT_CLICK_BLOCK
                    && action != Action.RIGHT_CLICK_AIR
                    && action != Action.RIGHT_CLICK_BLOCK) {
                assertEquals(
                        PaperFirearmInteraction.NONE,
                        PaperFirearmInteraction.from(action, false)
                );
                assertEquals(
                        PaperFirearmInteraction.NONE,
                        PaperFirearmInteraction.from(action, true)
                );
            }
        }

        assertEquals(
                PaperFirearmInteraction.NONE,
                PaperFirearmInteraction.from(Action.LEFT_CLICK_AIR, true)
        );
        assertEquals(
                PaperFirearmInteraction.NONE,
                PaperFirearmInteraction.from(Action.LEFT_CLICK_BLOCK, true)
        );
        assertEquals(
                PaperFirearmInteraction.NONE,
                PaperFirearmInteraction.from(Action.RIGHT_CLICK_AIR, false)
        );
        assertEquals(
                PaperFirearmInteraction.NONE,
                PaperFirearmInteraction.from(Action.RIGHT_CLICK_BLOCK, false)
        );
    }
}
