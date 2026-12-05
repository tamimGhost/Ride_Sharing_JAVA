package openroad.models;

// Each concrete vehicle inherits the model and seating capacity stored here.
public abstract class Vehicle {
    private final String model;
    private final int seatingCapacity;

    // Subclasses call this constructor with super(model, seatingCapacity).
    protected Vehicle(String model, int seatingCapacity) {
        // Trimming also catches a model name made up entirely of spaces.
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model must contain a name.");
        }
        // Capacity includes the driver or rider, so even a single-seater is valid.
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

    // Calling this on a Vehicle runs the version defined by its child class.
    public abstract String getVehicleType();
}
