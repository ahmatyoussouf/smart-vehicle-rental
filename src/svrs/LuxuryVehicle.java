package svrs;

/**
 * INHERITANCE: LuxuryVehicle "is a" Vehicle.
 * It adds one extra field: dailyServiceFee (added to every rental day).
 */
public final class LuxuryVehicle extends Vehicle {
    private final double dailyServiceFee;

    public LuxuryVehicle(String vehicleID, String model, double dailyServiceFee) {
        super(vehicleID, model, "Luxury");   // parent constructor, category fixed to Luxury
        // The service fee cannot be negative
        this.dailyServiceFee = RentalUtils.requireNonNegative(dailyServiceFee, "Service fee");
    }

    public double getDailyServiceFee() {
        return dailyServiceFee;
    }

    /**
     * OVERRIDING the parent method.
     * Luxury cost = (dailyRate + dailyServiceFee) x days
     * Example: (350 + 65) x 2 = 830.00 AED
     */
    @Override
    public double calculateRentalCost(int days) {
        double effectiveDailyRate = getDailyRate() + dailyServiceFee;
        return RentalUtils.roundCharge(RentalUtils.calculateBaseCharge(effectiveDailyRate, days));
    }
}
