
import javax.swing.*;
import java.awt.*;

public class Main {

    static Contact[] contacts = new Contact[100];
    static int count = 0;

    public static void main(String[] args) {

        JFrame frame = new JFrame("Contact Management System");

        frame.setSize(450, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(6, 1, 10, 10));

        JLabel heading = new JLabel(
            "Contact Management System",
            SwingConstants.CENTER
        );

        JButton addButton = new JButton("Add Contact");
        JButton displayButton = new JButton("Display Contacts");
        JButton searchButton = new JButton("Search Contact");
        JButton updateButton = new JButton("Update Contact");
        JButton deleteButton = new JButton("Delete Contact");

        frame.add(heading);
        frame.add(addButton);
        frame.add(displayButton);
        frame.add(searchButton);
        frame.add(updateButton);
        frame.add(deleteButton);

        addButton.addActionListener(e -> addContact());
        displayButton.addActionListener(e -> displayContacts());
        searchButton.addActionListener(e -> searchContact());
        updateButton.addActionListener(e -> updateContact());
        deleteButton.addActionListener(e -> deleteContact());

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Add Contact
    public static void addContact() {

        if (count >= contacts.length) {
            JOptionPane.showMessageDialog(null, "Contact List is Full!");
            return;
        }

        String name = JOptionPane.showInputDialog("Enter Name:");

        if (name == null || name.trim().isEmpty()) return;

        String phone = JOptionPane.showInputDialog("Enter Phone Number:");

        if (phone == null || phone.trim().isEmpty()) return;

        String email = JOptionPane.showInputDialog("Enter Email Address:");

        if (email == null || email.trim().isEmpty()) return;

        Contact c = new Contact();

        c.setName(name.trim());
        c.setPhone(phone.trim());
        c.setEmail(email.trim());

        contacts[count] = c;
        count++;

        JOptionPane.showMessageDialog(null, "Contact Added Successfully!");
    }

    // Find Contact By Name
    public static int findContact(String name) {

        for (int i = 0; i < count; i++) {

            if (contacts[i].getName().equalsIgnoreCase(name.trim())) {
                return i;
            }
        }

        return -1;
    }

    // Search Contact By Name
    public static void searchContact() {

        String name = JOptionPane.showInputDialog("Enter Contact Name:");

        if (name == null || name.trim().isEmpty()) return;

        int index = findContact(name);

        if (index != -1) {

            JOptionPane.showMessageDialog(
                null,
                "Contact Found!\n\n" +
                "Name: " + contacts[index].getName() +
                "\nPhone: " + contacts[index].getPhone() +
                "\nEmail: " + contacts[index].getEmail()
            );

        } else {

            JOptionPane.showMessageDialog(null, "Contact Not Found!");
        }
    }

    // Display All Contacts
    public static void displayContacts() {

        if (count == 0) {
            JOptionPane.showMessageDialog(null, "No Contacts Available!");
            return;
        }

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < count; i++) {

            result.append("Name: ")
                  .append(contacts[i].getName())
                  .append("\nPhone: ")
                  .append(contacts[i].getPhone())
                  .append("\nEmail: ")
                  .append(contacts[i].getEmail())
                  .append("\n--------------------\n");
        }

        JOptionPane.showMessageDialog(null, result.toString());
    }

    // Update Contact By Name
    public static void updateContact() {

        String name = JOptionPane.showInputDialog(
            "Enter Existing Contact Name to Update:"
        );

        if (name == null || name.trim().isEmpty()) return;

        int index = findContact(name);

        if (index == -1) {
            JOptionPane.showMessageDialog(null, "Contact Not Found!");
            return;
        }

        String newName = JOptionPane.showInputDialog(
            "Enter New Name:",
            contacts[index].getName()
        );

        if (newName == null || newName.trim().isEmpty()) return;

        String newPhone = JOptionPane.showInputDialog(
            "Enter New Phone Number:",
            contacts[index].getPhone()
        );

        if (newPhone == null || newPhone.trim().isEmpty()) return;

        String newEmail = JOptionPane.showInputDialog(
            "Enter New Email:",
            contacts[index].getEmail()
        );

        if (newEmail == null || newEmail.trim().isEmpty()) return;

        contacts[index].setName(newName.trim());
        contacts[index].setPhone(newPhone.trim());
        contacts[index].setEmail(newEmail.trim());

        JOptionPane.showMessageDialog(
            null,
            "Contact Updated Successfully!"
        );
    }

    // Delete Contact By Name
    public static void deleteContact() {

        String name = JOptionPane.showInputDialog(
            "Enter Contact Name to Delete:"
        );

        if (name == null || name.trim().isEmpty()) return;

        int index = findContact(name);

        if (index == -1) {
            JOptionPane.showMessageDialog(null, "Contact Not Found!");
            return;
        }

        for (int i = index; i < count - 1; i++) {
            contacts[i] = contacts[i + 1];
        }

        contacts[count - 1] = null;
        count--;

        JOptionPane.showMessageDialog(
            null,
            "Contact Deleted Successfully!"
        );
    }
}
