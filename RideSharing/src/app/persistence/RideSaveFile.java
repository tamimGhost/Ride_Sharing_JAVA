package app.persistence;

import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Handles the Java file streams and keeps the previous save safe during a write. */
final class RideSaveFile {
    // Only these classes can be read back from the save file.
    private static final ObjectInputFilter SAVE_FILTER = ObjectInputFilter.Config.createFilter(
            "maxdepth=30;maxrefs=100000;maxbytes=16000000;maxarray=100000;"
            + "app.persistence.DataManager$State;app.userTypes.*;app.vehicleTypes.*;app.ride.*;"
            + "java.util.ArrayList;java.lang.Object;java.lang.String;java.lang.Enum;!*");

    private RideSaveFile() {
    }

    static DataManager.State read(Path file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
            input.setObjectInputFilter(SAVE_FILTER);
            Object saved = input.readObject();
            if (saved instanceof DataManager.State) {
                return (DataManager.State) saved;
            }
            throw new IOException("This file does not contain ride data.");
        }
    }

    static void write(Path file, DataManager.State state) throws IOException {
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "rides-", ".tmp");
        try {
            // One file keeps rides linked to the same users and vehicles after reload.
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(temporary))) {
                output.writeObject(state);
            }
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // The old save stays in place if writing the new one fails.
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
    }
}
