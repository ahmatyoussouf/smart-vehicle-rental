package svrs;

/**
 * Customer entity class.
 * Encapsulation: every field is private and is reached only through
 * public methods. Data is validated in the constructor, so an invalid
 * Customer object can never be created.
 */
public final class Customer {
    private final String customerID;   // e.g. C0001 (final = cannot change after creation)
    private final String fullName;
    private final int age;             // must be 21-75
    private String contactNumber;      // not final, because it can be updated

    /** Constructor: validates every value before storing it. */
    public Customer(String customerID, String fullName, int age, String contactNumber) {
        this.customerID = RentalUtils.requiredText(customerID, "Customer ID");
        this.fullName = RentalUtils.requiredText(fullName, "Full name");
        this.age = RentalUtils.validateAge(age);
        updateContactNumber(contactNumber);   // reuse the same validation as updates
    }

    // ---- Getters (read-only access to the private fields) ----
    public String getCustomerID() {
        return customerID;
    }

    public String getFullName() {
        return fullName;
    }

    public int getAge() {
        return age;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    /**
     * Required method: changes the contact number.
     * It works like a setter but validates the new number first (10 digits).
     * If the new number is invalid, the old number stays unchanged.
     */
    public void updateContactNumber(String contactNumber) {
        this.contactNumber = RentalUtils.validateContact(contactNumber);
    }
}
