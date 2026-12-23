package svrs;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Utility class with static helper methods.
 * It holds the validation rules, the category selection (switch)
 * and the basic rental charge calculation used by the whole system.
 * All methods are static, so we call them as RentalUtils.method().
 */
public final class RentalUtils {

    // ---- Named constants (no "magic numbers" in the code) ----
    public static final int MIN_AGE = 21;             // youngest customer allowed
    public static final int MAX_AGE = 75;             // oldest customer allowed
    public static final int MIN_DAYS = 1;             // shortest rental
    public static final int MAX_DAYS = 30;            // longest rental
    public static final int CONTACT_LENGTH = 10;      // contact number must have 10 digits
    public static final double ECONOMY_DAILY_RATE = 120.00;  // AED per day
    public static final double LUXURY_DAILY_RATE = 350.00;   // AED per day

    // Private constructor: nobody can create an object of a utility class.
    private RentalUtils() {
    }

    /** Checks that the age is between 21 and 75 (if-else validation). */
    public static int validateAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            // Invalid input -> throw an exception with a clear message for the GUI
            throw new IllegalArgumentException("Customer age must be 21 to 75.");
        }
        return age;
    }

    /** Checks that the rental duration is between 1 and 30 days. */
    public static int validateDays(int days) {
        if (days < MIN_DAYS || days > MAX_DAYS) {
            throw new IllegalArgumentException("Rental duration must be 1 to 30 days.");
        }
        return days;
    }

    /**
     * Checks that the contact number has exactly 10 digits.
     * A for loop checks every character one by one.
     * It is kept as a String so a leading zero (e.g. 050...) is not lost.
     */
    public static String validateContact(String contact) {
        // If contact is null use "", otherwise remove spaces at both ends
        String digits = contact == null ? "" : contact.trim();
        if (digits.length() != CONTACT_LENGTH) {
            throw new IllegalArgumentException("Contact number must contain 10 digits.");
        }
        // Loop through each character and reject anything that is not 0-9
        for (int index = 0; index < digits.length(); index++) {
            char digit = digits.charAt(index);
            if (digit < '0' || digit > '9') {
                throw new IllegalArgumentException("Contact number must contain 10 digits.");
            }
        }
        return digits;
    }

    /** Makes sure a text field is not empty, then returns it without extra spaces. */
    public static String requiredText(String text, String field) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return text.trim();
    }

    /**
     * Category selection using a switch statement.
     * Accepts "economy", "LUXURY", etc. and returns the standard name.
     */
    public static String selectCategory(String value) {
        // toUpperCase makes the check case-insensitive (Locale.ROOT = same result on every PC)
        switch (requiredText(value, "Category").toUpperCase(Locale.ROOT)) {
            case "ECONOMY":
                return "Economy";
            case "LUXURY":
                return "Luxury";
            default:
                // Any other category (e.g. "SUV") is rejected
                throw new IllegalArgumentException("Category must be Economy or Luxury.");
        }
    }

    /** Second switch: returns the daily rate constant for the chosen category. */
    public static double dailyRateFor(String value) {
        switch (selectCategory(value)) {
            case "Economy":
                return ECONOMY_DAILY_RATE;
            case "Luxury":
                return LUXURY_DAILY_RATE;
            default:
                throw new IllegalArgumentException("Unsupported vehicle category.");
        }
    }

    /** Base rental charge = daily rate x number of days. */
    public static double calculateBaseCharge(double dailyRate, int days) {
        requireNonNegative(dailyRate, "Daily rate");   // rate cannot be negative
        return dailyRate * validateDays(days);         // days are validated first
    }

    // Helper: rejects negative numbers and NaN/Infinity values.
    static double requireNonNegative(double value, String field) {
        if (!Double.isFinite(value) || value < 0.0) {
            throw new IllegalArgumentException(field + " must be a finite, non-negative amount.");
        }
        return value;
    }

    // Helper: rounds money to 2 decimal places (e.g. 323.999 -> 324.00).
    // BigDecimal is used because double alone can give tiny rounding errors.
    static double roundCharge(double amount) {
        requireNonNegative(amount, "Rental charge");
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
