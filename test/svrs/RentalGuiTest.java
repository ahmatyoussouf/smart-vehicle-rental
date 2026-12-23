package svrs;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.accessibility.Accessible;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Exercises the real Swing listeners and optionally captures the rendered application. */
public final class RentalGuiTest {
    private static int checks;

    private RentalGuiTest() {
    }

    public static void main(String[] args) throws Exception {
        Path evidence = args.length == 0 ? null : Paths.get(args[0]);
        if (evidence != null) {
            Files.createDirectories(evidence);
        }
        SwingUtilities.invokeAndWait(() -> exerciseApp(evidence));
        System.out.println("PASS: " + checks + " Swing workflow checks");
    }

    private static void exerciseApp(Path evidence) {
        RentalGUI window = new RentalGUI(RentalManager.withDemoFleet());
        try {
            window.setVisible(true);
            Container root = window.getContentPane();
            capture(window, evidence, "01-staff-login");
            enter(root, "Staff username", "staff");
            enter(root, "Staff password", "incorrect");
            click(root, "Sign in");
            check(find(root, JLabel.class, "Username or password is incorrect.").isShowing(),
                    "Invalid credentials stay on login");
            enter(root, "Staff password", "SVRS2026");
            click(root, "Sign in");
            JTable fleet = find(root, JTable.class, "Vehicle fleet");
            JTable history = find(root, JTable.class, "Rental history");
            check(fleet.isShowing() && fleet.getRowCount() == 6, "Successful sign-in shows the fleet");

            JComboBox<?> category = find(root, JComboBox.class, "Filter by category");
            category.setSelectedItem("Luxury");
            check(fleet.getRowCount() == 3, "Category filter shows luxury rows");
            category.setSelectedItem("All categories");
            click(root, "Calculate charge");
            status(root, "Select a vehicle");

            fleet.getRowSorter().toggleSortOrder(3);
            fleet.getRowSorter().toggleSortOrder(3);
            check("L-201".equals(fleet.getValueAt(0, 0)), "Daily rates sort numerically");
            select(fleet, "E-101");
            enter(root, "Rental days", "three");
            click(root, "Calculate charge");
            status(root, "must be a whole number");
            enter(root, "Rental days", "3");
            click(root, "Calculate charge");
            check(find(root, JLabel.class, "AED 324.00 for 3 days").isShowing(), "Economy price preview");
            check(history.getRowCount() == 0, "Quote leaves history empty");

            enter(root, "Customer name", "Maya Demo");
            enter(root, "Customer age", "20");
            enter(root, "Contact number", "0500000001");
            click(root, "Book vehicle");
            status(root, "must be 21 to 75");
            check(history.getRowCount() == 0, "Invalid customer leaves history clean");
            enter(root, "Customer age", "28");
            enter(root, "Contact number", "050000000X");
            click(root, "Book vehicle");
            status(root, "must contain 10 digits");
            enter(root, "Contact number", "0500000001");
            click(root, "Calculate charge");
            capture(window, evidence, "02-economy-quote");
            click(root, "Book vehicle");
            status(root, "Booked R0001");
            check(history.getRowCount() == 1 && "Active".equals(history.getValueAt(0, 5)),
                    "Booking creates active history row");
            check("Booked".equals(fleet.getValueAt(rowFor(fleet, "E-101"), 4)), "Fleet row refreshes");
            capture(window, evidence, "03-active-booking");

            select(fleet, "E-101");
            click(root, "Book vehicle");
            status(root, "already booked");
            click(root, "Available only");
            check(fleet.getRowCount() == 5, "Availability filter hides the booked vehicle");
            click(root, "Available only");
            select(history, "R0001");
            check("R0001".equals(find(root, JTextField.class, "Rental ID").getText()),
                    "History selection fills the return field");
            click(root, "Complete return");
            status(root, "Returned R0001");
            check("Returned".equals(history.getValueAt(0, 5)), "History row refreshes after return");
            check("Available".equals(fleet.getValueAt(rowFor(fleet, "E-101"), 4)),
                    "Returned vehicle appears available");
            capture(window, evidence, "04-return-complete");
            click(root, "Complete return");
            status(root, "already been returned");

            select(fleet, "L-201");
            enter(root, "Rental days", "2");
            click(root, "Calculate charge");
            check(find(root, JLabel.class, "AED 830.00 for 2 days").isShowing(), "Luxury price preview");
            click(root, "Sign out");
            check(find(root, JTextField.class, "Staff username").isShowing(), "Sign-out restores login");
            check(find(root, JTextField.class, "Customer name").getText().isEmpty(),
                    "Sign-out clears the customer form");
        } finally {
            window.dispose();
        }
    }

    private static void capture(RentalGUI window, Path evidence, String name) {
        if (evidence == null) {
            return;
        }
        JComponent content = (JComponent) window.getContentPane();
        window.validate();
        BufferedImage image = new BufferedImage(content.getWidth(), content.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            content.printAll(graphics);
            ImageIO.write(image, "png", evidence.resolve(name + ".png").toFile());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save " + name, exception);
        } finally {
            graphics.dispose();
        }
    }

    private static void status(Container root, String text) {
        String status = find(root, JLabel.class, "Operation status").getText();
        check(status.contains(text), "Status contains '" + text + "' (received '" + status + "')");
    }

    private static void click(Container root, String name) {
        find(root, AbstractButton.class, name).doClick(0);
    }

    private static void enter(Container root, String name, String text) {
        find(root, JTextField.class, name).setText(text);
    }

    private static void select(JTable table, String id) {
        int row = rowFor(table, id);
        table.setRowSelectionInterval(row, row);
    }

    private static int rowFor(JTable table, String id) {
        for (int row = 0; row < table.getRowCount(); row++) {
            if (id.equals(table.getValueAt(row, 0))) {
                return row;
            }
        }
        throw new AssertionError("Table row missing for " + id);
    }

    private static <T extends Component> T find(Container root, Class<T> type, String name) {
        T component = findChild(root, type, name);
        if (component == null) {
            throw new AssertionError("Component missing: " + name);
        }
        return component;
    }

    private static <T extends Component> T findChild(Container root, Class<T> type, String name) {
        for (Component component : root.getComponents()) {
            if (type.isInstance(component) && component instanceof Accessible
                    && name.equals(((Accessible) component).getAccessibleContext().getAccessibleName())) {
                return type.cast(component);
            }
            if (component instanceof Container) {
                T child = findChild((Container) component, type, name);
                if (child != null) {
                    return child;
                }
            }
        }
        return null;
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
        checks++;
    }
}
