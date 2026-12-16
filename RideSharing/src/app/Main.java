package app;

import app.persistance.DataManager;
import app.service.AuthService;
import app.service.VehicleService;
import app.service.RideService;
import app.service.AdminService;

import app.userTypes.User;
import app.userTypes.Rider;
import app.userTypes.Driver;
import app.userTypes.Admin;

import app.vehicleTypes.Vehicle;

import app.ride.Ride;
import app.ride.RideBooking;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Main {

    // --------------------------------------------------
    // BACKEND OBJECTS
    // --------------------------------------------------

    private DataManager dataManager;
    private AuthService authService;
    private VehicleService vehicleService;
    private RideService rideService;
    private AdminService adminService;

    // Currently logged-in user
    private User currentUser;

    // Main window
    private JFrame frame;
    private JPanel mainPanel;


    // --------------------------------------------------
    // CONSTRUCTOR
    // --------------------------------------------------

    public Main() throws Exception {

        // Initialize backend services.
        // The order is important because RideService
        // needs AuthService and VehicleService.

        dataManager = new DataManager();

        authService = new AuthService(dataManager);

        vehicleService = new VehicleService(dataManager);

        rideService = new RideService(
                dataManager,
                authService,
                vehicleService
        );

        adminService = new AdminService(dataManager);

        // Create the main window
        createMainWindow();
    }


    // --------------------------------------------------
    // MAIN WINDOW
    // --------------------------------------------------

    private void createMainWindow() {

        frame = new JFrame("Ride Sharing System");

        frame.setSize(950, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setMinimumSize(new Dimension(750, 500));

        mainPanel = new JPanel(new BorderLayout());

        frame.setContentPane(mainPanel);

        showHomePanel();

        frame.setVisible(true);
    }


    // --------------------------------------------------
    // HOME PANEL
    // --------------------------------------------------

    private void showHomePanel() {

        mainPanel.removeAll();

        JPanel panel = new JPanel(new BorderLayout(20, 20));

        panel.setBorder(
                BorderFactory.createEmptyBorder(70, 100, 70, 100)
        );

        JLabel heading = new JLabel(
                "RIDE SHARING SYSTEM",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 30));

        JLabel subtitle = new JLabel(
                "Travel Together, Share the Fare",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 5, 5));

        titlePanel.add(heading);
        titlePanel.add(subtitle);

        panel.add(titlePanel, BorderLayout.NORTH);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        JButton exitButton = new JButton("Exit");

        loginButton.setFont(new Font("Arial", Font.BOLD, 18));
        registerButton.setFont(new Font("Arial", Font.BOLD, 18));
        exitButton.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel buttonPanel = new JPanel(
                new GridLayout(3, 1, 15, 15)
        );

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(exitButton);

        panel.add(buttonPanel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> login());

        registerButton.addActionListener(e -> register());

        exitButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                    frame,
                    "Are you sure you want to exit?",
                    "Exit",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        mainPanel.add(panel, BorderLayout.CENTER);

        mainPanel.revalidate();
        mainPanel.repaint();
    }


    // --------------------------------------------------
    // REGISTRATION
    // --------------------------------------------------

    private void register() {

        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField phoneField = new JTextField(20);

        JPasswordField passwordField = new JPasswordField(20);

        JComboBox<String> roleBox = new JComboBox<>(
                new String[]{"Rider", "Driver"}
        );

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        panel.add(new JLabel("Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel("Register As:"));
        panel.add(roleBox);

        int result = JOptionPane.showConfirmDialog(
                frame,
                panel,
                "Create Account",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());

        String role = (String) roleBox.getSelectedItem();

        if (name.isEmpty() || email.isEmpty()
                || phone.isEmpty() || password.isEmpty()) {

            showMessage("All fields are required.");
            return;
        }

        try {

            User newUser = authService.registerUser(
                    role,
                    name,
                    email,
                    phone,
                    password
            );

            JOptionPane.showMessageDialog(
                    frame,
                    "Registration successful!\n"
                            + "Your User ID is: " + newUser.getId(),
                    "Registration",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            showError(e);
        }
    }


    // --------------------------------------------------
    // LOGIN
    // --------------------------------------------------

    private void login() {

        JTextField emailField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(
                frame,
                panel,
                "Login",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            showMessage("Email and password are required.");
            return;
        }

        try {

            currentUser = authService.login(email, password);

            // Open the appropriate dashboard
            if (currentUser instanceof Admin) {

                showAdminDashboard();

            } else {

                showUserDashboard();
            }

        } catch (Exception e) {

            showError(e);
        }
    }


    // --------------------------------------------------
    // USER DASHBOARD
    // --------------------------------------------------

    private void showUserDashboard() {

        mainPanel.removeAll();

        JPanel dashboard = new JPanel(new BorderLayout(15, 15));

        dashboard.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        JLabel heading = new JLabel(
                "Welcome, " + currentUser.getName(),
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));

        dashboard.add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        if (currentUser instanceof Rider) {

            tabs.addTab("Ride Actions", createRiderRidePanel());

            tabs.addTab("My Activities", createRiderActivityPanel());

        } else if (currentUser instanceof Driver) {

            tabs.addTab("My Assigned Rides", createDriverPanel());

        }

        dashboard.add(tabs, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");

        logoutButton.addActionListener(e -> logout());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        bottomPanel.add(logoutButton);

        dashboard.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(dashboard, BorderLayout.CENTER);

        mainPanel.revalidate();
        mainPanel.repaint();
    }


    // --------------------------------------------------
    // RIDER - RIDE ACTIONS
    // --------------------------------------------------

    private JPanel createRiderRidePanel() {

        JPanel panel = new JPanel(
                new GridLayout(3, 1, 15, 15)
        );

        panel.setBorder(
                BorderFactory.createEmptyBorder(40, 100, 40, 100)
        );

        JButton createRideButton = new JButton("Create a Ride");

        JButton browseRidesButton = new JButton("Browse Scheduled Rides");

        JButton joinRideButton = new JButton("Request to Join a Ride");

        panel.add(createRideButton);
        panel.add(browseRidesButton);
        panel.add(joinRideButton);

        createRideButton.addActionListener(e -> createRide());

        browseRidesButton.addActionListener(e -> showScheduledRides());

        joinRideButton.addActionListener(e -> requestToJoinRide());

        return panel;
    }


    // --------------------------------------------------
    // RIDER - MY ACTIVITIES
    // --------------------------------------------------

    private JPanel createRiderActivityPanel() {

        JPanel panel = new JPanel(
                new GridLayout(4, 1, 15, 15)
        );

        panel.setBorder(
                BorderFactory.createEmptyBorder(30, 100, 30, 100)
        );

        JButton bookingsButton = new JButton("My Bookings");

        JButton approvalButton = new JButton("Approve / Reject Join Requests");

        JButton rideControlButton = new JButton("Start / Complete / Cancel My Ride");

        JButton fareButton = new JButton("Calculate My Fare");

        panel.add(bookingsButton);
        panel.add(approvalButton);
        panel.add(rideControlButton);
        panel.add(fareButton);

        bookingsButton.addActionListener(e -> showMyBookings());

        approvalButton.addActionListener(e -> manageJoinRequests());

        rideControlButton.addActionListener(e -> manageRideStatus());

        fareButton.addActionListener(e -> calculateMyFare());

        return panel;
    }


    // --------------------------------------------------
    // CREATE RIDE
    // --------------------------------------------------

    private void createRide() {

        try {

            // Show available drivers
            StringBuilder driverList = new StringBuilder();

            for (User user : authService.getAllUsers()) {

                if (user instanceof Driver) {

                    Driver driver = (Driver) user;

                    driverList.append("ID: ")
                            .append(driver.getId())
                            .append(" | ")
                            .append(driver.getName())
                            .append("\n");
                }
            }

            if (driverList.length() == 0) {

                showMessage("No registered drivers are available.");
                return;
            }

            // Show available vehicles
            ArrayList<Vehicle> availableVehicles =
                    vehicleService.getAvailableVehicles();

            if (availableVehicles.isEmpty()) {

                showMessage("No vehicles are currently available.");
                return;
            }

            StringBuilder vehicleList = new StringBuilder();

            for (Vehicle vehicle : availableVehicles) {

                vehicleList.append("ID: ")
                        .append(vehicle.getVehicleId())
                        .append(" | ")
                        .append(vehicle.getVehicleType())
                        .append(" | ")
                        .append(vehicle.getBrand())
                        .append(" ")
                        .append(vehicle.getModel())
                        .append(" | Capacity: ")
                        .append(vehicle.getPassengerCapacity())
                        .append("\n");
            }

            // Select driver
            showMessage("Available Drivers:\n\n" + driverList);

            String driverInput = askInput("Enter Driver ID:");

            if (driverInput == null) {
                return;
            }

            int driverID = Integer.parseInt(driverInput);

            User selectedUser = authService.findUserById(driverID);

            if (!(selectedUser instanceof Driver)) {

                showMessage("The selected ID does not belong to a driver.");
                return;
            }

            Driver selectedDriver = (Driver) selectedUser;

            // Select vehicle
            showMessage("Available Vehicles:\n\n" + vehicleList);

            String vehicleInput = askInput("Enter Vehicle ID:");

            if (vehicleInput == null) {
                return;
            }

            int vehicleID = Integer.parseInt(vehicleInput);

            Vehicle selectedVehicle = vehicleService.findVehicle(vehicleID);

            // Starting location
            String startLocation = askInput("Enter Starting Location:");

            if (startLocation == null) {
                return;
            }

            // Destination
            String destination = askInput("Enter Destination:");

            if (destination == null) {
                return;
            }

            // Simulate a plausible route distance.
            // A real map API is not being used.
            double totalDistance =
                    Math.round((2 + Math.random() * 28) * 10.0) / 10.0;

            Ride ride = rideService.createRide(
                    selectedDriver,
                    selectedVehicle,
                    (Rider) currentUser,
                    startLocation,
                    destination,
                    totalDistance
            );

            JOptionPane.showMessageDialog(
                    frame,
                    "Ride created successfully!\n\n"
                            + "Ride ID: " + ride.getRideID()
                            + "\nDriver: " + selectedDriver.getName()
                            + "\nVehicle: " + selectedVehicle.getVehicleType()
                            + "\nFrom: " + startLocation
                            + "\nDestination: " + destination
                            + "\nSimulated Distance: " + totalDistance + " km"
            );

        } catch (NumberFormatException e) {

            showMessage("Please enter a valid numeric ID.");

        } catch (Exception e) {

            showError(e);
        }
    }


    // --------------------------------------------------
    // SHOW SCHEDULED RIDES
    // --------------------------------------------------

    private void showScheduledRides() {

        try {

            ArrayList<Ride> rides = rideService.getScheduledRides();

            if (rides.isEmpty()) {

                showMessage("There are no scheduled rides right now.");
                return;
            }

            StringBuilder output = new StringBuilder();

            for (Ride ride : rides) {

                output.append(formatRide(ride));
                output.append("\n-----------------------------\n");
            }

            showLargeText("Scheduled Rides", output.toString());

        } catch (Exception e) {

            showError(e);
        }
    }


    // --------------------------------------------------
    // REQUEST TO JOIN A RIDE
    // --------------------------------------------------

    private void requestToJoinRide() {

        try {

            ArrayList<Ride> rides = rideService.getScheduledRides();

            if (rides.isEmpty()) {

                showMessage("There are no scheduled rides to join.");
                return;
            }

            StringBuilder output = new StringBuilder();

            for (Ride ride : rides) {

                output.append(formatRide(ride));
                output.append("\n-----------------------------\n");
            }

            showLargeText("Available Rides", output.toString());

            String rideInput = askInput("Enter Ride ID:");

            if (rideInput == null) {
                return;
            }

            int rideID = Integer.parseInt(rideInput);

            String pickupLocation = askInput("Enter Your Pickup Location:");

            if (pickupLocation == null) {
                return;
            }

            RideBooking booking = rideService.requestToJoinRide(
                    rideID,
                    (Rider) currentUser,
                    pickupLocation
            );

            JOptionPane.showMessageDialog(
                    frame,
                    "Join request submitted!\n\n"
                            + "Booking ID: " + booking.getBookingID()
                            + "\nStatus: " + booking.getStatus()
                            + "\nPickup: " + booking.get_pick_location()
                            + "\nDestination: " + booking.get_drop_location()
                            + "\nTravel Distance: " + booking.getTravelDistance() + " km"
                            + "\n\nWait for the ride creator to approve your request."
            );

        } catch (NumberFormatException e) {

            showMessage("Please enter a valid Ride ID.");

        } catch (Exception e) {

            showError(e);
        }
    }


    // --------------------------------------------------
    // SHOW MY BOOKINGS
    // --------------------------------------------------

    private void showMyBookings() {

        try {

            StringBuilder output = new StringBuilder();

            boolean found = false;

            for (Ride ride : rideService.getAllRides()) {

                for (RideBooking booking : ride.getBookingList()) {

                    if (booking.getPassenger().getId() == currentUser.getId()) {

                        found = true;

                        output.append("Ride ID: ")
                                .append(ride.getRideID())
                                .append("\nBooking ID: ")
                                .append(booking.getBookingID())
                                .append("\nPickup: ")
                                .append(booking.get_pick_location())
                                .append("\nDestination: ")
                                .append(booking.get_drop_location())
                                .append("\nDistance: ")
                                .append(booking.getTravelDistance())
                                .append(" km\nStatus: ")
                                .append(booking.getStatus())
                                .append("\nRide Status: ")
                                .append(ride.getRideStatus())
                                .append("\n-----------------------------\n");
                    }
                }
            }

            if (!found) {

                showMessage("You do not have any bookings yet.");

            } else {

                showLargeText("My Bookings", output.toString());
            }

        } catch (Exception e) {

            showError(e);
        }
    }


    // --------------------------------------------------
    // APPROVE / REJECT JOIN REQUESTS
    // --------------------------------------------------

    private void manageJoinRequests() {

        try {

            StringBuilder output = new StringBuilder();

            boolean found = false;

            // Only show rides created by the logged-in rider
            for (Ride ride : rideService.getAllRides()) {

                if (ride.getFirstRider().getId() != currentUser.getId()) {
                    continue;
                }

                for (RideBooking booking : ride.getBookingList()) {

                    if (booking.getStatus() == RideBooking.StatusOfBooking.pending) {

                        found = true;

                        output.append("Ride ID: ")
                                .append(ride.getRideID())
                                .append("\nBooking ID: ")
                                .append(booking.getBookingID())
                                .append("\nPassenger: ")
                                .append(booking.getPassenger().getName())
                                .append("\nPickup: ")
                                .append(booking.get_pick_location())
                                .append("\nStatus: ")
                                .append(booking.getStatus())
                                .append("\n-----------------------------\n");
                    }
                }
            }

            if (!found) {

                showMessage("You have no pending join requests.");
                return;
            }

            showLargeText("Pending Join Requests", output.toString());

            String rideInput = askInput("Enter Ride ID:");

            if (rideInput == null) {
                return;
            }

            String bookingInput = askInput("Enter Booking ID:");

            if (bookingInput == null) {
                return;
            }

            int rideID = Integer.parseInt(rideInput);
            int bookingID = Integer.parseInt(bookingInput);

            String[] choices = {"Approve", "Reject"};

            int choice = JOptionPane.showOptionDialog(
                    frame,
                    "Choose an action for this booking.",
                    "Booking Decision",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    choices,
                    choices[0]
            );

            if (choice == 0) {

                rideService.approveBooking(
                        rideID,
                        bookingID,
                        (Rider) currentUser
                );

                showMessage("Booking approved successfully.");

            } else if (choice == 1) {

                rideService.rejectBooking(
                        rideID,
                        bookingID,
                        (Rider) currentUser
                );

                showMessage("Booking rejected successfully.");
            }

        } catch (NumberFormatException e) {

            showMessage("Please enter valid numeric IDs.");

        } catch (Exception e) {

            showError(e);
        }
    }


    // --------------------------------------------------
    // START / COMPLETE / CANCEL RIDE
    // --------------------------------------------------

    private void manageRideStatus() {

        try {

            StringBuilder output = new StringBuilder();

            boolean found = false;

            for (Ride ride : rideService.getAllRides()) {

                if (ride.getFirstRider().getId() == currentUser.getId()) {

                    found = true;

                    output.append(formatRide(ride));
                    output.append("\n-----------------------------\n");
                }
            }

            if (!found) {

                showMessage("You have not created any rides.");
                return;
            }

            showLargeText("My Created Rides", output.toString());

            String rideInput = askInput("Enter Ride ID:");

            if (rideInput == null) {
                return;
            }

            int rideID = Integer.parseInt(rideInput);

            Ride selectedRide = rideService.findRide(rideID);

            // Only the first rider can manage this ride
            if (selectedRide.getFirstRider().getId() != currentUser.getId()) {

                showMessage("You are not the creator of this ride.");
                return;
            }

            String[] actions = {
                    "Start Ride",
                    "Complete Ride",
                    "Cancel Ride"
            };

            int choice = JOptionPane.showOptionDialog(
                    frame,
                    "Select an action.",
                    "Ride Management",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    actions,
                    actions[0]
            );

            if (choice == 0) {

                rideService.startRide(rideID);

                showMessage("Ride started successfully.");

            } else if (choice == 1) {

                rideService.completeRide(rideID);

                showMessage("Ride completed successfully.");

            } else if (choice == 2) {

                int confirm = JOptionPane.showConfirmDialog(
                        frame,
                        "Are you sure you want to cancel this ride?",
                        "Confirm Cancellation",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirm == JOptionPane.YES_OPTION) {

                    rideService.cancelRide(rideID);

                    showMessage("Ride cancelled successfully.");
                }
            }

        } catch (NumberFormatException e) {

            showMessage("Please enter a valid Ride ID.");

        } catch (Exception e) {

            showError(e);
        }
    }


    // --------------------------------------------------
    // CALCULATE MY FARE
    // --------------------------------------------------

    private void calculateMyFare() {

        try {

            String rideInput = askInput("Enter Ride ID:");

            if (rideInput == null) {
                return;
            }

            String bookingInput = askInput("Enter Your Booking ID:");

            if (bookingInput == null) {
                return;
            }

            int rideID = Integer.parseInt(rideInput);
            int bookingID = Integer.parseInt(bookingInput);

            Ride ride = rideService.findRide(rideID);

            // Check that this booking belongs to the logged-in rider
            boolean ownBooking = false;

            for (RideBooking booking : ride.getBookingList()) {

                if (booking.getBookingID() == bookingID
                        && booking.getPassenger().getId() == currentUser.getId()) {

                    ownBooking = true;
                    break;
                }
            }

            if (!ownBooking) {

                showMessage("That booking does not belong to your account.");
                return;
            }

            double fare = rideService.calculateFare(rideID, bookingID);

            JOptionPane.showMessageDialog(
                    frame,
                    "Your shared ride fare is: ৳"
                            + String.format("%.2f", fare),
                    "Fare Calculation",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException e) {

            showMessage("Please enter valid numeric IDs.");

        } catch (Exception e) {

            showError(e);
        }
    }


    // --------------------------------------------------
    // DRIVER DASHBOARD
    // --------------------------------------------------

    private JPanel createDriverPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextArea rideArea = new JTextArea();

        rideArea.setEditable(false);
        rideArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JButton refreshButton = new JButton("Refresh My Rides");

        refreshButton.addActionListener(e -> {

            try {

                rideArea.setText("");

                boolean found = false;

                for (Ride ride : rideService.getAllRides()) {

                    if (ride.getDriver().getId() == currentUser.getId()) {

                        found = true;

                        rideArea.append(formatRide(ride));
                        rideArea.append("\n-----------------------------\n");
                    }
                }

                if (!found) {
                    rideArea.setText("No rides are assigned to you.");
                }

            } catch (Exception ex) {

                showError(ex);
            }
        });

        panel.add(new JScrollPane(rideArea), BorderLayout.CENTER);
        panel.add(refreshButton, BorderLayout.SOUTH);

        // Load rides when the dashboard opens
        refreshButton.doClick();

        return panel;
    }


    // --------------------------------------------------
    // ADMIN DASHBOARD
    // --------------------------------------------------

    private void showAdminDashboard() {

        mainPanel.removeAll();

        JPanel dashboard = new JPanel(new BorderLayout(10, 10));

        dashboard.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel heading = new JLabel(
                "ADMIN PANEL",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));

        dashboard.add(heading, BorderLayout.NORTH);

        // Admin file panel
        JPanel filePanel = new JPanel(new BorderLayout(10, 10));

        JComboBox<String> fileBox = new JComboBox<>(
                new String[]{
                        "users.txt",
                        "vehicle.txt",
                        "rides.txt",
                        "booking.txt"
                }
        );

        JTextArea recordArea = new JTextArea();

        recordArea.setEditable(false);
        recordArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(recordArea);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        topPanel.add(new JLabel("Select Data File:"));
        topPanel.add(fileBox);

        JButton refreshButton = new JButton("View Records");

        topPanel.add(refreshButton);

        filePanel.add(topPanel, BorderLayout.NORTH);
        filePanel.add(scrollPane, BorderLayout.CENTER);

        // Admin actions
        JButton addButton = new JButton("Add Record");
        JButton updateButton = new JButton("Update Record");
        JButton deleteButton = new JButton("Delete Record");

        JPanel actionPanel = new JPanel(
                new GridLayout(1, 3, 10, 10)
        );

        actionPanel.add(addButton);
        actionPanel.add(updateButton);
        actionPanel.add(deleteButton);

        filePanel.add(actionPanel, BorderLayout.SOUTH);

        dashboard.add(filePanel, BorderLayout.CENTER);

        // Refresh records
        refreshButton.addActionListener(e -> {

            String selectedFile = (String) fileBox.getSelectedItem();

            refreshAdminRecords(selectedFile, recordArea);
        });

        // Add record
        addButton.addActionListener(e -> {

            String selectedFile = (String) fileBox.getSelectedItem();

            String record = askInput(
                    "Enter the complete record using | separators:\n\n"
                            + "Example: ID|field1|field2|field3"
            );

            if (record == null) {
                return;
            }

            try {

                adminService.addRecord(selectedFile, record);

                showMessage("Record added successfully.");

                refreshAdminRecords(selectedFile, recordArea);

            } catch (Exception ex) {

                showError(ex);
            }
        });

        // Update record
        updateButton.addActionListener(e -> {

            String selectedFile = (String) fileBox.getSelectedItem();

            String recordID = askInput("Enter the ID of the record to update:");

            if (recordID == null) {
                return;
            }

            String updatedRecord = askInput(
                    "Enter the complete updated record.\n"
                            + "Keep the same ID at the beginning."
            );

            if (updatedRecord == null) {
                return;
            }

            try {

                adminService.updateRecord(
                        selectedFile,
                        recordID,
                        updatedRecord
                );

                showMessage("Record updated successfully.");

                refreshAdminRecords(selectedFile, recordArea);

            } catch (Exception ex) {

                showError(ex);
            }
        });

        // Delete record
        deleteButton.addActionListener(e -> {

            String selectedFile = (String) fileBox.getSelectedItem();

            String recordID = askInput("Enter the ID of the record to delete:");

            if (recordID == null) {
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Are you sure you want to delete record "
                            + recordID + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            try {

                adminService.deleteRecord(selectedFile, recordID);

                showMessage("Record deleted successfully.");

                refreshAdminRecords(selectedFile, recordArea);

            } catch (Exception ex) {

                showError(ex);
            }
        });

        // Logout
        JButton logoutButton = new JButton("Logout");

        logoutButton.addActionListener(e -> logout());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        bottomPanel.add(logoutButton);

        dashboard.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(dashboard, BorderLayout.CENTER);

        mainPanel.revalidate();
        mainPanel.repaint();

        // Display users by default
        refreshAdminRecords("users.txt", recordArea);
    }


    // --------------------------------------------------
    // ADMIN - REFRESH FILE RECORDS
    // --------------------------------------------------

    private void refreshAdminRecords(
            String fileName,
            JTextArea recordArea
    ) {

        if (fileName == null) {
            return;
        }

        try {

            ArrayList<String> records = adminService.viewRecords(fileName);

            recordArea.setText("");

            if (records.isEmpty()) {

                recordArea.setText("No records found.");

                return;
            }

            for (String record : records) {

                recordArea.append(record);
                recordArea.append("\n");
            }

        } catch (Exception e) {

            showError(e);
        }
    }


    // --------------------------------------------------
    // FORMAT RIDE INFORMATION
    // --------------------------------------------------

    private String formatRide(Ride ride) {

        StringBuilder output = new StringBuilder();

        output.append("Ride ID: ")
                .append(ride.getRideID())
                .append("\n");

        output.append("Driver: ")
                .append(ride.getDriver().getName())
                .append(" (ID: ")
                .append(ride.getDriver().getId())
                .append(")\n");

        output.append("Vehicle: ")
                .append(ride.getVehicle().getVehicleType())
                .append(" - ")
                .append(ride.getVehicle().getBrand())
                .append(" ")
                .append(ride.getVehicle().getModel())
                .append("\n");

        output.append("First Passenger: ")
                .append(ride.getFirstRider().getName())
                .append("\n");

        output.append("Start: ")
                .append(ride.get_start_location())
                .append("\n");

        output.append("Destination: ")
                .append(ride.getDestination())
                .append("\n");

        output.append("Distance: ")
                .append(ride.getTotalDistance())
                .append(" km\n");

        output.append("Status: ")
                .append(ride.getRideStatus())
                .append("\n");

        return output.toString();
    }


    // --------------------------------------------------
    // LOGOUT
    // --------------------------------------------------

    private void logout() {

        currentUser = null;

        showHomePanel();
    }


    // --------------------------------------------------
    // GENERAL GUI HELPERS
    // --------------------------------------------------

    private String askInput(String message) {

        String input = JOptionPane.showInputDialog(
                frame,
                message
        );

        if (input == null) {
            return null;
        }

        input = input.trim();

        if (input.isEmpty()) {

            showMessage("Input cannot be empty.");

            return null;
        }

        return input;
    }


    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                frame,
                message,
                "Ride Sharing System",
                JOptionPane.INFORMATION_MESSAGE
        );
    }


    private void showError(Exception e) {

        String message = e.getMessage();

        if (message == null || message.trim().isEmpty()) {
            message = "An unexpected error occurred.";
        }

        JOptionPane.showMessageDialog(
                frame,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }


    private void showLargeText(String title, String content) {

        JTextArea textArea = new JTextArea(content, 20, 55);

        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(textArea);

        JOptionPane.showMessageDialog(
                frame,
                scrollPane,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }


    // --------------------------------------------------
    // MAIN METHOD
    // --------------------------------------------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                new Main();

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        null,
                        "Application could not start:\n" + e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}