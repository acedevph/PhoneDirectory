import java.util.ArrayList;
import java.util.Scanner;

public class PhoneDirectory {

    static class Contact {
        static int idCounter = 1;
        int    id;
        String firstName;
        String lastName;
        String phoneNumber;
        String email;
        String group;

        public Contact(String firstName, String lastName,
                       String phoneNumber, String email, String group) {
            this.id          = idCounter++;
            this.firstName   = firstName;
            this.lastName    = lastName;
            this.phoneNumber = phoneNumber;
            this.email       = email;
            this.group       = group;
        }

        public String getFullName() {
            return firstName + " " + lastName;
        }

        public boolean matches(String query) {
            String q = query.toLowerCase();
            return firstName.toLowerCase().contains(q)
                || lastName.toLowerCase().contains(q)
                || phoneNumber.contains(q)
                || email.toLowerCase().contains(q)
                || group.toLowerCase().contains(q);
        }
    }

    static ArrayList<Contact> contacts = new ArrayList<>();

    public static void addContact(Scanner scanner) {
        System.out.println("\n  ── Add New Contact ──");
        System.out.print("  First Name : ");
        String fn = scanner.nextLine().trim();
        if (fn.isEmpty()) { System.out.println("  First name required."); return; }

        System.out.print("  Last Name  : ");
        String ln = scanner.nextLine().trim();
        if (ln.isEmpty()) ln = "";

        System.out.print("  Phone      : ");
        String phone = scanner.nextLine().trim();
        if (phone.isEmpty()) { System.out.println("  Phone number required."); return; }

        // Check duplicate phone
        for (Contact c : contacts) {
            if (c.phoneNumber.equals(phone)) {
                System.out.println("  ⚠ Phone number already exists for: " + c.getFullName());
                return;
            }
        }

        System.out.print("  Email      : ");
        String email = scanner.nextLine().trim();
        if (email.isEmpty()) email = "N/A";

        System.out.println("  Group (Family/Friends/Work/School/Other): ");
        System.out.print("  → ");
        String group = scanner.nextLine().trim();
        if (group.isEmpty()) group = "Other";

        contacts.add(new Contact(fn, ln, phone, email, group));
        System.out.println("\n  ✅ Contact '" + fn + " " + ln + "' added successfully!");
    }

    public static void searchContacts(Scanner scanner) {
        System.out.print("\n  Search (name / phone / email / group): ");
        String query = scanner.nextLine().trim();
        if (query.isEmpty()) { System.out.println("  Enter a search term."); return; }

        ArrayList<Contact> results = new ArrayList<>();
        for (Contact c : contacts) {
            if (c.matches(query)) results.add(c);
        }

        if (results.isEmpty()) {
            System.out.println("  No contacts found for: \"" + query + "\"");
        } else {
            System.out.printf("%n  Found %d result(s) for \"%s\":%n", results.size(), query);
            displayContactList(results);
        }
    }

    public static void deleteContact(Scanner scanner) {
        if (contacts.isEmpty()) { System.out.println("\n  No contacts to delete."); return; }

        System.out.print("\n  Enter name or phone to delete: ");
        String query = scanner.nextLine().trim();

        ArrayList<Contact> found = new ArrayList<>();
        for (Contact c : contacts) {
            if (c.matches(query)) found.add(c);
        }

        if (found.isEmpty()) {
            System.out.println("  No contact found matching: \"" + query + "\"");
            return;
        }

        if (found.size() == 1) {
            Contact c = found.get(0);
            System.out.printf("  Delete '%s' (%s)? (yes/no): ", c.getFullName(), c.phoneNumber);
            if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
                contacts.remove(c);
                System.out.println("  ✅ Contact deleted.");
            } else {
                System.out.println("  Deletion cancelled.");
            }
        } else {
            System.out.println("  Multiple matches found:");
            for (int i = 0; i < found.size(); i++) {
                System.out.printf("  %d. %s – %s%n", i + 1, found.get(i).getFullName(), found.get(i).phoneNumber);
            }
            System.out.print("  Enter number to delete: ");
            try {
                int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
                if (idx < 0 || idx >= found.size()) { System.out.println("  Invalid selection."); return; }
                Contact c = found.get(idx);
                contacts.remove(c);
                System.out.println("  ✅ Contact '" + c.getFullName() + "' deleted.");
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input.");
            }
        }
    }

    public static void displayContactList(ArrayList<Contact> list) {
        System.out.println("\n  ╔════╦══════════════════════╦═══════════════╦════════════╦══════════╗");
        System.out.println("  ║ ID ║ Name                 ║ Phone         ║ Email      ║ Group    ║");
        System.out.println("  ╠════╬══════════════════════╬═══════════════╬════════════╬══════════╣");
        for (Contact c : list) {
            System.out.printf("  ║ %-2d ║ %-20s ║ %-13s ║ %-10s ║ %-8s ║%n",
                    c.id,
                    c.getFullName().length() > 20 ? c.getFullName().substring(0, 17) + "..." : c.getFullName(),
                    c.phoneNumber,
                    c.email.length() > 10 ? c.email.substring(0, 7) + "..." : c.email,
                    c.group);
        }
        System.out.println("  ╚════╩══════════════════════╩═══════════════╩════════════╩══════════╝");
        System.out.printf("  Total: %d contact(s)%n", list.size());
    }

    public static void displayAll() {
        if (contacts.isEmpty()) { System.out.println("\n  Directory is empty."); return; }
        System.out.println("\n  ── 📒 Full Contact Directory ──");
        displayContactList(contacts);
    }

    public static void displayByGroup() {
        if (contacts.isEmpty()) { System.out.println("\n  No contacts."); return; }
        String[] groups = {"Family", "Friends", "Work", "School", "Other"};
        for (String group : groups) {
            ArrayList<Contact> groupContacts = new ArrayList<>();
            for (Contact c : contacts) {
                if (c.group.equalsIgnoreCase(group)) groupContacts.add(c);
            }
            if (!groupContacts.isEmpty()) {
                System.out.printf("%n  [%s – %d contact(s)]%n", group, groupContacts.size());
                for (Contact c : groupContacts) {
                    System.out.printf("    %-22s  %s%n", c.getFullName(), c.phoneNumber);
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║        📱 SIMPLE PHONE DIRECTORY          ║");
        System.out.println("╚══════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            System.out.println("\n  ┌──────────────────────────────┐");
            System.out.printf( "  │  Contacts: %-19d│%n", contacts.size());
            System.out.println("  ├──────────────────────────────┤");
            System.out.println("  │  1. Add Contact              │");
            System.out.println("  │  2. Search Contact           │");
            System.out.println("  │  3. Delete Contact           │");
            System.out.println("  │  4. View All Contacts        │");
            System.out.println("  │  5. View by Group            │");
            System.out.println("  │  6. Exit                     │");
            System.out.println("  └──────────────────────────────┘");
            System.out.print("  Choice: ");
            switch (scanner.nextLine().trim()) {
                case "1": addContact(scanner); break;
                case "2": searchContacts(scanner); break;
                case "3": deleteContact(scanner); break;
                case "4": displayAll(); break;
                case "5": displayByGroup(); break;
                case "6": running = false; System.out.println("\n  Stay connected! 📞"); break;
                default:  System.out.println("  Invalid choice.");
            }
        }
        scanner.close();
    }
}
