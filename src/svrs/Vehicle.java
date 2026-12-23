package svrs;

/**
 * Vehicle entity class, and the PARENT (superclass)
 * of EconomyVehicle and LuxuryVehicle.
 * Encapsulation: all fields are private; availability can only be
 * changed by the booking/return process, not from outside the package.
 */
public class Vehicle {
    private final String vehicleID;     // e.g. E-101
    private final String model;         // e.g. Toyota Yaris
    private final String category;      // "Economy" or "Luxury"
    private final double dailyRate;     // AED per day, taken from the category
    private boolean available = true;   // every new vehicle starts as available

    /** Constructor: validates the inputs and picks the daily rate from the category. */
    public Vehicle(String vehicleID, String model, String category) {
        this.vehicleID = RentalUtils.requiredText(vehicleID, "Vehicle ID");
        this.model = RentalUtils.requiredText(model, "Model");
        this.category = RentalUtils.selectCategory(category);
        this.dailyRate = RentalUtils.dailyRateFor(this.category);  // named constant rate
    }

    // ---- Getters ("final" = subclasses cannot override them) ----
    public final String getVehicleID() {
        return vehicleID;
    }

    public final String getModel() {
        return model;
    }

    public final String getCategory() {
        return category;
    }

    public final double getDailyRate() {
        return dailyRate;
    }

    /** Required method: true if the vehicle can be booked right now. */
    public final boolean isAvailable() {
        return available;
    }

    /**
     * Method that the subclasses OVERRIDE.
     * Basic cost = dailyRate x days. EconomyVehicle and LuxuryVehicle
     * replace this with their own formula (runtime polymorphism).
     */
    public double calculateRentalCost(int days) {
        return RentalUtils.roundCharge(RentalUtils.calculateBaseCharge(dailyRate, days));
    }

    // Called by Rental when a booking is made. Package-private (no "public"),
    // so only classes in package svrs can change availability.
    final void markBooked() {
        if (!available) {
            // Rule: an unavailable vehicle cannot be booked twice
            throw new IllegalStateException("Vehicle " + vehicleID + " is already booked.");
        }
        available = false;
    }

    // Called by Rental when the vehicle is returned.
    final void markReturned() {
        available = true;
    }
}
