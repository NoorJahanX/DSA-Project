
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Base64;

public class Main {

    static Contact[] contacts = new Contact[100];
    static int count = 0;

    static JFrame frame;
    static JTable contactTable;
    static DefaultTableModel tableModel;
    static JLabel totalLabel;
    static JTextField searchField;

    // Bright pastel theme: purple-blue, pink, yellow and orange.
    static final Color NAVY = new Color(55, 54, 120);
    static final Color BLUE = new Color(70, 125, 220);
    static final Color PINK = new Color(255, 220, 235);
    static final Color YELLOW = new Color(255, 242, 190);
    static final Color ORANGE = new Color(255, 218, 185);
    static final Color LIGHT = new Color(250, 247, 255);
    static final Color TEXT = new Color(48, 48, 75);

    // Contacts are saved outside the project folder so they remain after closing the app.
    static final Path DATA_FILE = Paths.get(
        System.getProperty("user.home"), "ContactHubData", "contacts.txt"
    );

    public static void main(String[] args) {
        loadContacts();
        SwingUtilities.invokeLater(() -> createGUI());
    }

    public static void createGUI() {
        frame = new JFrame("Contact Hub - Contact Management System");
        frame.setSize(1000, 650);
        frame.setMinimumSize(new Dimension(850, 550));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // Left navigation panel
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  📇 Contact Hub");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 21));
        logo.setBorder(BorderFactory.createEmptyBorder(28, 8, 35, 5));
        sidebar.add(logo);

        JLabel sideText = new JLabel("  CONTACT MANAGER");
        sideText.setForeground(new Color(190, 205, 235));
        sideText.setFont(new Font("SansSerif", Font.BOLD, 11));
        sideText.setBorder(BorderFactory.createEmptyBorder(0, 12, 15, 0));
        sidebar.add(sideText);

        JButton dashboardButton = sideButton("🏠  Dashboard");
        JButton addSideButton = sideButton("➕  Add Contact");
        JButton sortSideButton = sideButton("🔤  Sort A - Z");
        JButton aboutButton = sideButton("ℹ️  About Project");

        sidebar.add(dashboardButton);
        sidebar.add(addSideButton);
        sidebar.add(sortSideButton);
        sidebar.add(aboutButton);
        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("  DSA Java Project");
        footer.setForeground(new Color(190, 205, 235));
        footer.setBorder(BorderFactory.createEmptyBorder(15, 10, 20, 0));
        sidebar.add(footer);

        // Main content
        JPanel content = new JPanel(new BorderLayout(18, 18));
        content.setBackground(LIGHT);
        content.setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel heading = new JLabel("Welcome to Contact Hub 👋");
        heading.setFont(new Font("SansSerif", Font.BOLD, 27));
        heading.setForeground(NAVY);
        JLabel subtitle = new JLabel("Manage, search and organize your contacts easily.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(105, 115, 135));

        JPanel headingGroup = new JPanel();
        headingGroup.setOpaque(false);
        headingGroup.setLayout(new BoxLayout(headingGroup, BoxLayout.Y_AXIS));
        headingGroup.add(heading);
        headingGroup.add(Box.createVerticalStrut(7));
        headingGroup.add(subtitle);
        header.add(headingGroup, BorderLayout.WEST);

        JButton addButton = new JButton("➕  Add New Contact");
        stylePrimaryButton(addButton);
        header.add(addButton, BorderLayout.EAST);

        JPanel topArea = new JPanel(new BorderLayout(0, 18));
        topArea.setOpaque(false);
        topArea.add(header, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 2, 15, 0));
        stats.setOpaque(false);
        JPanel totalCard = createStatCard("👥  TOTAL CONTACTS", "0", "Your saved contact list");
        totalCard.setBackground(YELLOW);
        totalLabel = (JLabel) totalCard.getClientProperty("valueLabel");
        JPanel storageCard = createStatCard("💾  STORAGE", "Permanent", "Auto-saved on this computer");
        storageCard.setBackground(PINK);
        stats.add(totalCard);
        stats.add(storageCard);
        topArea.add(stats, BorderLayout.CENTER);
        content.add(topArea, BorderLayout.NORTH);

        // Contact table and search bar
        JPanel tableCard = new JPanel(new BorderLayout(0, 14));
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 231, 241)),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JPanel tableHeader = new JPanel(new BorderLayout(10, 0));
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("📋  Your Contacts");
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        tableTitle.setForeground(new Color(220, 105, 145));
        tableHeader.add(tableTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        searchField = new JTextField(17);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(190, 34));
        JButton searchButton = new JButton("🔎 Search");
        stylePrimaryButton(searchButton);
        JButton showAllButton = new JButton("Show All");
        styleSecondaryButton(showAllButton);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        tableHeader.add(searchPanel, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"#", "Name", "Phone Number", "Email Address"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        contactTable = new JTable(tableModel);
        contactTable.setRowHeight(34);
        contactTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        contactTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        contactTable.getTableHeader().setBackground(new Color(255, 230, 205));
        contactTable.getTableHeader().setForeground(NAVY);
        contactTable.setSelectionBackground(new Color(255, 220, 235));
        contactTable.setSelectionForeground(TEXT);
        contactTable.setGridColor(new Color(235, 238, 244));
        JScrollPane scrollPane = new JScrollPane(contactTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(232, 236, 243)));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        actions.setOpaque(false);
        JButton updateButton = new JButton("✏️  Update Selected");
        JButton deleteButton = new JButton("🗑️  Delete Selected");
        JButton sortButton = new JButton("🔤  Sort A - Z");
        styleSecondaryButton(updateButton);
        styleDangerButton(deleteButton);
        styleSecondaryButton(sortButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(sortButton);
        tableCard.add(actions, BorderLayout.SOUTH);

        content.add(tableCard, BorderLayout.CENTER);

        frame.add(sidebar, BorderLayout.WEST);
        frame.add(content, BorderLayout.CENTER);

        addButton.addActionListener(e -> addContact());
        addSideButton.addActionListener(e -> addContact());
        sortSideButton.addActionListener(e -> sortContacts());
        sortButton.addActionListener(e -> sortContacts());
        searchButton.addActionListener(e -> searchContact());
        searchField.addActionListener(e -> searchContact());
        showAllButton.addActionListener(e -> refreshTable());
        updateButton.addActionListener(e -> updateSelectedContact());
        deleteButton.addActionListener(e -> deleteSelectedContact());
        dashboardButton.addActionListener(e -> refreshTable());
        aboutButton.addActionListener(e -> JOptionPane.showMessageDialog(frame,
            "Contact Hub is a Java Swing DSA project.\nConcepts: Array, Bubble Sort, Binary Search,\nInsertion, Deletion and Traversal.",
            "About Project", JOptionPane.INFORMATION_MESSAGE));

        refreshTable();
        frame.setVisible(true);
    }

    private static JButton sideButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(205, 48));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Color.WHITE);
        button.setBackground(NAVY);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 8));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static JPanel createStatCard(String title, String value, String note) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 231, 241)),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        titleLabel.setForeground(new Color(100, 115, 140));
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 25));
        valueLabel.setForeground(BLUE);
        JLabel noteLabel = new JLabel(note);
        noteLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        noteLabel.setForeground(new Color(125, 135, 150));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(7));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(noteLabel);
        card.putClientProperty("valueLabel", valueLabel);
        return card;
    }

    private static void stylePrimaryButton(JButton button) {
        button.setBackground(new Color(235, 125, 165));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private static void styleSecondaryButton(JButton button) {
        button.setBackground(new Color(255, 230, 240));
        button.setForeground(NAVY);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private static void styleDangerButton(JButton button) {
        button.setBackground(new Color(255, 235, 235));
        button.setForeground(new Color(170, 55, 55));
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // Add a contact, then keep the array sorted for Binary Search.
    public static void addContact() {
        if (count >= contacts.length) {
            JOptionPane.showMessageDialog(frame, "Contact list is full!");
            return;
        }

        JTextField nameField = new JTextField(18);
        JTextField phoneField = new JTextField(18);
        JTextField emailField = new JTextField(18);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        form.add(new JLabel("👤 Name:"));
        form.add(nameField);
        form.add(new JLabel("📞 Phone:"));
        form.add(phoneField);
        form.add(new JLabel("✉️ Email:"));
        form.add(emailField);

        int result = JOptionPane.showConfirmDialog(frame, form, "➕ Add New Contact",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;
        if (nameField.getText().trim().isEmpty() || phoneField.getText().trim().isEmpty()
                || emailField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in all fields.");
            return;
        }

        Contact contact = new Contact();
        contact.setName(nameField.getText().trim());
        contact.setPhone(phoneField.getText().trim());
        contact.setEmail(emailField.getText().trim());

        contacts[count] = contact;
        count++;
        bubbleSortContacts();
        saveContacts();
        refreshTable();
        JOptionPane.showMessageDialog(frame, "✅ Contact added and saved successfully!");
    }

    // Bubble Sort: arrange contacts alphabetically by name.
    public static void bubbleSortContacts() {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                if (contacts[j].getName().compareToIgnoreCase(contacts[j + 1].getName()) > 0) {
                    Contact temp = contacts[j];
                    contacts[j] = contacts[j + 1];
                    contacts[j + 1] = temp;
                }
            }
        }
    }

    // Binary Search: works because contacts are sorted by name.
    public static int binarySearchContact(String name) {
        int low = 0;
        int high = count - 1;
        String target = name.trim();

        while (low <= high) {
            int mid = (low + high) / 2;
            int compare = contacts[mid].getName().compareToIgnoreCase(target);

            if (compare == 0) {
                return mid;
            } else if (compare < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    public static void searchContact() {
        String name = searchField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please enter a name to search.");
            return;
        }

        int index = binarySearchContact(name);
        if (index != -1) {
            contactTable.setRowSelectionInterval(index, index);
            contactTable.scrollRectToVisible(contactTable.getCellRect(index, 0, true));
            JOptionPane.showMessageDialog(frame,
                "✅ Contact Found!\n\nName: " + contacts[index].getName()
                + "\nPhone: " + contacts[index].getPhone()
                + "\nEmail: " + contacts[index].getEmail(),
                "Search Result", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(frame, "❌ Contact not found.",
                "Search Result", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void displayContacts() {
        refreshTable();
    }

    private static void refreshTable() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        for (int i = 0; i < count; i++) {
            tableModel.addRow(new Object[]{i + 1, contacts[i].getName(),
                contacts[i].getPhone(), contacts[i].getEmail()});
        }
        if (totalLabel != null) totalLabel.setText(String.valueOf(count));
    }

    public static void sortContacts() {
        bubbleSortContacts();
        saveContacts();
        refreshTable();
        JOptionPane.showMessageDialog(frame, "🔤 Contacts sorted alphabetically (A - Z).");
    }

    private static int selectedContactIndex() {
        int row = contactTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a contact from the table first.");
            return -1;
        }
        return row;
    }

    public static void updateSelectedContact() {
        int index = selectedContactIndex();
        if (index == -1) return;

        JTextField nameField = new JTextField(contacts[index].getName(), 18);
        JTextField phoneField = new JTextField(contacts[index].getPhone(), 18);
        JTextField emailField = new JTextField(contacts[index].getEmail(), 18);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        form.add(new JLabel("👤 Name:"));
        form.add(nameField);
        form.add(new JLabel("📞 Phone:"));
        form.add(phoneField);
        form.add(new JLabel("✉️ Email:"));
        form.add(emailField);

        int result = JOptionPane.showConfirmDialog(frame, form, "✏️ Update Contact",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        if (nameField.getText().trim().isEmpty() || phoneField.getText().trim().isEmpty()
                || emailField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in all fields.");
            return;
        }

        contacts[index].setName(nameField.getText().trim());
        contacts[index].setPhone(phoneField.getText().trim());
        contacts[index].setEmail(emailField.getText().trim());
        bubbleSortContacts();
        saveContacts();
        refreshTable();
        JOptionPane.showMessageDialog(frame, "✅ Contact updated and saved successfully!");
    }

    public static void deleteSelectedContact() {
        int index = selectedContactIndex();
        if (index == -1) return;

        int confirm = JOptionPane.showConfirmDialog(frame,
            "Delete " + contacts[index].getName() + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        for (int i = index; i < count - 1; i++) {
            contacts[i] = contacts[i + 1];
        }
        contacts[count - 1] = null;
        count--;
        saveContacts();
        refreshTable();
        JOptionPane.showMessageDialog(frame, "🗑️ Contact deleted successfully!");
    }

    // Save all contacts in a small text file using Base64 so special characters are safe.
    private static void saveContacts() {
        try {
            Files.createDirectories(DATA_FILE.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(DATA_FILE, StandardCharsets.UTF_8)) {
                for (int i = 0; i < count; i++) {
                    writer.write(encode(contacts[i].getName()) + "\t"
                        + encode(contacts[i].getPhone()) + "\t"
                        + encode(contacts[i].getEmail()));
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame,
                "Could not save contacts: " + ex.getMessage(),
                "Storage Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Load saved contacts automatically whenever the program starts.
    private static void loadContacts() {
        if (!Files.exists(DATA_FILE)) return;

        try (BufferedReader reader = Files.newBufferedReader(DATA_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null && count < contacts.length) {
                String[] parts = line.split("\\t", -1);
                if (parts.length == 3) {
                    Contact contact = new Contact();
                    contact.setName(decode(parts[0]));
                    contact.setPhone(decode(parts[1]));
                    contact.setEmail(decode(parts[2]));
                    contacts[count] = contact;
                    count++;
                }
            }
            bubbleSortContacts();
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Could not load saved contacts: " + ex.getMessage());
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

}
