package openroad.models;

public class Driver extends User {
    private static final long serialVersionUID = 1L;

    private String vehicleType;
    private String licensePlate;
    private boolean available;
    private double rating;
    private double totalEarnings;

    public Driver(String id, String name, String email, String password, String phoneNumber,
                  String vehicleType, String licensePlate) {
        super(id, name, email, password, phoneNumber);
        this.vehicleType = vehicleType;
        this.licensePlate = licensePlate;
        this.available = true;
        this.rating = 5.0;
        this.totalEarnings = 0.0;
    }

    public Driver(String id, String name, String email, String password, String phoneNumber,
                  boolean active, String vehicleType, String licensePlate, boolean available,
                  double rating, double totalEarnings) {
        super(id, name, email, password, phoneNumber, active);
        this.vehicleType = vehicleType;
        this.licensePlate = licensePlate;
        this.available = available;
        this.rating = rating;
        this.totalEarnings = totalEarnings;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public double getTotalEarnings() {
        return totalEarnings;
    }

    public void addEarnings(double amount) {
        if (amount > 0) {
            totalEarnings += amount;
        }
    }

    @Override
    public String getRole() {
        return "DRIVER";
    }

    @Override
    public String getDashboardTitle() {
        return "OpenRoad Driver Station - " + getName() + " [" + vehicleType + "]";
    }

    @Override
    public String toFileString() {
        return String.format(
                "DRIVER;%s;%s;%s;%s;%s;%b;%s;%s;%b;%.1f;%.2f",
                getId(), getName(), getEmail(), getPassword(), getPhoneNumber(), isActive(),
                vehicleType, licensePlate, available, rating, totalEarnings);
    }
}
