package svrs;

/**
 * INHERITANCE: EconomyVehicle "is a" Vehicle.
 * It adds one extra field: discountRate (0 to 1, e.g. 0.10 = 10% off).
 */
public final class EconomyVehicle extends Vehicle {
    private final double discountRate;

    public EconomyVehicle(String vehicleID, String model, double discountRate) {
        // super(...) calls the parent (Vehicle) constructor; the category is fixed to Economy
        super(vehicleID, model, "Economy");
        // Rule: discount must be from 0 to 1 (also rejects NaN / Infinity)
        if (!Double.isFinite(discountRate) || discountRate < 0.0 || discountRate > 1.0) {
            throw new IllegalArgumentException("Discount rate must be between 0 and 1.");
        }
        this.discountRate = discountRate;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    /**
     * OVERRIDING the parent method.
     * Economy cost = dailyRate x days x (1 - discountRate)
     * Example: 120 x 3 x (1 - 0.10) = 324.00 AED
     */
    @Override
    public double calculateRentalCost(int days) {
        double baseCharge = RentalUtils.calculateBaseCharge(getDailyRate(), days);
        return RentalUtils.roundCharge(baseCharge * (1.0 - discountRate));
    }
}
