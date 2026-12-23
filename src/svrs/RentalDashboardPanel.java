package svrs;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Main Dashboard (JPanel form designed in NetBeans).
 * Contains the Vehicle fleet JTable, the Rental history JTable, the
 * JTextFields for customer/rental details, and the Calculate, Book and
 * Return buttons. Button clicks are forwarded to RentalGUI (the controller).
 */
public final class RentalDashboardPanel extends javax.swing.JPanel {
    private static final long serialVersionUID = 1L;
    // Colours used for normal messages, muted text and error messages
    private static final Color TEAL = new Color(0, 105, 99);
    private static final Color MUTED = new Color(77, 96, 113);
    private static final Color ERROR = new Color(154, 39, 43);
    private RentalGUI controller;   // the main window that handles the button actions

    public RentalDashboardPanel() {
        initComponents();   // builds all controls (NetBeans generated code)
        // Accessibility: link each label to its text field and name the controls
        nameLabel.setLabelFor(customerName);
        ageLabel.setLabelFor(age);
        contactLabel.setLabelFor(contact);
        daysLabel.setLabelFor(days);
        returnLabel.setLabelFor(returnID);
        customerName.getAccessibleContext().setAccessibleName("Customer name");
        age.getAccessibleContext().setAccessibleName("Customer age");
        contact.getAccessibleContext().setAccessibleName("Contact number");
        days.getAccessibleContext().setAccessibleName("Rental days");
        returnID.getAccessibleContext().setAccessibleName("Rental ID");
        category.getAccessibleContext().setAccessibleName("Filter by category");
        message.getAccessibleContext().setAccessibleName("Operation status");
        // Table styling: money column and status column get special renderers
        configureTable(fleet, "Vehicle fleet", 3, 4);
        configureTable(rentals, "Rental history", 4, 5);
        fleet.getColumnModel().getColumn(1).setPreferredWidth(183);
        rentals.getColumnModel().getColumn(1).setPreferredWidth(159);
        fleet.setAutoCreateRowSorter(true);   // click a column header to sort the fleet
    }

    // Connects this panel to the RentalGUI controller
    void bind(RentalGUI controller) {
        this.controller = controller;
    }

    // ---- Small getters/setters so RentalGUI can read the form and update labels ----
    JTable fleetTable() { return fleet; }
    JTable historyTable() { return rentals; }
    JTextField ageField() { return age; }
    JTextField daysField() { return days; }
    String customerName() { return customerName.getText(); }
    String contactNumber() { return contact.getText(); }
    String returnID() { return returnID.getText(); }
    String categoryFilter() { return String.valueOf(category.getSelectedItem()); }
    boolean availableOnly() { return availableOnly.isSelected(); }
    void setReturnID(String value) { returnID.setText(value); }
    void setFleetSummary(String value) { fleetSummary.setText(value); }
    void setRentalSummary(String value) { rentalSummary.setText(value); }
    void setSelection(String value) { selection.setText(value); }
    void setQuote(String value) { quote.setText(value); }

    // Shows a message in the status bar: red for errors, teal for success
    void showStatus(String text, boolean error) {
        message.setForeground(error ? ERROR : TEAL);
        message.setText(text);
    }

    // Clears all text fields and table selections (used on sign out)
    void resetFields() {
        customerName.setText("");
        age.setText("");
        contact.setText("");
        days.setText("");
        returnID.setText("");
        fleet.clearSelection();
        rentals.clearSelection();
    }

    // The table models hold the rows; RentalGUI refills them after each booking/return
    DefaultTableModel fleetModel() {
        return (DefaultTableModel) fleet.getModel();
    }

    DefaultTableModel historyModel() {
        return (DefaultTableModel) rentals.getModel();
    }

