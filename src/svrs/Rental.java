package svrs;

import java.util.Objects;

/**
 * Rental class: LINKS one Customer object with one
 * Vehicle object (object interaction / association).
 * It rejects unavailable vehicles and updates availability on
 * booking and on return.
 */
public final class Rental {
    /** The two possible states of a rental. */
    public enum Status {
        ACTIVE, RETURNED
    }

    private final String rentalID;      // e.g. R0001
    private final Customer customer;    // the customer who rents
    private final Vehicle vehicle;      // the rented vehicle
    private final int rentalDays;       // 1-30
    private final double totalCharge;   // price fixed at the moment of booking
    private Status status;              // ACTIVE or RETURNED

    /** Creating a Rental = making a booking. */
    public Rental(String rentalID, Customer customer, Vehicle vehicle, int rentalDays) {
        this.rentalID = RentalUtils.requiredText(rentalID, "Rental ID");
        // requireNonNull throws an error if the customer or vehicle is missing
        this.customer = Objects.requireNonNull(customer, "Customer is required.");
        this.vehicle = Objects.requireNonNull(vehicle, "Vehicle is required.");
        this.rentalDays = RentalUtils.validateDays(rentalDays);
        // Polymorphism: the correct calculateRentalCost() runs (Economy or Luxury).
        // The price is calculated BEFORE availability changes, so if the price
        // fails the vehicle is not left marked as booked.
        totalCharge = vehicle.calculateRentalCost(rentalDays);
        vehicle.markBooked();     // rejects the booking if the vehicle is unavailable
        status = Status.ACTIVE;   // a new rental is always Active
    }

    // ---- Getters ----
    public String getRentalID() {
        return rentalID;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getRentalDays() {
        return rentalDays;
    }

    public double getTotalCharge() {
        return totalCharge;
    }

    public Status getStatus() {
        return status;
    }

    /** Completes the return: the vehicle becomes available and status becomes Returned. */
    public void returnVehicle() {
        if (status == Status.RETURNED) {
            // A rental cannot be returned twice
            throw new IllegalStateException("Rental " + rentalID + " has already been returned.");
        }
        vehicle.markReturned();      // vehicle is available again
        status = Status.RETURNED;
    }
}
