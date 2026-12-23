package svrs;

import java.util.Objects;

/** Runnable regression checks with no testing libraries or external data. */
public final class RentalSystemTest {
    private static int checks;

    private RentalSystemTest() {
    }

    public static void main(String[] args) {
        validation();
        rates();
        records();
        bookingLifecycle();
        System.out.println("PASS: " + checks + " domain checks");
    }

    private static void validation() {
        equal(21, RentalUtils.validateAge(21), "Minimum age");
        equal(75, RentalUtils.validateAge(75), "Maximum age");
        fails(IllegalArgumentException.class, () -> RentalUtils.validateAge(20), "Age below minimum");
        fails(IllegalArgumentException.class, () -> RentalUtils.validateAge(76), "Age above maximum");
        equal(1, RentalUtils.validateDays(1), "Minimum duration");
        equal(30, RentalUtils.validateDays(30), "Maximum duration");
        fails(IllegalArgumentException.class, () -> RentalUtils.validateDays(0), "Duration below minimum");
        fails(IllegalArgumentException.class, () -> RentalUtils.validateDays(31), "Duration above maximum");
        equal("0500000001", RentalUtils.validateContact(" 0500000001 "), "Contact retains its zero");
        fails(IllegalArgumentException.class, () -> RentalUtils.validateContact(null), "Missing contact");
        fails(IllegalArgumentException.class, () -> RentalUtils.validateContact("050000001"), "Short contact");
        fails(IllegalArgumentException.class, () -> RentalUtils.validateContact("05000000001"), "Long contact");
        fails(IllegalArgumentException.class, () -> RentalUtils.validateContact("050000000A"), "Non-digit contact");
        fails(IllegalArgumentException.class, () -> new Customer("C1", " ", 30, "0500000001"), "Blank name");
        Customer customer = new Customer("C1", "Demo Customer", 30, "0500000001");
        customer.updateContactNumber("0500000002");
        equal("0500000002", customer.getContactNumber(), "Contact update");
        fails(IllegalArgumentException.class, () -> customer.updateContactNumber("bad"), "Invalid update");
        equal("0500000002", customer.getContactNumber(), "Invalid update preserves value");
    }

    private static void rates() {
        equal("Economy", RentalUtils.selectCategory(" economy "), "Category normalization");
        equal(350.0, RentalUtils.dailyRateFor("Luxury"), "Luxury daily base rate");
        fails(IllegalArgumentException.class, () -> RentalUtils.selectCategory("SUV"), "Unknown category");
        equal(360.0, RentalUtils.calculateBaseCharge(120, 3), "Base charge");
        Vehicle basic = new Vehicle("B1", "Base vehicle", "Economy");
        Vehicle economy = new EconomyVehicle("E1", "Economy vehicle", 0.10);
        Vehicle luxury = new LuxuryVehicle("L1", "Luxury vehicle", 65.0);
        equal(360.0, basic.calculateRentalCost(3), "Base method");
        equal(324.0, economy.calculateRentalCost(3), "Economy runtime override");
        equal(830.0, luxury.calculateRentalCost(2), "Luxury runtime override");
        equal(120.0, new EconomyVehicle("E2", "Zero discount", 0.0).calculateRentalCost(1),
                "Zero discount boundary");
        equal(0.0, new EconomyVehicle("E3", "Full discount", 1.0).calculateRentalCost(1),
                "Full discount boundary");
        equal(3599.96, new EconomyVehicle("E4", "Fractional discount", 0.00001).calculateRentalCost(30),
                "Final charge rounded to cents");
        fails(IllegalArgumentException.class, () -> new EconomyVehicle("E4", "Invalid", -0.1), "Lower discount guard");
        fails(IllegalArgumentException.class, () -> new EconomyVehicle("E4", "Invalid", 1.01), "Upper discount guard");
        fails(IllegalArgumentException.class, () -> new EconomyVehicle("E4", "Invalid", Double.NaN), "NaN discount");
        fails(IllegalArgumentException.class, () -> new LuxuryVehicle("L2", "Invalid", -1), "Negative service fee");
        fails(IllegalArgumentException.class, () -> economy.calculateRentalCost(0), "Economy validates days");
        fails(IllegalArgumentException.class, () -> luxury.calculateRentalCost(31), "Luxury validates days");
    }

