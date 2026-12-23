package svrs;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Main window (JFrame) of the application.
 * It holds two screens in a CardLayout: the staff login panel and the
 * dashboard panel. It also acts as the "controller": the buttons call the
 * methods below, and these methods call the backend from Tasks 1-4.
 */
public final class RentalGUI extends javax.swing.JFrame {
    private static final long serialVersionUID = 1L;
    // Basic staff credentials (demo values for the classroom project)
    private static final String STAFF_USERNAME = "staff";
    private static final String STAFF_PASSWORD = "SVRS2026";
    private final RentalManager manager;   // the backend business logic

    /** Default constructor: starts with the 6 sample vehicles. */
    public RentalGUI() {
        this(RentalManager.withDemoFleet());
    }

    public RentalGUI(RentalManager manager) {
        this.manager = Objects.requireNonNull(manager, "Rental manager is required.");
        initComponents();                     // builds the window (NetBeans generated)
        login.onSignIn(this::authenticate);   // Sign in button -> authenticate()
        dashboard.bind(this);                 // dashboard buttons -> this controller
        connectListeners();
        refreshTables();                      // fill the JTables with data
        showLogin();                          // the app always starts on the login screen
    }

    /** Program entry point: Swing windows are created on the Event Dispatch Thread. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RentalGUI().setVisible(true));
    }

    // Extra event listeners (the button ActionListeners are in the panel forms)
    private void connectListeners() {
        JTable fleet = dashboard.fleetTable();
        JTable history = dashboard.historyTable();
        // When the user selects a vehicle row, show it in the booking panel
        fleet.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateSelection();
            }
        });
        // When the user selects a rental row, copy its ID into the return field
        history.getSelectionModel().addListSelectionListener(event -> {
            int row = history.getSelectedRow();
            if (!event.getValueIsAdjusting() && row >= 0) {
                dashboard.setReturnID(history.getValueAt(row, 0).toString());
            }
        });
        // If the number of days changes, the old quote is cleared (it is no longer correct)
        dashboard.daysField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { resetQuote(); }
            @Override public void removeUpdate(DocumentEvent event) { resetQuote(); }
            @Override public void changedUpdate(DocumentEvent event) { resetQuote(); }
        });
    }

    /** Staff login check: runs when the Sign in button is clicked. */
    private void authenticate() {
        char[] password = login.takePassword();
        boolean authorized = STAFF_USERNAME.equals(login.username())
                && Arrays.equals(STAFF_PASSWORD.toCharArray(), password);
        Arrays.fill(password, '\0');   // wipe the password from memory after checking
        if (authorized) {
            // Correct -> switch the card to the dashboard
            showCard("dashboard", 995, 650, 1160, 754);
            getRootPane().setDefaultButton(null);
            dashboard.fleetTable().requestFocusInWindow();
        } else {
            // Wrong -> stay on the login screen and show an error
            login.showError("Username or password is incorrect.");
        }
    }

    /** Shows the login screen and clears the dashboard (also used by Sign out). */
    void showLogin() {
        login.reset();
        dashboard.resetFields();
        dashboard.showStatus("Select a fleet vehicle to start a booking.", false);
        showCard("login", 475, 375, 500, 395);
        getRootPane().setDefaultButton(login.defaultButton());   // Enter key = Sign in
        SwingUtilities.invokeLater(login::focusUsername);
    }

    // Switches the CardLayout to a screen and resizes/centres the window.
    private void showCard(String name, int minWidth, int minHeight, int width, int height) {
        ((CardLayout) screenHost.getLayout()).show(screenHost, name);
        setMinimumSize(new Dimension(minWidth, minHeight));
        setSize(width, height);
        setLocationRelativeTo(null);   // centre on screen
    }

    /** "Calculate charge" button: shows the price without booking. */
    void calculateQuote() {
        runAction(() -> {
            Vehicle vehicle = selectedVehicle();
            int days = readInteger(dashboard.daysField(), "Rental days");
            double charge = manager.quoteVehicle(vehicle, days);   // polymorphic cost
            dashboard.setQuote(money(charge) + " for " + days + (days == 1 ? " day" : " days"));
            dashboard.showStatus("Charge calculated for " + vehicle.getVehicleID() + ".", false);
        });
    }

    /** "Book vehicle" button: validates the form, books, then refreshes the tables. */
    void bookVehicle() {
        runAction(() -> {
            Vehicle vehicle = selectedVehicle();
            int days = RentalUtils.validateDays(readInteger(dashboard.daysField(), "Rental days"));
            // Validate name, age and contact, and get the Customer object
            Customer customer = manager.prepareCustomer(dashboard.customerName(),
                    readInteger(dashboard.ageField(), "Age"), dashboard.contactNumber());
            // Uses the overloaded bookVehicle(Customer, String vehicleID, int days)
            Rental rental = manager.bookVehicle(customer, vehicle.getVehicleID(), days);
            refreshTables();   // the vehicle now shows "Booked"
            dashboard.setReturnID(rental.getRentalID());
            dashboard.showStatus("Booked " + rental.getRentalID() + " for "
                    + rental.getCustomer().getFullName() + " | Total " + money(rental.getTotalCharge()), false);
        });
    }

