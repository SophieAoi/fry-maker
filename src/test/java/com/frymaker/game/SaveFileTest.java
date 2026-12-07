package com.frymaker.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaveFileTest {

    @TempDir
    Path dir;

    @Test
    void savesAndLoadsProgress() {
        SaveFile file = new SaveFile(dir.resolve("nested/save.properties"));
        file.save(new Progress(4, 77, EnumSet.of(Upgrade.KETCHUP, Upgrade.TIP_JAR)));

        Progress loaded = file.load();
        assertEquals(4, loaded.day());
        assertEquals(77, loaded.wallet());
        assertEquals(EnumSet.of(Upgrade.KETCHUP, Upgrade.TIP_JAR), loaded.owned());
    }

    @Test
    void missingFileMeansAFreshGame() {
        Progress p = new SaveFile(dir.resolve("nope.properties")).load();
        assertFalse(p.hasStarted());
    }

    @Test
    void brokenFileMeansAFreshGame() throws Exception {
        Path path = dir.resolve("save.properties");
        Files.writeString(path, "day=banana\nwallet=10\n");
        assertFalse(new SaveFile(path).load().hasStarted());
    }

    @Test
    void unknownUpgradesAreSkipped() throws Exception {
        Path path = dir.resolve("save.properties");
        Files.writeString(path, "day=2\nwallet=5\nupgrades=SHARP_KNIFE,LASER_FRYER\n");
        Progress p = new SaveFile(path).load();
        assertEquals(Set.of(Upgrade.SHARP_KNIFE), p.owned());
    }

    @Test
    void savingLeavesNoTempFileBehind() throws Exception {
        SaveFile file = new SaveFile(dir.resolve("save.properties"));
        file.save(Progress.fresh());
        try (var files = Files.list(dir)) {
            assertTrue(files.allMatch(p -> p.getFileName().toString().equals("save.properties")));
        }
    }
}
