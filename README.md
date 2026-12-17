# Local Ride Sharing System

A Java Swing desktop application for local ride-sharing and carpooling, built with Object-Oriented Programming (OOP) principles and flat-file persistence. Riders can initiate trips or join ongoing rides along a shared route, while fares are dynamically split based on the exact distance segments shared by passengers.

---

## Key Features

### Multi-Role Dashboards
* **Rider:**
  * **Create a Ride:** Select an available driver and vehicle, define start and destination locations, and set total route distance.
  * **Join an Existing Ride:** Browse scheduled or ongoing rides with open seats and submit a join request from a pickup point along the route.
  * **Manage Passenger Requests:** The ride creator (First Rider) can approve or reject incoming join requests from other passengers.
  * **My Bookings & Fare:** Track booking statuses and view dynamically calculated fares in BDT.
* **Driver:**
  * **Register Vehicle:** Add vehicles across 6 categories (`Private Car`, `CNG`, `Motorbike`, `Scooty`, `Jeep`, `Microbus`) with custom seating capacities, base fares, and per-kilometer rates.
  * **Manage Availability:** Toggle vehicle availability when not assigned to an active trip.
  * **Ride Lifecycle Control:** Start scheduled rides, update live travelled distance (KM), complete trips, or cancel rides.
* **Admin:**
  * System-wide read-only views for all registered users, vehicles, and active/completed rides.

### Segment-Based Carpool Fare Splitting
* **Base Fare Split:** The vehicle's base fare is divided equally among all confirmed passengers who rode.
* **Distance Segment Split:** The route is divided into segments based on where each passenger boards. For each segment, the distance cost (`segmentDistance * farePerKm`) is split equally among the passengers currently on board during that stretch.

### Input Validation & Data Persistence
* **Strict Domain Validation:** Enforces English-only names, valid `@gmail.com` email addresses, 11-digit Bangladeshi mobile numbers (`013`–`019`, supporting `+880` and `880` prefixes), and unique vehicle registration numbers.
* **File-Based Storage:** Automatically creates a `data/` directory and persists state across sessions in pipe-delimited (`|`) text files (`users.txt`, `vehicle.txt`, `rides.txt`, `booking.txt`).

---

## Project Architecture

```text
src/
└── app/
    ├── Main.java                       # Java Swing GUI entry point and dashboard controller
    ├── exceptions/                     # Custom checked exceptions
    │   ├── BookingException.java
    │   ├── DataStorageException.java
    │   ├── DuplicateUserException.java
    │   ├── RideNotFoundException.java
    │   ├── UserNotFoundException.java
    │   └── VehicleNotAvailableException.java
    ├── interfaces/                     # Core contracts
    │   ├── FareCalculate.java
    │   └── Identifiable.java
    ├── persistance/                    # File I/O engine
    │   └── DataManager.java
    ├── ride/                           # Trip & booking domain models
    │   ├── Ride.java
    │   └── RideBooking.java
    ├── service/                        # Business logic & state management
    │   ├── AdminService.java
    │   ├── AuthService.java
    │   ├── RideService.java
    │   └── VehicleService.java
    ├── userTypes/                      # User inheritance hierarchy
    │   ├── Admin.java
    │   ├── Driver.java
    │   ├── Rider.java
    │   └── User.java
    └── vehicleTypes/                   # Vehicle inheritance hierarchy
        ├── CNG.java
        ├── Jeep.java
        ├── Microbus.java
        ├── Motorbike.java
        ├── PrivateCar.java
        ├── Scooty.java
        └── Vehicle.java
```

---

## System Workflow

1. **Startup:** `Main.java` initializes `DataManager` and loads existing records into `AuthService`, `VehicleService`, and `RideService`.
2. **Authentication:** Users register or log in through the Login window and are routed to the `Rider`, `Driver`, or `Admin` dashboard based on their role.
3. **Vehicle Setup:** A `Driver` registers a vehicle and sets its status to Available.
4. **Ride Creation:** A `Rider` selects an available driver/vehicle, enters the route and distance, and creates a ride (becoming the First Rider).
5. **Carpool Joining:** Other riders browse available rides and submit join requests from a pickup point along the route.
6. **Request Approval:** The First Rider reviews pending join requests and approves or rejects each passenger.
7. **Trip Execution:** The Driver starts the ride, updates the travelled distance (KM) along the route, and marks the ride complete upon arrival.
8. **Fare Calculation:** `RideService` splits the base fare and each distance segment among the confirmed passengers on board, displaying the final amount in each rider's bookings view.

> **Note:** On first launch, the application automatically generates a `data/` folder in the project root containing `users.txt`, `vehicle.txt`, `rides.txt`, and `booking.txt`.

---

## Data Storage Format

All records are stored as pipe-separated (`|`) lines inside the `data/` directory:

| File | Format |
| :--- | :--- |
| `users.txt` | `ID \| role \| name \| email \| phone \| password` |
| `vehicle.txt` | `ID \| type \| brand \| model \| registration \| capacity \| baseFare \| farePerKm \| ownerDriverID` |
| `rides.txt` | `ID \| driverID \| vehicleID \| firstRiderID \| firstBookingID \| start \| destination \| distance \| status \| currentDistance` |
| `booking.txt` | `ID \| rideID \| riderID \| pickLocation \| pickDistance \| status` |


## Team Members

| | Member 1 | Member 2 | Member 3 | Member 4 |
| :--- | :--- | :--- | :--- | :--- |
| **Name** | Tamim Sadiq Sneho | Gazi mahin uddin ahmed | SK Rakinul Haque | Abdullah Al Nahian |
| **ID** | 2531929642 | 2522871642 | 2532182641 | 2531681642 |

