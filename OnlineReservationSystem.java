import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class OnlineReservationSystem extends JFrame {
    private static final String DATA_FILE = "reservations.txt";
    private final Font headingFont = new Font("Serif", Font.BOLD, 26);
    private final Font contentFont = new Font("SansSerif", Font.PLAIN, 14);
    private final Map<String, String> trainMap = new LinkedHashMap<>();

    private CardLayout cardLayout;
    private JPanel cards;

    private JTextField loginUserField;
    private JPasswordField loginPasswordField;

    private JTextField passengerNameField;
    private JTextField ageField;
    private JComboBox<String> trainNumberCombo;
    private JTextField trainNameField;
    private JComboBox<String> classCombo;
    private JTextField dateField;
    private JTextField fromField;
    private JTextField toField;
    private JTextField emailField;
    private JTextField mobileField;
    private JLabel pnrLabel;

    private JTextField cancelPnrField;
    private JTextArea cancelDetailsArea;

    private boolean nightMode = false;
    private JToggleButton themeToggleButton;
    private Color dayBackground = Color.WHITE;
    private Color dayPanel = Color.WHITE;
    private Color dayAccent = new Color(22, 125, 210);
    private Color dayAccentSoft = new Color(78, 153, 223);
    private Color dayText = new Color(24, 44, 76);
    private Color daySecondary = new Color(102, 118, 137);
    private Color dayField = new Color(245, 248, 255);

    private Color nightBackground = new Color(18, 24, 38);
    private Color nightPanel = new Color(28, 35, 56);
    private Color nightAccent = new Color(96, 163, 255);
    private Color nightAccentSoft = new Color(72, 115, 212);
    private Color nightText = Color.WHITE;
    private Color nightSecondary = new Color(165, 180, 210);
    private Color nightField = new Color(38, 46, 68);

    public OnlineReservationSystem() {
        setTitle("Online Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 620);
        setLocationRelativeTo(null);
        setResizable(false);

        initializeTrains();
        buildUI();
    }

    private void initializeTrains() {
        trainMap.put("101", "Garden Express");
        trainMap.put("102", "Coastal Chariot");
        trainMap.put("103", "Sunrise Superfast");
        trainMap.put("104", "Valley Vista");
        trainMap.put("105", "Mountain Mail");
    }

    private Color getBackgroundColor() {
        return nightMode ? nightBackground : dayBackground;
    }

    private Color getPanelColor() {
        return nightMode ? nightPanel : dayPanel;
    }

    private Color getAccentColor() {
        return nightMode ? nightAccent : dayAccent;
    }

    private Color getAccentSoftColor() {
        return nightMode ? nightAccentSoft : dayAccentSoft;
    }

    private Color getTextColor() {
        return nightMode ? nightText : dayText;
    }

    private Color getSecondaryTextColor() {
        return nightMode ? nightSecondary : daySecondary;
    }

    private Color getFieldColor() {
        return nightMode ? nightField : dayField;
    }

    private void applyTheme(Component component) {
        if (component instanceof JPanel) {
            JPanel panel = (JPanel) component;
            panel.setBackground(getPanelColor());
        } else if (component instanceof JTabbedPane) {
            JTabbedPane tabbedPane = (JTabbedPane) component;
            tabbedPane.setBackground(getPanelColor());
            tabbedPane.setForeground(getTextColor());
        } else if (component instanceof JLabel) {
            JLabel label = (JLabel) component;
            label.setForeground(getTextColor());
        } else if (component instanceof JTextField) {
            JTextField textField = (JTextField) component;
            textField.setBackground(getFieldColor());
            textField.setForeground(getTextColor());
            textField.setCaretColor(getTextColor());
        } else if (component instanceof JPasswordField) {
            JPasswordField passField = (JPasswordField) component;
            passField.setBackground(getFieldColor());
            passField.setForeground(getTextColor());
            passField.setCaretColor(getTextColor());
        } else if (component instanceof JTextArea) {
            JTextArea textArea = (JTextArea) component;
            textArea.setBackground(getFieldColor());
            textArea.setForeground(getTextColor());
            textArea.setCaretColor(getTextColor());
        } else if (component instanceof JComboBox) {
            JComboBox<?> comboBox = (JComboBox<?>) component;
            comboBox.setBackground(getFieldColor());
            comboBox.setForeground(getTextColor());
        } else if (component instanceof JToggleButton) {
            JToggleButton toggle = (JToggleButton) component;
            toggle.setBackground(getAccentSoftColor());
            toggle.setForeground(Color.WHITE);
            toggle.setText(nightMode ? "☀ Light" : "☾ Night");
        } else if (component instanceof JButton) {
            JButton button = (JButton) component;
            button.setBackground(getAccentColor());
            button.setForeground(Color.WHITE);
        } else if (component instanceof JScrollPane) {
            JScrollPane scrollPane = (JScrollPane) component;
            scrollPane.getViewport().setBackground(getPanelColor());
            scrollPane.setBackground(getPanelColor());
        }

        if (component instanceof Container) {
            Container container = (Container) component;
            for (Component child : container.getComponents()) {
                applyTheme(child);
            }
        }
    }

    private void toggleNightMode(boolean enabled) {
        nightMode = enabled;
        if (themeToggleButton != null) {
            themeToggleButton.setText(nightMode ? "☀ Light" : "☾ Night");
        }
        applyTheme(cards);
    }

    private void buildUI() {
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.add(buildLoginPanel(), "Login");
        cards.add(buildMainPanel(), "Main");

        add(cards);
        applyTheme(cards);
        cardLayout.show(cards, "Login");
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(getBackgroundColor());
        panel.setBorder(new EmptyBorder(40, 60, 40, 60));

        JLabel title = new JLabel("Welcome to OASIS Reservation", SwingConstants.CENTER);
        title.setFont(headingFont);
        title.setForeground(getTextColor());
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;

        JLabel userLabel = new JLabel("Login ID:");
        userLabel.setFont(contentFont);
        form.add(userLabel, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        loginUserField = new JTextField(18);
        loginUserField.setFont(contentFont);
        loginUserField.setPreferredSize(new Dimension(240, 28));
        form.add(loginUserField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(contentFont);
        form.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        loginPasswordField = new JPasswordField(18);
        loginPasswordField.setFont(contentFont);
        loginPasswordField.setPreferredSize(new Dimension(240, 28));
        form.add(loginPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton loginButton = new JButton("Sign In");
        loginButton.setFont(contentFont);
        loginButton.setBackground(getAccentColor());
        loginButton.setForeground(Color.WHITE);
        loginButton.setPreferredSize(new Dimension(160, 36));
        loginButton.addActionListener(this::handleLogin);
        form.add(loginButton, gbc);

        panel.add(form, BorderLayout.CENTER);

        JLabel hint = new JLabel("Use login id: admin   password: admin123", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.ITALIC, 12));
        hint.setForeground(getSecondaryTextColor());
        panel.add(hint, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildMainPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(getBackgroundColor());

        JLabel title = new JLabel("OASIS Reservation Dashboard", SwingConstants.LEFT);
        title.setFont(headingFont);
        title.setForeground(getTextColor());

        themeToggleButton = new JToggleButton("☾ Night");
        themeToggleButton.setFont(contentFont);
        themeToggleButton.setBackground(getAccentSoftColor());
        themeToggleButton.setForeground(Color.WHITE);
        themeToggleButton.setFocusPainted(false);
        themeToggleButton.setPreferredSize(new Dimension(110, 32));
        themeToggleButton.addActionListener(e -> toggleNightMode(themeToggleButton.isSelected()));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(16, 20, 16, 20));
        topBar.add(title, BorderLayout.WEST);
        topBar.add(themeToggleButton, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(contentFont);
        tabs.setBackground(getPanelColor());
        tabs.addTab("Reservation", buildReservationPanel());
        tabs.addTab("Cancellation", buildCancellationPanel());

        panel.add(tabs, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(contentFont);
        logoutButton.setBackground(new Color(217, 83, 79));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setPreferredSize(new Dimension(100, 36));
        logoutButton.addActionListener(e -> cardLayout.show(cards, "Login"));
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logoutPanel.setOpaque(false);
        logoutPanel.add(logoutButton);
        panel.add(logoutPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildReservationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
        panel.setBackground(getBackgroundColor());

        JLabel sectionTitle = new JLabel("Book Your Ticket", SwingConstants.LEFT);
        sectionTitle.setFont(new Font("Serif", Font.BOLD, 22));
        sectionTitle.setForeground(new Color(40, 64, 75));
        sectionTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(sectionTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.2;

        int row = 0;
        addLabelAndComponent(form, gbc, row++, "Passenger Name:", passengerNameField = new JTextField(18));
        addLabelAndComponent(form, gbc, row++, "Age:", ageField = new JTextField(18));

        trainNumberCombo = new JComboBox<>(trainMap.keySet().toArray(new String[0]));
        trainNumberCombo.setFont(contentFont);
        trainNumberCombo.addActionListener(e -> updateTrainName());
        addLabelAndComponent(form, gbc, row++, "Train Number:", trainNumberCombo);

        trainNameField = new JTextField(18);
        trainNameField.setFont(contentFont);
        trainNameField.setEditable(false);
        trainNameField.setBackground(getFieldColor());
        addLabelAndComponent(form, gbc, row++, "Train Name:", trainNameField);

        classCombo = new JComboBox<>(new String[]{"Economy", "Business", "AC Coach", "Sleeper"});
        classCombo.setFont(contentFont);
        classCombo.setBackground(getFieldColor());
        addLabelAndComponent(form, gbc, row++, "Class Type:", classCombo);

        addLabelAndComponent(form, gbc, row++, "Date of Journey:", dateField = new JTextField(18));
        addLabelAndComponent(form, gbc, row++, "From:", fromField = new JTextField(18));
        addLabelAndComponent(form, gbc, row++, "To:", toField = new JTextField(18));
        addLabelAndComponent(form, gbc, row++, "Email:", emailField = new JTextField(18));
        addLabelAndComponent(form, gbc, row++, "Mobile:", mobileField = new JTextField(18));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        JButton bookButton = new JButton("Confirm Booking");
        bookButton.setFont(contentFont);
        bookButton.setBackground(new Color(34, 120, 161));
        bookButton.setForeground(Color.WHITE);
        bookButton.setPreferredSize(new Dimension(220, 38));
        bookButton.addActionListener(this::handleInsert);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonRow.setOpaque(false);
        buttonRow.add(bookButton);
        gbc.insets = new Insets(18, 10, 10, 10);
        form.add(buttonRow, gbc);

        JPanel scrollWrapper = new JPanel(new BorderLayout());
        scrollWrapper.setOpaque(false);
        scrollWrapper.add(form, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(scrollWrapper,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setPreferredSize(new Dimension(740, 420));

        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.setOpaque(false);
        GridBagConstraints gbcBottom = new GridBagConstraints();
        gbcBottom.insets = new Insets(6, 6, 6, 6);
        gbcBottom.gridx = 0;
        gbcBottom.gridy = 0;
        gbcBottom.fill = GridBagConstraints.HORIZONTAL;

        pnrLabel = new JLabel("PNR will appear here after booking", SwingConstants.CENTER);
        pnrLabel.setFont(new Font("SansSerif", Font.ITALIC, 14));
        pnrLabel.setForeground(new Color(67, 81, 93));
        bottomPanel.add(pnrLabel, gbcBottom);

        gbcBottom.gridy = 1;
        JLabel help = new JLabel("Fill all required details, then click Confirm Booking.", SwingConstants.CENTER);
        help.setFont(new Font("SansSerif", Font.PLAIN, 13));
        help.setForeground(new Color(77, 93, 100));
        bottomPanel.add(help, gbcBottom);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        updateTrainName();
        return panel;
    }

    private JPanel buildCancellationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
        panel.setBackground(getBackgroundColor());

        JLabel sectionTitle = new JLabel("Cancel Your Ticket", SwingConstants.LEFT);
        sectionTitle.setFont(new Font("Serif", Font.BOLD, 22));
        sectionTitle.setForeground(getTextColor());
        sectionTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(sectionTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addLabelAndComponent(form, gbc, 0, "Enter PNR:", cancelPnrField = new JTextField(18));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton fetchButton = new JButton("Fetch Details");
        fetchButton.setFont(contentFont);
        fetchButton.setBackground(getAccentColor());
        fetchButton.setForeground(Color.WHITE);
        fetchButton.setPreferredSize(new Dimension(160, 36));
        fetchButton.addActionListener(this::handleFetchCancellation);
        form.add(fetchButton, gbc);

        cancelDetailsArea = new JTextArea(10, 40);
        cancelDetailsArea.setFont(contentFont);
        cancelDetailsArea.setEditable(false);
        cancelDetailsArea.setLineWrap(true);
        cancelDetailsArea.setWrapStyleWord(true);
        cancelDetailsArea.setBackground(getFieldColor());
        cancelDetailsArea.setForeground(getTextColor());
        JScrollPane scrollPane = new JScrollPane(cancelDetailsArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(getAccentColor()), "Reservation Details"));

        panel.add(form, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actionPanel.setOpaque(false);
        JButton cancelButton = new JButton("Confirm Cancellation");
        cancelButton.setFont(contentFont);
        cancelButton.setBackground(new Color(199, 44, 72));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setPreferredSize(new Dimension(200, 38));
        cancelButton.addActionListener(this::handleCancelTicket);
        actionPanel.add(cancelButton);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void addLabelAndComponent(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel label = new JLabel(labelText);
        label.setFont(contentFont);
        label.setForeground(new Color(44, 62, 80));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        component.setFont(contentFont);
        if (component instanceof JTextField) {
            ((JTextField) component).setPreferredSize(new Dimension(260, 28));
        }
        panel.add(component, gbc);
    }

    private void updateTrainName() {
        String number = (String) trainNumberCombo.getSelectedItem();
        trainNameField.setText(trainMap.getOrDefault(number, ""));
    }

    private void handleLogin(ActionEvent e) {
        String user = loginUserField.getText().trim();
        String pass = new String(loginPasswordField.getPassword()).trim();

        if (user.equals("admin") && pass.equals("admin123")) {
            cardLayout.show(cards, "Main");
            clearLoginFields();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid login ID or password.", "Login Failed", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearLoginFields() {
        loginUserField.setText("");
        loginPasswordField.setText("");
    }

    private void handleInsert(ActionEvent e) {
        String name = passengerNameField.getText().trim();
        String age = ageField.getText().trim();
        String trainNumber = (String) trainNumberCombo.getSelectedItem();
        String trainName = trainNameField.getText().trim();
        String classType = (String) classCombo.getSelectedItem();
        String date = dateField.getText().trim();
        String from = fromField.getText().trim();
        String to = toField.getText().trim();
        String email = emailField.getText().trim();
        String mobile = mobileField.getText().trim();

        if (name.isEmpty() || age.isEmpty() || date.isEmpty() || from.isEmpty() || to.isEmpty() || email.isEmpty() || mobile.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete all fields before inserting.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String pnr = generatePNR();
        Reservation reservation = new Reservation(pnr, name, age, trainNumber, trainName, classType, date, from, to, email, mobile);
        if (saveReservation(reservation)) {
            pnrLabel.setText("Reservation saved. Your PNR is: " + pnr);
            JOptionPane.showMessageDialog(this, "Reservation inserted successfully!\nPNR: " + pnr, "Success", JOptionPane.INFORMATION_MESSAGE);
            clearReservationForm();
        } else {
            JOptionPane.showMessageDialog(this, "Unable to save reservation. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean saveReservation(Reservation reservation) {
        try {
            Path path = Path.of(DATA_FILE);
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
            String line = reservation.toDataLine();
            Files.writeString(path, line + System.lineSeparator(), StandardOpenOption.APPEND);
            return true;
        } catch (IOException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private String generatePNR() {
        long timestamp = System.currentTimeMillis();
        return "PNR" + (timestamp % 1000000);
    }

    private void clearReservationForm() {
        passengerNameField.setText("");
        ageField.setText("");
        dateField.setText("");
        fromField.setText("");
        toField.setText("");
        emailField.setText("");
        mobileField.setText("");
        trainNumberCombo.setSelectedIndex(0);
        updateTrainName();
    }

    private void handleFetchCancellation(ActionEvent e) {
        String pnr = cancelPnrField.getText().trim();
        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a valid PNR number.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Optional<Reservation> reservation = loadReservationByPnr(pnr);
        if (reservation.isPresent()) {
            cancelDetailsArea.setText(reservation.get().toDisplayString());
        } else {
            cancelDetailsArea.setText("No reservation found for PNR: " + pnr);
        }
    }

    private Optional<Reservation> loadReservationByPnr(String pnr) {
        Path path = Path.of(DATA_FILE);
        if (!Files.exists(path)) {
            return Optional.empty();
        }
        try {
            return Files.lines(path)
                    .map(Reservation::fromDataLine)
                    .filter(r -> r != null && r.pnr.equalsIgnoreCase(pnr))
                    .findFirst();
        } catch (IOException ex) {
            ex.printStackTrace();
            return Optional.empty();
        }
    }

    private void handleCancelTicket(ActionEvent e) {
        String pnr = cancelPnrField.getText().trim();
        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the PNR number first.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Optional<Reservation> reservation = loadReservationByPnr(pnr);
        if (reservation.isEmpty()) {
            JOptionPane.showMessageDialog(this, "PNR not found. Please check the number.", "Not Found", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel this ticket?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION && deleteReservation(pnr)) {
            cancelDetailsArea.setText("Reservation cancelled successfully for PNR: " + pnr);
            JOptionPane.showMessageDialog(this, "Cancellation confirmed.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            cancelPnrField.setText("");
        } else if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "Unable to cancel reservation. Try again later.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean deleteReservation(String pnr) {
        Path path = Path.of(DATA_FILE);
        if (!Files.exists(path)) {
            return false;
        }
        try {
            var lines = Files.lines(path)
                    .filter(line -> {
                        Reservation r = Reservation.fromDataLine(line);
                        return r == null || !r.pnr.equalsIgnoreCase(pnr);
                    })
                    .collect(Collectors.toList());
            Files.write(path, lines);
            return true;
        } catch (IOException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private static class Reservation {
        final String pnr;
        final String name;
        final String age;
        final String trainNumber;
        final String trainName;
        final String classType;
        final String journeyDate;
        final String from;
        final String to;
        final String email;
        final String mobile;

        Reservation(String pnr, String name, String age, String trainNumber, String trainName, String classType,
                    String journeyDate, String from, String to, String email, String mobile) {
            this.pnr = pnr;
            this.name = name;
            this.age = age;
            this.trainNumber = trainNumber;
            this.trainName = trainName;
            this.classType = classType;
            this.journeyDate = journeyDate;
            this.from = from;
            this.to = to;
            this.email = email;
            this.mobile = mobile;
        }

        String toDataLine() {
            return String.join("|", pnr, name, age, trainNumber, trainName, classType, journeyDate, from, to, email, mobile);
        }

        static Reservation fromDataLine(String line) {
            try {
                String[] parts = line.split("\\|", -1);
                if (parts.length < 11) {
                    return null;
                }
                return new Reservation(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8], parts[9], parts[10]);
            } catch (Exception ex) {
                return null;
            }
        }

        String toDisplayString() {
            return "PNR: " + pnr + "\n"
                    + "Name: " + name + "\n"
                    + "Age: " + age + "\n"
                    + "Train No: " + trainNumber + "\n"
                    + "Train Name: " + trainName + "\n"
                    + "Class: " + classType + "\n"
                    + "Date: " + journeyDate + "\n"
                    + "From: " + from + "\n"
                    + "To: " + to + "\n"
                    + "Email: " + email + "\n"
                    + "Mobile: " + mobile;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            OnlineReservationSystem frame = new OnlineReservationSystem();
            frame.setVisible(true);
        });
    }
}