    private static void records() {
        RecordManager<Customer> customers = new RecordManager<>();
        Customer customer = new Customer("C1", "Demo Customer", 30, "0500000001");
        customers.add(customer);
        customers.list().clear();
        equal(customer, customers.list().get(0), "Copy preserves internal records");
        RecordManager<Vehicle> vehicles = new RecordManager<>();
        vehicles.add(new EconomyVehicle("E1", "Economy", 0.10));
        vehicles.add(new LuxuryVehicle("L1", "Luxury", 65.0));
        equal(2, vehicles.list().size(), "One generic manager stores both vehicle subtypes");
    }

    private static void bookingLifecycle() {
        RentalManager manager = RentalManager.withDemoFleet();
        equal(6, manager.listVehicles().size(), "Demo fleet size");
        Customer customer = manager.prepareCustomer("Demo Customer", 30, "0500000001");
        Vehicle economy = manager.findVehicle(" e-101 ");
        Vehicle luxury = manager.findVehicle("L-201");
        equal(324.0, manager.quoteVehicle(economy, 3), "Economy quote");
        equal(true, economy.isAvailable(), "Quote preserves availability");
        equal(0, manager.listRentals().size(), "Quote creates no rental");
        fails(IllegalArgumentException.class, () -> manager.bookVehicle(customer, "MISSING", 3),
                "Unknown vehicle ID");
        fails(IllegalArgumentException.class, () -> manager.bookVehicle(customer, economy, 0),
                "Invalid booking duration");
        equal(0, manager.listCustomers().size(), "Failed booking registers no customer");
        equal(true, economy.isAvailable(), "Failed booking preserves availability");
        Rental bookedByID = manager.bookVehicle(customer, "e-101", 3);
        equal("R0001", bookedByID.getRentalID(), "First booking ID");
        equal(Rental.Status.ACTIVE, bookedByID.getStatus(), "New booking status");
        equal(false, economy.isAvailable(), "Booking updates availability");
        equal(324.0, bookedByID.getTotalCharge(), "Stored charge matches quote");
        fails(IllegalStateException.class, () -> manager.bookVehicle(customer, economy, 3), "Duplicate booking");
        fails(IllegalStateException.class, () -> new Rental("Direct", customer, economy, 3), "Rental protects availability");
        fails(IllegalStateException.class, () -> manager.quoteVehicle(economy, 3), "Booked vehicle quote rejected");
        equal(customer, manager.prepareCustomer("demo customer", 30, "0500000001"), "Customer reused");
        fails(IllegalArgumentException.class, () -> manager.prepareCustomer("Different Name", 30, "0500000001"),
                "Contact conflict");
        Rental bookedByObject = manager.bookVehicle(customer, luxury, 2);
        equal(830.0, bookedByObject.getTotalCharge(), "Vehicle overload uses luxury pricing");
        equal(1, manager.listCustomers().size(), "No duplicate customer record");
        fails(IllegalArgumentException.class, () -> manager.returnRental("R9999"), "Unknown return");
        manager.returnRental("r0001");
        equal(Rental.Status.RETURNED, bookedByID.getStatus(), "Return updates history");
        equal(true, economy.isAvailable(), "Return releases only the rented vehicle");
        equal(false, luxury.isAvailable(), "Other rental stays active");
        equal(324.0, bookedByID.getTotalCharge(), "Return preserves agreed charge");
        Rental rebooked = manager.bookVehicle(customer, economy, 1);
        equal(Rental.Status.ACTIVE, rebooked.getStatus(), "Returned vehicle can be booked again");
        fails(IllegalStateException.class, () -> manager.returnRental("R0001"), "Repeated return rejected");
        equal(false, economy.isAvailable(), "Repeated return cannot release a new rental");
        equal(3, manager.listRentals().size(), "History retains every successful rental");
    }

    private static void equal(Object expected, Object actual, String check) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(check + ": expected " + expected + ", received " + actual);
        }
        checks++;
    }

    private static void fails(Class<? extends Throwable> type, Runnable action, String check) {
        try {
            action.run();
        } catch (Exception exception) {
            if (type.isInstance(exception)) {
                checks++;
                return;
            }
            throw new AssertionError(check + ": unexpected exception", exception);
        }
        throw new AssertionError(check + ": expected " + type.getSimpleName());
    }
}
