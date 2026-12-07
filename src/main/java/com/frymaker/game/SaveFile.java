package com.frymaker.game;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumSet;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Saves {@link Progress} to a small text file (by default {@code ~/.fry-maker/save.properties}).
 *
 * Saving never crashes the game: problems are printed and the game carries on. A missing or
 * broken save file just means starting fresh.
 */
public final class SaveFile {

    private final Path path;

    public SaveFile(Path path) {
        this.path = path;
    }

    public static SaveFile inUserHome() {
        return new SaveFile(Path.of(System.getProperty("user.home"), ".fry-maker", "save.properties"));
    }

    public Path path() {
        return path;
    }

    public Progress load() {
        if (!Files.exists(path)) {
            return Progress.fresh();
        }
        try (Reader in = Files.newBufferedReader(path)) {
            Properties p = new Properties();
            p.load(in);
            int day = Integer.parseInt(p.getProperty("day", "1").strip());
            int wallet = Integer.parseInt(p.getProperty("wallet", "0").strip());
            EnumSet<Upgrade> owned = EnumSet.noneOf(Upgrade.class);
            for (String name : p.getProperty("upgrades", "").split(",")) {
                try {
                    if (!name.isBlank()) {
                        owned.add(Upgrade.valueOf(name.strip()));
                    }
                } catch (IllegalArgumentException unknown) {
                    // An upgrade from a newer or older version of the game; skip it.
                }
            }
            return new Progress(day, wallet, owned);
        } catch (IOException | RuntimeException e) {
            System.err.println("Couldn't read save file " + path + ", starting fresh: " + e);
            return Progress.fresh();
        }
    }

    public void save(Progress progress) {
        Properties p = new Properties();
        p.setProperty("day", String.valueOf(progress.day()));
        p.setProperty("wallet", String.valueOf(progress.wallet()));
        p.setProperty("upgrades", progress.owned().stream().map(Enum::name).collect(Collectors.joining(",")));
        try {
            Files.createDirectories(path.getParent());
            // Write to a temp file first so a crash mid-save can't leave a half-written file.
            Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
            try (Writer out = Files.newBufferedWriter(tmp)) {
                p.store(out, "Fry Maker save");
            }
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            System.err.println("Couldn't save progress to " + path + ": " + e);
        }
    }
}
