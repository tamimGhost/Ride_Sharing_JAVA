package app.persistence;

import app.exceptions.DataStorageException;
import app.ride.Ride;
import app.userTypes.User;
import app.vehicleTypes.Vehicle;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/** Reads and writes the local save file for the ride-sharing app. */
public class DataManager {
    private final Path file;

    public DataManager() {
        this(Path.of("data", "rides.bin"));
    }

    /** Accepts a different save path for tests or a separate copy of the app. */
    public DataManager(Path file) {
        this.file = file.toAbsolutePath();
    }

    /** The three lists are saved together. Each Ride already contains its bookings. */
    public static class State implements Serializable {
        private static final long serialVersionUID = 1L;
        public final ArrayList<User> users = new ArrayList<>();
        public final ArrayList<Vehicle> vehicles = new ArrayList<>();
        public final ArrayList<Ride> rides = new ArrayList<>();
    }

    public State load() throws DataStorageException {
        // The first run has no save file, so start with three empty lists.
        if (Files.notExists(file)) {
            return new State();
        }

        try {
            return RideSaveFile.read(file);
        } catch (IOException | ClassNotFoundException e) {
            throw new DataStorageException("Could not load " + file + ": " + e.getMessage());
        }
    }

    public void save(State state) throws DataStorageException {
        // Save the lists together so rides still point to the right users and vehicles.
        try {
            RideSaveFile.write(file, state);
        } catch (IOException e) {
            throw new DataStorageException("Could not save " + file + ": " + e.getMessage());
        }
    }
}