    // Styles a JTable: font, single-row selection, and custom cell renderers
    private static void configureTable(JTable table, String name, int moneyColumn, int statusColumn) {
        table.getAccessibleContext().setAccessibleName(name);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(211, 240, 234));
        table.setSelectionForeground(new Color(22, 36, 53));
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(213, 225, 233));
        // Money column: right-aligned and shown as "AED 120.00" (anonymous inner class + @Override)
        table.getColumnModel().getColumn(moneyColumn).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setText(value instanceof Number ? RentalGUI.money(((Number) value).doubleValue()) : "");
                if (!focused) {
                    setBorder(new EmptyBorder(0, 0, 0, 8));
                }
                return this;
            }
        });
        // Status column: "Available"/"Active" in teal, "Booked"/"Returned" in grey
        table.getColumnModel().getColumn(statusColumn).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setForeground("Available".equals(value) || "Active".equals(value) ? TEAL : MUTED);
                return this;
            }
        });
    }

    @SuppressWarnings({"rawtypes", "serial", "unchecked"})
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        dashboardBanner = new javax.swing.JPanel();
        brandLabel = new javax.swing.JLabel();
        dashboardHeading = new javax.swing.JLabel();
        signOut = new javax.swing.JButton();
        fleetPanel = new javax.swing.JPanel();
        fleetHeading = new javax.swing.JLabel();
        fleetSummary = new javax.swing.JLabel();
        category = new javax.swing.JComboBox<>();
        availableOnly = new javax.swing.JCheckBox();
        fleetScroll = new javax.swing.JScrollPane();
        fleet = new javax.swing.JTable();
        historyPanel = new javax.swing.JPanel();
        historyHeading = new javax.swing.JLabel();
        rentalSummary = new javax.swing.JLabel();
        historyScroll = new javax.swing.JScrollPane();
        rentals = new javax.swing.JTable();
        bookingPanel = new javax.swing.JPanel();
        bookingHeading = new javax.swing.JLabel();
        selection = new javax.swing.JLabel();
        quote = new javax.swing.JLabel();
        calculate = new javax.swing.JButton();
        book = new javax.swing.JButton();
        nameLabel = new javax.swing.JLabel();
        customerName = new javax.swing.JTextField();
        ageLabel = new javax.swing.JLabel();
        age = new javax.swing.JTextField();
        contactLabel = new javax.swing.JLabel();
        contact = new javax.swing.JTextField();
        daysLabel = new javax.swing.JLabel();
        days = new javax.swing.JTextField();
        returnPanel = new javax.swing.JPanel();
        returnHeading = new javax.swing.JLabel();
        returnHint = new javax.swing.JLabel();
        returnLabel = new javax.swing.JLabel();
        returnID = new javax.swing.JTextField();
        complete = new javax.swing.JButton();
        message = new javax.swing.JLabel();

        setBackground(new java.awt.Color(239, 244, 248));

        dashboardBanner.setBackground(new java.awt.Color(22, 36, 53));

        brandLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        brandLabel.setForeground(new java.awt.Color(154, 221, 209));
        brandLabel.setText("SMART VEHICLE RENTAL SYSTEM STAFF DASHBOARD");

        dashboardHeading.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        dashboardHeading.setForeground(new java.awt.Color(255, 255, 255));
        dashboardHeading.setText("Rental dashboard");

        signOut.setBackground(new java.awt.Color(239, 244, 248));
        signOut.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        signOut.setForeground(new java.awt.Color(22, 36, 53));
        signOut.setText("Sign out");
        signOut.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                signOutActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout dashboardBannerLayout = new javax.swing.GroupLayout(dashboardBanner);
        dashboardBanner.setLayout(dashboardBannerLayout);
        dashboardBannerLayout.setHorizontalGroup(
            dashboardBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardBannerLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(dashboardBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(brandLabel)
                    .addComponent(dashboardHeading))
                .addGap(0, 704, Short.MAX_VALUE)
                .addComponent(signOut, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22))
        );
        dashboardBannerLayout.setVerticalGroup(
            dashboardBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardBannerLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(dashboardBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboardBannerLayout.createSequentialGroup()
                        .addComponent(brandLabel)
                        .addGap(3, 3, 3)
                        .addComponent(dashboardHeading))
                    .addGroup(dashboardBannerLayout.createSequentialGroup()
                        .addGap(9, 9, 9)
                        .addComponent(signOut, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );

        fleetPanel.setBackground(new java.awt.Color(255, 255, 255));

        fleetHeading.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        fleetHeading.setForeground(new java.awt.Color(22, 36, 53));
        fleetHeading.setText("Vehicle fleet");

        fleetSummary.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        fleetSummary.setForeground(new java.awt.Color(77, 96, 113));
        fleetSummary.setText("0 of 0 available");

        category.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All categories", "Economy", "Luxury" }));
        category.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                filterActionPerformed(evt);
            }
        });

        availableOnly.setText("Available only");
        availableOnly.setOpaque(false);
        availableOnly.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                filterActionPerformed(evt);
            }
        });

        fleet.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Vehicle ID", "Model", "Category", "Base / day", "Availability"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        fleet.setFillsViewportHeight(true);
        fleet.setRowHeight(26);
        fleetScroll.setViewportView(fleet);

        javax.swing.GroupLayout fleetPanelLayout = new javax.swing.GroupLayout(fleetPanel);
        fleetPanel.setLayout(fleetPanelLayout);
        fleetPanelLayout.setHorizontalGroup(
            fleetPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fleetPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(fleetPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(fleetPanelLayout.createSequentialGroup()
                        .addGroup(fleetPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(fleetHeading)
                            .addComponent(fleetSummary))
                        .addGap(0, 8, Short.MAX_VALUE)
                        .addComponent(category, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(availableOnly))
                    .addComponent(fleetScroll, 340, 670, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        fleetPanelLayout.setVerticalGroup(
            fleetPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fleetPanelLayout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(fleetPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(fleetPanelLayout.createSequentialGroup()
                        .addComponent(fleetHeading)
                        .addGap(1, 1, 1)
                        .addComponent(fleetSummary))
                    .addGroup(fleetPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(category, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(availableOnly)))
                .addGap(8, 8, 8)
                .addComponent(fleetScroll, 95, 300, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        historyPanel.setBackground(new java.awt.Color(255, 255, 255));

        historyHeading.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        historyHeading.setForeground(new java.awt.Color(22, 36, 53));
        historyHeading.setText("Rental history");

        rentalSummary.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        rentalSummary.setForeground(new java.awt.Color(77, 96, 113));
        rentalSummary.setText("0 active  /  0 returned");

        rentals.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Rental ID", "Customer", "Vehicle", "Days", "Charge", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Double.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        rentals.setFillsViewportHeight(true);
        rentals.setRowHeight(26);
        historyScroll.setViewportView(rentals);

        javax.swing.GroupLayout historyPanelLayout = new javax.swing.GroupLayout(historyPanel);
        historyPanel.setLayout(historyPanelLayout);
        historyPanelLayout.setHorizontalGroup(
            historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyPanelLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(historyScroll)
                    .addGroup(historyPanelLayout.createSequentialGroup()
                        .addGroup(historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(historyHeading)
                            .addComponent(rentalSummary))
                        .addGap(0, 601, Short.MAX_VALUE)))
                .addContainerGap())
        );
        historyPanelLayout.setVerticalGroup(
            historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyPanelLayout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(historyHeading)
                .addGap(1, 1, 1)
                .addComponent(rentalSummary)
                .addGap(8, 8, 8)
                .addComponent(historyScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addContainerGap())
        );

        bookingPanel.setBackground(new java.awt.Color(255, 255, 255));

        bookingHeading.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        bookingHeading.setForeground(new java.awt.Color(22, 36, 53));
        bookingHeading.setText("New booking");

        selection.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        selection.setForeground(new java.awt.Color(77, 96, 113));
        selection.setText("Select a vehicle in the fleet.");

        quote.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        quote.setText("No quote calculated");

        calculate.setBackground(new java.awt.Color(239, 244, 248));
        calculate.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        calculate.setForeground(new java.awt.Color(22, 36, 53));
        calculate.setText("Calculate charge");
        calculate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                calculateActionPerformed(evt);
            }
        });

        book.setBackground(new java.awt.Color(211, 240, 234));
        book.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        book.setForeground(new java.awt.Color(0, 255, 102));
        book.setText("Book vehicle");
        book.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bookActionPerformed(evt);
            }
        });

        nameLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        nameLabel.setForeground(new java.awt.Color(22, 36, 53));
        nameLabel.setText("Full name");

        ageLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        ageLabel.setForeground(new java.awt.Color(22, 36, 53));
        ageLabel.setText("Age (21-75)");

        contactLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        contactLabel.setForeground(new java.awt.Color(22, 36, 53));
        contactLabel.setText("Contact (10 digits)");

        daysLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        daysLabel.setForeground(new java.awt.Color(22, 36, 53));
        daysLabel.setText("Days (1-30)");

        javax.swing.GroupLayout bookingPanelLayout = new javax.swing.GroupLayout(bookingPanel);
        bookingPanel.setLayout(bookingPanelLayout);
        bookingPanelLayout.setHorizontalGroup(
            bookingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(bookingPanelLayout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(bookingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(bookingHeading)
                    .addComponent(selection, 0, 260, Short.MAX_VALUE)
                    .addGroup(bookingPanelLayout.createSequentialGroup()
                        .addGroup(bookingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nameLabel)
                            .addComponent(ageLabel)
                            .addComponent(contactLabel)
                            .addComponent(daysLabel))
                        .addGap(9, 9, 9)
                        .addGroup(bookingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(customerName, 95, 172, Short.MAX_VALUE)
                            .addComponent(age, 95, 172, Short.MAX_VALUE)
                            .addComponent(contact, 95, 172, Short.MAX_VALUE)
                            .addComponent(days, 95, 172, Short.MAX_VALUE)))
                    .addComponent(quote, 0, 220, Short.MAX_VALUE)
                    .addGroup(bookingPanelLayout.createSequentialGroup()
                        .addComponent(calculate, 132, 158, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(book, 116, 152, Short.MAX_VALUE)))
                .addGap(13, 13, 13))
        );
        bookingPanelLayout.setVerticalGroup(
            bookingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(bookingPanelLayout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(bookingHeading)
                .addGap(1, 1, 1)
                .addComponent(selection)
                .addGap(11, 11, 11)
                .addGroup(bookingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nameLabel)
                    .addComponent(customerName, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(bookingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ageLabel)
                    .addComponent(age, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(bookingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(contactLabel)
                    .addComponent(contact, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(bookingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(daysLabel)
                    .addComponent(days, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(quote)
                .addGap(9, 9, 9)
                .addGroup(bookingPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(calculate, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(book, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13))
        );

        returnPanel.setBackground(new java.awt.Color(255, 255, 255));

        returnHeading.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        returnHeading.setForeground(new java.awt.Color(22, 36, 53));
        returnHeading.setText("Return vehicle");

        returnHint.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        returnHint.setForeground(new java.awt.Color(77, 96, 113));
        returnHint.setText("Select a rental from history or enter its ID.");

        returnLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        returnLabel.setForeground(new java.awt.Color(22, 36, 53));
        returnLabel.setText("Rental ID");

        complete.setBackground(new java.awt.Color(211, 240, 234));
        complete.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        complete.setForeground(new java.awt.Color(0, 255, 51));
        complete.setText("Complete return");
        complete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                returnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout returnPanelLayout = new javax.swing.GroupLayout(returnPanel);
        returnPanel.setLayout(returnPanelLayout);
        returnPanelLayout.setHorizontalGroup(
            returnPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(returnPanelLayout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(returnPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(returnHeading)
                    .addComponent(returnHint)
                    .addGroup(returnPanelLayout.createSequentialGroup()
                        .addComponent(returnLabel)
                        .addGap(10, 10, 10)
                        .addComponent(returnID, 110, 200, Short.MAX_VALUE))
                    .addGroup(returnPanelLayout.createSequentialGroup()
                        .addGap(0, 173, Short.MAX_VALUE)
                        .addComponent(complete, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(13, 13, 13))
        );
        returnPanelLayout.setVerticalGroup(
            returnPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(returnPanelLayout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(returnHeading)
                .addGap(1, 1, 1)
                .addComponent(returnHint)
                .addGap(10, 10, 10)
                .addGroup(returnPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(returnLabel)
                    .addComponent(returnID, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(complete, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13))
        );

        message.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        message.setForeground(new java.awt.Color(0, 105, 99));
        message.setText("Select a fleet vehicle to start a booking.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(dashboardBanner, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(fleetPanel, 460, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(historyPanel, 460, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(13, 13, 13)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(bookingPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(returnPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(message, 0, 830, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(dashboardBanner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(fleetPanel, 156, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(historyPanel, 143, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(bookingPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(returnPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 76, Short.MAX_VALUE)))
                .addGap(11, 11, 11)
                .addComponent(message, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(11, 11, 11))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void signOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signOutActionPerformed
        // ActionListener: "Sign out" button -> back to the login screen
        if (controller != null) {
            controller.showLogin();
        }
    }//GEN-LAST:event_signOutActionPerformed

    private void filterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_filterActionPerformed
        // ActionListener: category menu / "Available only" box -> reload the fleet table
        if (controller != null) {
            controller.refreshFleet();
        }
    }//GEN-LAST:event_filterActionPerformed

    private void calculateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_calculateActionPerformed
        // ActionListener: "Calculate charge" button -> RentalGUI.calculateQuote()
        if (controller != null) {
            controller.calculateQuote();
        }
    }//GEN-LAST:event_calculateActionPerformed

    private void bookActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bookActionPerformed
        // ActionListener: "Book vehicle" button -> RentalGUI.bookVehicle()
        if (controller != null) {
            controller.bookVehicle();
        }
    }//GEN-LAST:event_bookActionPerformed

    private void returnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_returnActionPerformed
        // ActionListener: "Complete return" button -> RentalGUI.completeReturn()
        if (controller != null) {
            controller.completeReturn();
        }
    }//GEN-LAST:event_returnActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField age;
    private javax.swing.JLabel ageLabel;
    private javax.swing.JCheckBox availableOnly;
    private javax.swing.JButton book;
    private javax.swing.JLabel bookingHeading;
    private javax.swing.JPanel bookingPanel;
    private javax.swing.JLabel brandLabel;
    private javax.swing.JButton calculate;
    private javax.swing.JComboBox<String> category;
    private javax.swing.JButton complete;
    private javax.swing.JTextField contact;
    private javax.swing.JLabel contactLabel;
    private javax.swing.JTextField customerName;
    private javax.swing.JPanel dashboardBanner;
    private javax.swing.JLabel dashboardHeading;
    private javax.swing.JTextField days;
    private javax.swing.JLabel daysLabel;
    private javax.swing.JTable fleet;
    private javax.swing.JLabel fleetHeading;
    private javax.swing.JPanel fleetPanel;
    private javax.swing.JScrollPane fleetScroll;
    private javax.swing.JLabel fleetSummary;
    private javax.swing.JLabel historyHeading;
    private javax.swing.JPanel historyPanel;
    private javax.swing.JScrollPane historyScroll;
    private javax.swing.JLabel message;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JLabel quote;
    private javax.swing.JLabel rentalSummary;
    private javax.swing.JTable rentals;
    private javax.swing.JLabel returnHeading;
    private javax.swing.JLabel returnHint;
    private javax.swing.JTextField returnID;
    private javax.swing.JLabel returnLabel;
    private javax.swing.JPanel returnPanel;
    private javax.swing.JLabel selection;
    private javax.swing.JButton signOut;
    // End of variables declaration//GEN-END:variables
}
