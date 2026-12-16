package app;

import app.persistance.DataManager;

import app.service.AuthService;
import app.service.VehicleService;
import app.service.RideService;

import app.ride.Ride;
import app.ride.RideBooking;

import app.userTypes.User;
import app.userTypes.Rider;
import app.userTypes.Driver;
import app.userTypes.Admin;

import app.vehicleTypes.Vehicle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;


public class Main {

    // Backend services
    private DataManager dataManager;
    private AuthService authService;
    private VehicleService vehicleService;
    private RideService rideService;


    // =====================================================
    // MAIN METHOD
    // =====================================================

    public static void main(String args[]) {

        SwingUtilities.invokeLater(() -> {
            new Main();
        });
    }


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public Main() {

        try {

            dataManager = new DataManager();

            authService = new AuthService(dataManager);

            vehicleService = new VehicleService(dataManager);

            rideService = new RideService(
                    dataManager,
                    authService,
                    vehicleService
            );

            showLogin();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Application could not start:\n" + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =====================================================
    // COMMON WINDOW METHODS
    // =====================================================

    private JFrame createFrame(String title, int width, int height) {

        JFrame frame = new JFrame(title);

        frame.setSize(width, height);
        frame.setLayout(null);

        // Allow resizing
        frame.setResizable(true);

        // Closing a dashboard should not close other windows
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.getContentPane().setBackground(Color.WHITE);

        frame.setMinimumSize(new Dimension(500, 400));

        return frame;
    }


    // Center the window and display it
    private void showFrame(JFrame frame, int width, int height) {

        frame.setLocationRelativeTo(null);

        // Scale components when window size changes
        enableResizing(frame, width, height);

        frame.setVisible(true);
    }


    // Adds a label
    private void addLabel(
            JFrame frame,
            String text,
            int x,
            int y,
            int width,
            int height) {

        JLabel label = new JLabel(text);

        label.setBounds(x, y, width, height);

        frame.add(label);
    }


    // Adds a button
    private JButton addButton(
            JFrame frame,
            String text,
            int x,
            int y,
            int width,
            int height) {

        JButton button = new JButton(text);

        button.setBounds(x, y, width, height);

        button.setBackground(Color.CYAN);

        frame.add(button);

        return button;
    }


    // Proportional resizing of components
    private void enableResizing(
            JFrame frame,
            int originalWidth,
            int originalHeight) {

        Component[] components =
                frame.getContentPane().getComponents();

        Rectangle[] originalBounds =
                new Rectangle[components.length];

        Font[] originalFonts =
                new Font[components.length];

        // Save original positions and fonts
        for (int i = 0; i < components.length; i++) {

            originalBounds[i] = components[i].getBounds();

            originalFonts[i] = components[i].getFont();
        }


        frame.addComponentListener(new ComponentAdapter() {

            @Override
            public void componentResized(ComponentEvent e) {

                double scaleX =
                        frame.getWidth() / (double) originalWidth;

                double scaleY =
                        frame.getHeight() / (double) originalHeight;

                double fontScale = Math.min(scaleX, scaleY);


                for (int i = 0; i < components.length; i++) {

                    Rectangle bounds = originalBounds[i];

                    int x = (int) (bounds.x * scaleX);
                    int y = (int) (bounds.y * scaleY);

                    int width = (int) (bounds.width * scaleX);
                    int height = (int) (bounds.height * scaleY);

                    components[i].setBounds(
                            x, y, width, height
                    );


                    if (originalFonts[i] != null) {

                        int fontSize = Math.max(
                                10,
                                (int) (
                                        originalFonts[i].getSize() *
                                                fontScale
                                )
                        );

                        components[i].setFont(
                                new Font(
                                        originalFonts[i].getName(),
                                        originalFonts[i].getStyle(),
                                        fontSize
                                )
                        );
                    }
                }
            }
        });
    }


    // Input helper
    private String askInput(String message) {

        String value = JOptionPane.showInputDialog(
                null,
                message
        );

        if (value == null) {
            return null;
        }

        value = value.trim();

        if (value.isEmpty()) {

            showMessage("This field cannot be empty.");

            return null;
        }

        return value;
    }


    // Password input helper
    private String askPassword() {

        JPasswordField passwordField = new JPasswordField();

        int answer = JOptionPane.showConfirmDialog(
                null,
                passwordField,
                "Enter Password",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (answer != JOptionPane.OK_OPTION) {
            return null;
        }

        String password =
                new String(passwordField.getPassword());

        if (password.isBlank()) {

            showMessage("Password cannot be empty.");

            return null;
        }

        return password;
    }


    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                null,
                message,
                "Ride Sharing System",
                JOptionPane.INFORMATION_MESSAGE
        );
    }


    private void showError(Exception e) {

        String message = e.getMessage();

        if (message == null || message.isBlank()) {
            message = "An unexpected error occurred.";
        }

        JOptionPane.showMessageDialog(
                null,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }


    // Display long text inside a scrollable window
    private void showTextWindow(String title, String text) {

        JFrame frame = createFrame(title, 700, 500);

        JTextArea textArea = new JTextArea(text);

        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);

        scrollPane.setBounds(20, 20, 645, 420);

        frame.add(scrollPane);

        showFrame(frame, 700, 500);
    }


    // =====================================================
    // LOGIN
    // =====================================================

    private void showLogin() {

        JFrame frame = createFrame(
                "Local Ride Sharing System",
                550,
                430
        );

        // Closing the login window closes the application
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        JLabel title = new JLabel(
                "LOCAL RIDE SHARING SYSTEM",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(Color.BLUE);

        title.setBounds(50, 35, 450, 40);

        frame.add(title);


        addLabel(frame, "Email:", 90, 125, 100, 30);

        JTextField emailField = new JTextField();

        emailField.setBounds(190, 125, 250, 30);

        frame.add(emailField);


        addLabel(frame, "Password:", 90, 180, 100, 30);

        JPasswordField passwordField = new JPasswordField();

        passwordField.setBounds(190, 180, 250, 30);

        frame.add(passwordField);


        JButton loginButton = addButton(
                frame,
                "Login",
                120,
                250,
                130,
                40
        );

        JButton registerButton = addButton(
                frame,
                "Register",
                280,
                250,
                130,
                40
        );


        loginButton.addActionListener(e -> {

            String email = emailField.getText().trim();

            String password =
                    new String(passwordField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {

                showMessage("Enter your email and password.");

                return;
            }

            login(email, password);
        });


        registerButton.addActionListener(e -> {

            registerUser();
        });


        showFrame(frame, 550, 430);
    }


    // Authenticate user
    private void login(String email, String password) {

        try {

            User user = authService.login(email, password);

            if (user instanceof Admin) {

                showAdminDashboard((Admin) user);

            } else if (user instanceof Driver) {

                showDriverDashboard((Driver) user);

            } else if (user instanceof Rider) {

                showRiderDashboard((Rider) user);

            } else {

                showMessage("Unknown user role.");
            }

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // REGISTRATION
    // =====================================================

    private void registerUser() {

        try {

            String[] roles = {
                    "Rider",
                    "Driver"
            };

            String role = (String) JOptionPane.showInputDialog(
                    null,
                    "Choose account type:",
                    "Registration",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    roles,
                    roles[0]
            );

            if (role == null) {
                return;
            }


            String name = askInput("Enter your name:");

            if (name == null) {
                return;
            }


            String email = askInput("Enter your Gmail address:");

            if (email == null) {
                return;
            }


            String phone = askInput("Enter your phone number:");

            if (phone == null) {
                return;
            }


            String password = askPassword();

            if (password == null) {
                return;
            }


            User user = authService.registerUser(
                    role.toLowerCase(),
                    name,
                    email,
                    phone,
                    password
            );


            showMessage(
                    "Registration successful!\n\n" +
                            "User ID: " + user.getId() + "\n" +
                            "Name: " + user.getName() + "\n" +
                            "Role: " + role
            );

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // RIDER DASHBOARD
    // =====================================================

    private void showRiderDashboard(Rider rider) {

        JFrame frame = createFrame(
                "Rider Dashboard",
                650,
                550
        );


        JLabel title = new JLabel(
                "Welcome, " + rider.getName(),
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(Color.BLUE);

        title.setBounds(80, 30, 490, 40);

        frame.add(title);


        JButton createButton = addButton(
                frame,
                "Create a Ride",
                170, 110, 300, 40
        );

        JButton joinButton = addButton(
                frame,
                "Join an Existing Ride",
                170, 170, 300, 40
        );

        JButton requestButton = addButton(
                frame,
                "Manage Passenger Requests",
                170, 230, 300, 40
        );

        JButton bookingButton = addButton(
                frame,
                "My Bookings and Fare",
                170, 290, 300, 40
        );

        JButton logoutButton = addButton(
                frame,
                "Logout",
                170, 370, 300, 40
        );


        createButton.addActionListener(e -> {
            riderCreateRide(rider);
        });

        joinButton.addActionListener(e -> {
            riderJoinRide(rider);
        });

        requestButton.addActionListener(e -> {
            riderManageRequests(rider);
        });

        bookingButton.addActionListener(e -> {
            riderViewBookings(rider);
        });

        logoutButton.addActionListener(e -> {
            frame.dispose();
        });


        showFrame(frame, 650, 550);
    }


    // =====================================================
    // RIDER CREATES A RIDE
    // =====================================================

    private void riderCreateRide(Rider rider) {

        try {

            ArrayList<Vehicle> availableVehicles =
                    vehicleService.getAvailableVehicles();

            ArrayList<Vehicle> eligibleVehicles =
                    new ArrayList<>();

            ArrayList<Driver> eligibleDrivers =
                    new ArrayList<>();

            ArrayList<String> choices =
                    new ArrayList<>();


            // Find available vehicles and their drivers
            for (Vehicle vehicle : availableVehicles) {

                User owner = authService.findUserById(
                        vehicle.getOwnerDriverID()
                );

                if (owner instanceof Driver) {

                    Driver driver = (Driver) owner;

                    eligibleVehicles.add(vehicle);
                    eligibleDrivers.add(driver);

                    choices.add(
                            driver.getName() +
                                    " | " + vehicle.getVehicleType() +
                                    " | " + vehicle.getBrand() +
                                    " " + vehicle.getModel() +
                                    " | " + vehicle.getRegistrationNumber() +
                                    " | Seats: " +
                                    vehicle.getPassengerCapacity()
                    );
                }
            }


            if (eligibleVehicles.isEmpty()) {

                showMessage("No available drivers found.");

                return;
            }


            Object selected = JOptionPane.showInputDialog(
                    null,
                    "Choose an available driver and vehicle:",
                    "Available Drivers",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    choices.toArray(),
                    choices.get(0)
            );

            if (selected == null) {
                return;
            }


            int index = choices.indexOf(selected.toString());

            if (index < 0) {
                return;
            }


            Vehicle vehicle = eligibleVehicles.get(index);

            Driver driver = eligibleDrivers.get(index);


            String start = askInput("Enter your starting location:");

            if (start == null) {
                return;
            }


            String destination = askInput("Enter your destination:");

            if (destination == null) {
                return;
            }


            String distanceText = askInput(
                    "Enter total route distance in KM:"
            );

            if (distanceText == null) {
                return;
            }

            double distance = Double.parseDouble(distanceText);


            Ride ride = rideService.createRide(
                    rider,
                    driver,
                    vehicle,
                    start,
                    destination,
                    distance
            );


            showMessage(
                    "Ride created successfully!\n\n" +
                            "Ride ID: " + ride.getRideID() + "\n" +
                            "Booking ID: " +
                            ride.getBookingList().get(0).getBookingID() + "\n" +
                            "Driver: " + driver.getName() + "\n" +
                            "Vehicle: " + vehicle.getModel() + "\n" +
                            "Route: " + start + " -> " + destination + "\n" +
                            "Distance: " + distance + " KM\n\n" +
                            "Your booking is confirmed."
            );

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // RIDER JOINS AN EXISTING RIDE
    // =====================================================

    // =====================================================
// RIDER JOINS AN EXISTING RIDE
// =====================================================

    private void riderJoinRide(Rider rider) {

        try {

            // Get rides that still have available seats
            ArrayList<Ride> rides =
                    rideService.getAvailableRides();

            if (rides.isEmpty()) {

                showMessage("No rides are currently available to join.");

                return;
            }


            // Display available rides
            Object selected = JOptionPane.showInputDialog(
                    null,
                    "Select a ride to join:",
                    "Available Rides",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    rides.toArray(),
                    rides.get(0)
            );

            if (selected == null) {
                return;
            }

            Ride ride = (Ride) selected;


            // Passenger enters only their pickup location
            String pickupLocation = askInput(
                    "Enter your pickup location:"
            );

            if (pickupLocation == null) {
                return;
            }


            // System randomly generates the pickup distance
            RideBooking booking = rideService.requestToJoinRide(
                    ride.getRideID(),
                    rider,
                    pickupLocation
            );


            // Display the generated booking information
            showMessage(
                    "Join request submitted successfully!\n\n" +

                            "Ride ID: " + ride.getRideID() + "\n" +
                            "Booking ID: " + booking.getBookingID() + "\n\n" +

                            "Pickup location: " +
                            booking.get_pick_location() + "\n" +

                            "Generated pickup position: " +
                            booking.get_pick_Distance() + " KM\n" +

                            "Destination: " +
                            booking.get_drop_location() + "\n" +

                            "Total route distance: " +
                            ride.getTotalDistance() + " KM\n" +

                            "Your travelling distance: " +
                            booking.getTravelDistance() + " KM\n\n" +

                            "Booking status: " + booking.getStatus() + "\n\n" +

                            "Waiting for the first rider's approval."
            );

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // RIDER APPROVES OR REJECTS JOIN REQUESTS
    // =====================================================

    private void riderManageRequests(Rider rider) {

        try {

            ArrayList<Ride> pendingRides =
                    new ArrayList<>();

            ArrayList<RideBooking> pendingBookings =
                    new ArrayList<>();

            ArrayList<String> choices =
                    new ArrayList<>();


            for (Ride ride : rideService.getRidesByRider(rider)) {

                // Only the first rider can approve requests
                if (ride.getFirstRider().getId() != rider.getId()) {
                    continue;
                }

                for (RideBooking booking : ride.getBookingList()) {

                    if (booking.getStatus() ==
                            RideBooking.StatusOfBooking.pending) {

                        pendingRides.add(ride);
                        pendingBookings.add(booking);

                        choices.add(
                                "Ride #" + ride.getRideID() +
                                        " | " + booking.toString()
                        );
                    }
                }
            }


            if (pendingBookings.isEmpty()) {

                showMessage("No pending passenger requests.");

                return;
            }


            Object selected = JOptionPane.showInputDialog(
                    null,
                    "Select a passenger request:",
                    "Passenger Requests",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    choices.toArray(),
                    choices.get(0)
            );

            if (selected == null) {
                return;
            }


            int index = choices.indexOf(selected.toString());

            if (index < 0) {
                return;
            }


            Ride ride = pendingRides.get(index);

            RideBooking booking = pendingBookings.get(index);


            int answer = JOptionPane.showConfirmDialog(
                    null,
                    "Passenger: " +
                            booking.getPassenger().getName() + "\n" +
                            "Pickup: " + booking.get_pick_location() + "\n" +
                            "Pickup position: " +
                            booking.get_pick_Distance() + " KM\n" +
                            "Destination: " + booking.get_drop_location() +
                            "\n\nAccept this passenger?",
                    "Passenger Request",
                    JOptionPane.YES_NO_CANCEL_OPTION
            );


            if (answer == JOptionPane.YES_OPTION) {

                rideService.approveBooking(
                        ride.getRideID(),
                        booking.getBookingID(),
                        rider
                );

                showMessage("Passenger approved.");

            } else if (answer == JOptionPane.NO_OPTION) {

                rideService.rejectBooking(
                        ride.getRideID(),
                        booking.getBookingID(),
                        rider
                );

                showMessage("Passenger rejected.");
            }

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // RIDER VIEWS BOOKINGS AND FARES
    // =====================================================

    private void riderViewBookings(Rider rider) {

        try {

            ArrayList<Ride> rides =
                    rideService.getRidesByRider(rider);

            StringBuilder result = new StringBuilder();

            boolean found = false;


            for (Ride ride : rides) {

                for (RideBooking booking : ride.getBookingList()) {

                    if (booking.getPassenger().getId() != rider.getId()) {
                        continue;
                    }

                    found = true;

                    result.append("\nRide ID: ")
                            .append(ride.getRideID());

                    result.append("\nRoute: ")
                            .append(ride.get_start_location())
                            .append(" -> ")
                            .append(ride.getDestination());

                    result.append("\nDriver: ")
                            .append(ride.getDriver().getName());

                    result.append("\nPickup: ")
                            .append(booking.get_pick_location());

                    result.append("\nPickup position: ")
                            .append(booking.get_pick_Distance())
                            .append(" KM");

                    result.append("\nBooking ID: ")
                            .append(booking.getBookingID());

                    result.append("\nBooking status: ")
                            .append(booking.getStatus());

                    result.append("\nRide status: ")
                            .append(ride.getRideStatus());


                    if (booking.getStatus() ==
                            RideBooking.StatusOfBooking.confirm ||
                            booking.getStatus() ==
                                    RideBooking.StatusOfBooking.complete) {

                        if (ride.getRideStatus() ==
                                Ride.statusOfRide.ongoing ||
                                ride.getRideStatus() ==
                                        Ride.statusOfRide.complete) {

                            double fare = rideService.calculateFare(
                                    ride.getRideID(),
                                    booking.getBookingID()
                            );

                            result.append("\nFare: ৳")
                                    .append(String.format("%.2f", fare));
                        }
                    }

                    result.append(
                            "\n--------------------------------------\n"
                    );
                }
            }


            if (!found) {
                result.append("You do not have any bookings.");
            }

            showTextWindow("My Bookings", result.toString());

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // DRIVER DASHBOARD
    // =====================================================

    private void showDriverDashboard(Driver driver) {

        JFrame frame = createFrame(
                "Driver Dashboard",
                650,
                530
        );


        JLabel title = new JLabel(
                "Welcome, " + driver.getName(),
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(Color.BLUE);

        title.setBounds(80, 30, 490, 40);

        frame.add(title);


        JButton registerButton = addButton(
                frame,
                "Register Vehicle",
                170, 100, 300, 40
        );

        JButton vehiclesButton = addButton(
                frame,
                "My Vehicles",
                170, 160, 300, 40
        );

        JButton availabilityButton = addButton(
                frame,
                "Vehicle Availability",
                170, 220, 300, 40
        );

        JButton rideButton = addButton(
                frame,
                "Manage My Rides",
                170, 280, 300, 40
        );

        JButton logoutButton = addButton(
                frame,
                "Logout",
                170, 360, 300, 40
        );


        registerButton.addActionListener(e -> {
            driverRegisterVehicle(driver);
        });

        vehiclesButton.addActionListener(e -> {
            driverViewVehicles(driver);
        });

        availabilityButton.addActionListener(e -> {
            driverChangeAvailability(driver);
        });

        rideButton.addActionListener(e -> {
            driverManageRides(driver);
        });

        logoutButton.addActionListener(e -> {
            frame.dispose();
        });


        showFrame(frame, 650, 530);
    }


    // =====================================================
    // DRIVER REGISTERS VEHICLE
    // =====================================================

    private void driverRegisterVehicle(Driver driver) {

        try {

            String[] types = {
                    "PrivateCar",
                    "Motorbike",
                    "Scooty",
                    "CNG",
                    "Microbus",
                    "Jeep"
            };


            String type = (String) JOptionPane.showInputDialog(
                    null,
                    "Choose vehicle type:",
                    "Register Vehicle",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    types,
                    types[0]
            );

            if (type == null) {
                return;
            }


            String brand = askInput("Enter vehicle brand:");

            if (brand == null) {
                return;
            }


            String model = askInput("Enter vehicle model:");

            if (model == null) {
                return;
            }


            String registration = askInput(
                    "Enter registration number:"
            );

            if (registration == null) {
                return;
            }


            String capacityText = askInput(
                    "Enter passenger capacity:"
            );

            if (capacityText == null) {
                return;
            }

            int capacity = Integer.parseInt(capacityText);


            String baseFareText = askInput("Enter base fare:");

            if (baseFareText == null) {
                return;
            }

            double baseFare = Double.parseDouble(baseFareText);


            String fareText = askInput("Enter fare per KM:");

            if (fareText == null) {
                return;
            }

            double farePerKm = Double.parseDouble(fareText);


            // The logged-in driver owns this vehicle
            vehicleService.addVehicle(
                    driver,
                    type,
                    brand,
                    model,
                    registration,
                    capacity,
                    baseFare,
                    farePerKm
            );


            showMessage(
                    "Vehicle registered successfully!\n\n" +
                            "You can now change its availability."
            );

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // DRIVER VIEWS VEHICLES
    // =====================================================

    private void driverViewVehicles(Driver driver) {

        try {

            ArrayList<Vehicle> vehicles =
                    vehicleService.getVehiclesByDriver(driver.getId());

            StringBuilder result = new StringBuilder();

            for (Vehicle vehicle : vehicles) {

                result.append("\nVehicle ID: ")
                        .append(vehicle.getVehicleId());

                result.append("\nType: ")
                        .append(vehicle.getVehicleType());

                result.append("\nBrand: ")
                        .append(vehicle.getBrand());

                result.append("\nModel: ")
                        .append(vehicle.getModel());

                result.append("\nRegistration: ")
                        .append(vehicle.getRegistrationNumber());

                result.append("\nCapacity: ")
                        .append(vehicle.getPassengerCapacity());

                result.append("\nAvailability: ")
                        .append(vehicle.isAvailable()
                                ? "Available"
                                : "Unavailable");

                result.append(
                        "\n--------------------------------------\n"
                );
            }


            if (vehicles.isEmpty()) {
                result.append("No registered vehicles.");
            }

            showTextWindow("My Vehicles", result.toString());

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // DRIVER CHANGES VEHICLE AVAILABILITY
    // =====================================================

    private void driverChangeAvailability(Driver driver) {

        try {

            ArrayList<Vehicle> vehicles =
                    vehicleService.getVehiclesByDriver(driver.getId());

            if (vehicles.isEmpty()) {

                showMessage("Register a vehicle first.");

                return;
            }


            ArrayList<Vehicle> selectableVehicles =
                    new ArrayList<>();

            ArrayList<String> choices =
                    new ArrayList<>();


            for (Vehicle vehicle : vehicles) {

                boolean active = false;

                for (Ride ride : rideService.getRidesByDriver(driver)) {

                    if (ride.getVehicle().getVehicleId() ==
                            vehicle.getVehicleId()) {

                        if (ride.getRideStatus() ==
                                Ride.statusOfRide.schedule ||
                                ride.getRideStatus() ==
                                        Ride.statusOfRide.ongoing) {

                            active = true;

                            break;
                        }
                    }
                }


                if (!active) {

                    selectableVehicles.add(vehicle);

                    choices.add(
                            vehicle.getVehicleType() +
                                    " | " + vehicle.getBrand() +
                                    " " + vehicle.getModel() +
                                    " | " + vehicle.getRegistrationNumber() +
                                    " | " +
                                    (vehicle.isAvailable()
                                            ? "Available"
                                            : "Unavailable")
                    );
                }
            }


            if (selectableVehicles.isEmpty()) {

                showMessage(
                        "All your vehicles are assigned to active rides."
                );

                return;
            }


            Object selected = JOptionPane.showInputDialog(
                    null,
                    "Select your vehicle:",
                    "Vehicle Availability",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    choices.toArray(),
                    choices.get(0)
            );

            if (selected == null) {
                return;
            }


            int index = choices.indexOf(selected.toString());

            if (index < 0) {
                return;
            }


            Vehicle vehicle = selectableVehicles.get(index);


            Object[] statuses = {
                    "Available",
                    "Unavailable"
            };

            int answer = JOptionPane.showOptionDialog(
                    null,
                    "Choose your vehicle status:",
                    "Availability",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    statuses,
                    statuses[0]
            );


            if (answer == 0) {

                vehicleService.setVehicleAvailability(
                        vehicle.getVehicleId(),
                        driver,
                        true
                );

                showMessage("Your vehicle is now available.");

            } else if (answer == 1) {

                vehicleService.setVehicleAvailability(
                        vehicle.getVehicleId(),
                        driver,
                        false
                );

                showMessage("Your vehicle is now unavailable.");
            }

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // DRIVER MANAGES RIDES
    // =====================================================

    private void driverManageRides(Driver driver) {

        try {

            ArrayList<Ride> rides =
                    rideService.getRidesByDriver(driver);

            if (rides.isEmpty()) {

                showMessage("You do not have any rides yet.");

                return;
            }


            Object selected = JOptionPane.showInputDialog(
                    null,
                    "Select a ride:",
                    "My Rides",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    rides.toArray(),
                    rides.get(0)
            );

            if (selected == null) {
                return;
            }

            Ride ride = (Ride) selected;


            Object[] actions;

            if (ride.getRideStatus() ==
                    Ride.statusOfRide.schedule) {

                actions = new Object[] {
                        "Start Ride",
                        "Cancel Ride"
                };

            } else if (ride.getRideStatus() ==
                    Ride.statusOfRide.ongoing) {

                actions = new Object[] {
                        "Update Travelled Distance",
                        "Complete Ride",
                        "Cancel Ride"
                };

            } else {

                showMessage("This ride is already finished.");

                return;
            }


            Object action = JOptionPane.showInputDialog(
                    null,
                    "Ride ID: " + ride.getRideID() + "\n" +
                            "Route: " + ride.get_start_location() +
                            " -> " + ride.getDestination() + "\n" +
                            "Total distance: " + ride.getTotalDistance() + " KM\n" +
                            "Travelled: " + ride.getCurrentDistance() + " KM\n" +
                            "Status: " + ride.getRideStatus(),
                    "Manage Ride",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    actions,
                    actions[0]
            );

            if (action == null) {
                return;
            }


            if (action.equals("Start Ride")) {

                rideService.startRide(
                        ride.getRideID(),
                        driver
                );

                showMessage("Ride started.");

            } else if (action.equals(
                    "Update Travelled Distance")) {

                String distanceText = askInput(
                        "Enter current travelled distance in KM:\n" +
                                "Current: " + ride.getCurrentDistance() + "\n" +
                                "Total: " + ride.getTotalDistance()
                );

                if (distanceText == null) {
                    return;
                }

                double distance = Double.parseDouble(distanceText);


                rideService.updateRideProgress(
                        ride.getRideID(),
                        driver,
                        distance
                );

                showMessage("Travelled distance updated.");

            } else if (action.equals("Complete Ride")) {

                rideService.completeRide(
                        ride.getRideID(),
                        driver
                );

                // Make the vehicle available again
                vehicleService.setVehicleAvailability(
                        ride.getVehicle().getVehicleId(),
                        driver,
                        true
                );

                showMessage("Ride completed.");

            } else if (action.equals("Cancel Ride")) {

                int answer = JOptionPane.showConfirmDialog(
                        null,
                        "Are you sure you want to cancel this ride?",
                        "Cancel Ride",
                        JOptionPane.YES_NO_OPTION
                );

                if (answer == JOptionPane.YES_OPTION) {

                    rideService.cancelRide(
                            ride.getRideID(),
                            driver
                    );

                    vehicleService.setVehicleAvailability(
                            ride.getVehicle().getVehicleId(),
                            driver,
                            true
                    );

                    showMessage("Ride cancelled.");
                }
            }

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // ADMIN DASHBOARD
    // =====================================================

    private void showAdminDashboard(Admin admin) {

        JFrame frame = createFrame(
                "Admin Dashboard",
                650,
                480
        );


        JLabel title = new JLabel(
                "ADMINISTRATOR PANEL",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(Color.BLUE);

        title.setBounds(80, 30, 490, 40);

        frame.add(title);


        JButton usersButton = addButton(
                frame,
                "View All Users",
                170, 110, 300, 40
        );

        JButton vehiclesButton = addButton(
                frame,
                "View All Vehicles",
                170, 170, 300, 40
        );

        JButton ridesButton = addButton(
                frame,
                "View All Rides",
                170, 230, 300, 40
        );

        JButton logoutButton = addButton(
                frame,
                "Logout",
                170, 320, 300, 40
        );


        usersButton.addActionListener(e -> {
            adminViewUsers();
        });

        vehiclesButton.addActionListener(e -> {
            adminViewVehicles();
        });

        ridesButton.addActionListener(e -> {
            adminViewRides();
        });

        logoutButton.addActionListener(e -> {
            frame.dispose();
        });


        showFrame(frame, 650, 480);
    }


    // =====================================================
    // ADMIN VIEWS USERS
    // =====================================================

    private void adminViewUsers() {

        try {

            ArrayList<User> users = authService.getAllUsers();

            StringBuilder result = new StringBuilder();

            for (User user : users) {

                result.append("\nUser ID: ")
                        .append(user.getId());

                result.append("\nName: ")
                        .append(user.getName());

                result.append("\nEmail: ")
                        .append(user.getEmail());

                result.append("\nRole: ");

                if (user instanceof Admin) {
                    result.append("Admin");
                } else if (user instanceof Driver) {
                    result.append("Driver");
                } else if (user instanceof Rider) {
                    result.append("Rider");
                }

                result.append(
                        "\n--------------------------------------\n"
                );
            }


            if (users.isEmpty()) {
                result.append("No users found.");
            }

            showTextWindow("All Users", result.toString());

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // ADMIN VIEWS VEHICLES
    // =====================================================

    private void adminViewVehicles() {

        try {

            ArrayList<Vehicle> vehicles =
                    vehicleService.getAllVehicles();

            StringBuilder result = new StringBuilder();

            for (Vehicle vehicle : vehicles) {

                result.append("\nVehicle ID: ")
                        .append(vehicle.getVehicleId());

                result.append("\nType: ")
                        .append(vehicle.getVehicleType());

                result.append("\nDriver ID: ")
                        .append(vehicle.getOwnerDriverID());

                result.append("\nBrand: ")
                        .append(vehicle.getBrand());

                result.append("\nModel: ")
                        .append(vehicle.getModel());

                result.append("\nRegistration: ")
                        .append(vehicle.getRegistrationNumber());

                result.append("\nCapacity: ")
                        .append(vehicle.getPassengerCapacity());

                result.append("\nAvailability: ")
                        .append(vehicle.isAvailable()
                                ? "Available"
                                : "Unavailable");

                result.append(
                        "\n--------------------------------------\n"
                );
            }


            if (vehicles.isEmpty()) {
                result.append("No vehicles found.");
            }

            showTextWindow("All Vehicles", result.toString());

        } catch (Exception e) {

            showError(e);
        }
    }


    // =====================================================
    // ADMIN VIEWS RIDES
    // =====================================================

    private void adminViewRides() {

        try {

            ArrayList<Ride> rides = rideService.getAllRides();

            StringBuilder result = new StringBuilder();

            for (Ride ride : rides) {

                result.append("\nRide ID: ")
                        .append(ride.getRideID());

                result.append("\nDriver: ")
                        .append(ride.getDriver().getName());

                result.append("\nVehicle: ")
                        .append(ride.getVehicle().getModel());

                result.append("\nFirst Rider: ")
                        .append(ride.getFirstRider().getName());

                result.append("\nRoute: ")
                        .append(ride.get_start_location())
                        .append(" -> ")
                        .append(ride.getDestination());

                result.append("\nTotal distance: ")
                        .append(ride.getTotalDistance())
                        .append(" KM");

                result.append("\nTravelled distance: ")
                        .append(ride.getCurrentDistance())
                        .append(" KM");

                result.append("\nStatus: ")
                        .append(ride.getRideStatus());

                result.append("\nPassengers:");

                for (RideBooking booking : ride.getBookingList()) {

                    result.append("\n")
                            .append(booking.getPassenger().getName())
                            .append(" | Pickup: ")
                            .append(booking.get_pick_location())
                            .append(" | Position: ")
                            .append(booking.get_pick_Distance())
                            .append(" KM")
                            .append(" | Status: ")
                            .append(booking.getStatus());
                }

                result.append(
                        "\n--------------------------------------\n"
                );
            }


            if (rides.isEmpty()) {
                result.append("No rides found.");
            }

            showTextWindow("All Rides", result.toString());

        } catch (Exception e) {

            showError(e);
        }
    }

}