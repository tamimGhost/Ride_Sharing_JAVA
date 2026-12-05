package openroad.models;

public abstract class Vehicle {
    private final String model;
    private final int seatingCapacity;

    /** Seating capacity includes the driver or rider. */
    protected Vehicle(String model, int seatingCapacity) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model must contain a name.");
        }
        if (seatingCapacity < 1) {
            throw new IllegalArgumentException("A vehicle needs at least one seat.");
        }
        this.model = model.trim();
        this.seatingCapacity = seatingCapacity;
    }

    public String getModel() {
        return model;
    }

    public int getSeatingCapacity() {
        return seatingCapacity;
    }

    public abstract String getVehicleType();
}