    /** "Complete return" button: returns the rental and refreshes the tables. */
    void completeReturn() {
        runAction(() -> {
            Rental rental = manager.returnRental(dashboard.returnID());
            refreshTables();   // the vehicle shows "Available" again
            dashboard.setReturnID(rental.getRentalID());
            dashboard.showStatus("Returned " + rental.getRentalID() + " | " + rental.getVehicle().getModel()
                    + " is available again | Charge " + money(rental.getTotalCharge()), false);
        });
    }

    // Reloads the Rental history JTable from the backend (called after every booking/return).
    private void refreshTables() {
        refreshFleet();
        DefaultTableModel model = dashboard.historyModel();
        model.setRowCount(0);   // remove old rows
        int active = 0;
        int returned = 0;
        for (Rental rental : manager.listRentals()) {
            boolean isActive = rental.getStatus() == Rental.Status.ACTIVE;
            if (isActive) {
                active++;
            } else {
                returned++;
            }
            // One table row per rental
            model.addRow(new Object[]{rental.getRentalID(), rental.getCustomer().getFullName(),
                rental.getVehicle().getVehicleID(), rental.getRentalDays(), rental.getTotalCharge(),
                isActive ? "Active" : "Returned"});
        }
        dashboard.setRentalSummary(active + " active  /  " + returned + " returned");
    }

    // Reloads the Vehicle fleet JTable, applying the category / "Available only" filters.
    void refreshFleet() {
        DefaultTableModel model = dashboard.fleetModel();
        model.setRowCount(0);
        int available = 0;
        int total = 0;
        String filter = dashboard.categoryFilter();
        // Each element is a Vehicle reference, but the real object is Economy or Luxury
        for (Vehicle vehicle : manager.listVehicles()) {
            total++;
            if (vehicle.isAvailable()) {
                available++;
            }
            boolean matchingCategory = "All categories".equals(filter)
                    || filter.equals(vehicle.getCategory());
            if (matchingCategory && (!dashboard.availableOnly() || vehicle.isAvailable())) {
                model.addRow(new Object[]{vehicle.getVehicleID(), vehicle.getModel(),
                    vehicle.getCategory(), vehicle.getDailyRate(),
                    vehicle.isAvailable() ? "Available" : "Booked"});
            }
        }
        dashboard.setFleetSummary(available + " of " + total + " available");
        updateSelection();
    }

    // Returns the Vehicle object for the selected row of the fleet table.
    private Vehicle selectedVehicle() {
        JTable fleet = dashboard.fleetTable();
        int row = fleet.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException("Select a vehicle in the fleet.");
        }
        // Read the ID from column 0 of the row as displayed (works even after sorting)
        return manager.findVehicle(fleet.getValueAt(row, 0).toString());
    }

    // Updates the "selected vehicle" label in the booking panel.
    private void updateSelection() {
        JTable fleet = dashboard.fleetTable();
        int row = fleet.getSelectedRow();
        dashboard.setSelection(row < 0 ? "Select a vehicle in the fleet."
                : fleet.getValueAt(row, 0) + "  /  " + fleet.getValueAt(row, 1));
        resetQuote();
    }

    private void resetQuote() {
        dashboard.setQuote("No quote calculated");
    }

    /**
     * Error handling for every button: runs the action, and if validation
     * throws an exception, the message is shown in red in the status bar
     * instead of crashing the program.
     */
    private void runAction(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            dashboard.showStatus(exception.getMessage(), true);
        }
    }

    // Converts a JTextField's text into an int, with a friendly error message.
    private static int readInteger(JTextField field, String caption) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(caption + " must be a whole number.");
        }
    }

    // Formats a number as money, e.g. 324.0 -> "AED 324.00"
    static String money(double value) {
        return String.format(Locale.ROOT, "AED %,.2f", value);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        screenHost = new javax.swing.JPanel();
        login = new svrs.StaffLoginPanel();
        dashboard = new svrs.RentalDashboardPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Smart Vehicle Rental System");

        screenHost.setLayout(new java.awt.CardLayout());
        screenHost.add(login, "login");
        screenHost.add(dashboard, "dashboard");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(screenHost, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(screenHost, 0, 692, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private svrs.RentalDashboardPanel dashboard;
    private svrs.StaffLoginPanel login;
    private javax.swing.JPanel screenHost;
    // End of variables declaration//GEN-END:variables
}
