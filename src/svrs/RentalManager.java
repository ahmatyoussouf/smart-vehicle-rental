package svrs;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * RentalManager: the "service" class that applies the
 * business rules. The GUI calls this class; it never changes the data directly.
 * It stores everything in three generic RecordManager objects.
 */
public final class RentalManager {
    private final RecordManager<Customer> customers = new RecordManager<>();
    // Polymorphism: one list of type Vehicle holds BOTH EconomyVehicle and LuxuryVehicle objects
    private final RecordManager<Vehicle> vehicles = new RecordManager<>();
    private final RecordManager<Rental> rentals = new RecordManager<>();
    private int nextRentalNumber = 1;   // used to build R0001, R0002, ...

    /** Creates a manager with 6 sample vehicles (3 Economy + 3 Luxury). */
    public static RentalManager withDemoFleet() {
        RentalManager manager = new RentalManager();
        // EconomyVehicle(id, model, discountRate)
        manager.addVehicle(new EconomyVehicle("E-101", "Toyota Yaris", 0.10));
        manager.addVehicle(new EconomyVehicle("E-102", "Nissan Sunny", 0.15));
        manager.addVehicle(new EconomyVehicle("E-103", "Kia Rio", 0.05));
        // LuxuryVehicle(id, model, dailyServiceFee)
        manager.addVehicle(new LuxuryVehicle("L-201", "Lexus ES 350", 65.00));
        manager.addVehicle(new LuxuryVehicle("L-202", "BMW 530i", 85.00));
        manager.addVehicle(new LuxuryVehicle("L-203", "Mercedes-Benz E-Class", 95.00));
        return manager;
    }

    /** Adds a vehicle to the fleet; two vehicles cannot share the same ID. */
    public void addVehicle(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "Vehicle is required.");
        for (Vehicle registered : vehicles.list()) {
            if (registered.getVehicleID().equalsIgnoreCase(vehicle.getVehicleID())) {
                throw new IllegalArgumentException("Vehicle ID is already registered.");
            }
        }
        vehicles.add(vehicle);
    }

    // ---- Simple list methods used by the GUI tables ----
    public List<Customer> listCustomers() {
        return customers.list();
    }

    public List<Vehicle> listVehicles() {
        return vehicles.list();
    }

    public List<Rental> listRentals() {
        return rentals.list();
    }

    /** Finds a vehicle by its ID (not case-sensitive), e.g. "e-101" finds E-101. */
    public Vehicle findVehicle(String vehicleID) {
        String id = RentalUtils.requiredText(vehicleID, "Vehicle ID");
        for (Vehicle vehicle : vehicles.list()) {
            if (vehicle.getVehicleID().equalsIgnoreCase(id)) {
                return vehicle;
            }
        }
        throw new IllegalArgumentException("Vehicle " + id + " was not found.");
    }

    /**
     * Validates the customer details from the form.
     * If the contact number already exists, the same customer is reused;
     * otherwise a new Customer is created with the next free ID (C0001, C0002, ...).
     */
    public Customer prepareCustomer(String fullName, int age, String contactNumber) {
        String name = RentalUtils.requiredText(fullName, "Full name");
        RentalUtils.validateAge(age);
        String contact = RentalUtils.validateContact(contactNumber);
        for (Customer customer : customers.list()) {
            if (customer.getContactNumber().equals(contact)) {
                // Same contact but different name/age -> probably a typing mistake
                if (!customer.getFullName().equalsIgnoreCase(name) || customer.getAge() != age) {
                    throw new IllegalArgumentException(
                            "This contact is registered to a different name or age.");
                } else {
                    return customer;   // returning customer
                }
            }
        }
        // New customer: generate an ID that is not used yet (do-while loop)
        int nextCustomerNumber = customers.list().size() + 1;
        String id;
        do {
            id = String.format(Locale.ROOT, "C%04d", nextCustomerNumber++);   // C0001 format
        } while (customerIDExists(id));
        return new Customer(id, name, age, contact);
    }

    // Helper: true if a customer with this ID already exists.
    private boolean customerIDExists(String id) {
        for (Customer customer : customers.list()) {
            if (customer.getCustomerID().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Price quote only (nothing is booked).
     * vehicle.calculateRentalCost() is called through a Vehicle reference,
     * and Java runs the Economy or Luxury version at runtime (polymorphism).
     */
    public double quoteVehicle(Vehicle vehicle, int days) {
        requireBookableVehicle(vehicle);
        return vehicle.calculateRentalCost(days);
    }

    /**
     * OVERLOADING (version 1): book using the vehicle ID (a String).
     * It finds the Vehicle object, then calls version 2, so both
     * versions follow exactly the same booking rules.
     */
    public Rental bookVehicle(Customer customer, String vehicleID, int days) {
        return bookVehicle(customer, findVehicle(vehicleID), days);
    }

    /**
     * OVERLOADING (version 2): book using the Vehicle object.
     * Same method name, different parameter list (Vehicle instead of String).
     */
    public Rental bookVehicle(Customer customer, Vehicle vehicle, int days) {
        // 1. Validate everything first
        Objects.requireNonNull(customer, "Customer is required.");
        requireBookableVehicle(vehicle);   // must be in the fleet AND available
        RentalUtils.validateDays(days);
        // 2. Check if this customer is already registered
        boolean knownCustomer = false;
        for (Customer registered : customers.list()) {
            if (registered == customer) {
                knownCustomer = true;   // same object -> returning customer
            } else if (registered.getCustomerID().equalsIgnoreCase(customer.getCustomerID())
                    || registered.getContactNumber().equals(customer.getContactNumber())) {
                // A different customer object with the same ID or contact is not allowed
                throw new IllegalArgumentException("Customer ID or contact is already registered.");
            }
        }
        // 3. Create the rental (this also marks the vehicle as booked)
        String id = String.format(Locale.ROOT, "R%04d", nextRentalNumber);   // R0001 format
        Rental rental = new Rental(id, customer, vehicle, days);
        // 4. Save the records only after the booking succeeded
        if (!knownCustomer) {
            customers.add(customer);
        }
        rentals.add(rental);
        nextRentalNumber++;
        return rental;
    }

    /** Finds the rental by ID and completes the return. */
    public Rental returnRental(String rentalID) {
        String id = RentalUtils.requiredText(rentalID, "Rental ID");
        for (Rental rental : rentals.list()) {
            if (rental.getRentalID().equalsIgnoreCase(id)) {
                rental.returnVehicle();   // vehicle available again, status = Returned
                return rental;
            }
        }
        throw new IllegalArgumentException("Rental " + id + " was not found.");
    }

    // Helper: the vehicle must belong to this fleet and must be available.
    private void requireBookableVehicle(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "Vehicle is required.");
        // "!=" compares object references: it must be the SAME object from our fleet
        if (findVehicle(vehicle.getVehicleID()) != vehicle) {
            throw new IllegalArgumentException("Select a registered vehicle from the fleet.");
        }
        if (!vehicle.isAvailable()) {
            throw new IllegalStateException("Vehicle " + vehicle.getVehicleID() + " is already booked.");
        }
    }
}
