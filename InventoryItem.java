import java.io.*;
import java.util.*;

class Item {
    int id;
    String name;
    int quantity;
    double price;

    Item(int id, String name, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    @Override
    public String toString() {
        return id + "," + name + "," + quantity + "," + price;
    }
}

public class InventoryItem {
    static Scanner sc = new Scanner(System.in);
    static ArrayList<Item> itemList = new ArrayList<>();
    static HashMap<String, String> users = new HashMap<>();
    static int itemId = 1;

    static final String USERS_FILE = "users.txt";
    static final String ITEMS_FILE = "items.txt";

    public static void main(String[] args) {
        System.out.println(" Welcome to Inventory Management System");

        // Load previous users and items from files
        loadUsers();
        loadItems();

        while (true) {
            System.out.println("\n1. Register\n2. Login\n3. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    registerUser();
                    break;
                case 2:
                    if (loginUser()) {
                        showMenu();
                    }
                    break;
                case 3:
                    System.out.println("Exiting... Thank you!");
                    saveUsers();
                    saveItems();
                    System.exit(0);
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // User Registration
    static void registerUser() {
        System.out.print("Enter email: ");
        String email = sc.nextLine();

        if (!isValidEmail(email)) {
            System.out.println("❌ Invalid email format!");
            return;
        }

        if (users.containsKey(email)) {
            System.out.println("❌ Email already registered!");
            return;
        }

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        if (!isValidPassword(password)) {
            System.out.println("❌ Password must contain:\n- At least 8 characters\n- 1 Uppercase\n- 1 Lowercase\n- 1 Digit\n- 1 Special Character");
            return;
        }

        users.put(email, password);
        saveUsers();
        System.out.println("✅ Registration successful!");
    }

    // User Login
    static boolean loginUser() {
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        if (users.containsKey(email) && users.get(email).equals(password)) {
            System.out.println("✅ Login successful!");
            return true;
        } else {
            System.out.println("❌ Invalid credentials!");
            return false;
        }
    }

    // Inventory Menu
    static void showMenu() {
        while (true) {
            System.out.println("\n--- Inventory Menu ---");
            System.out.println("1. Add Item");
            System.out.println("2. View All Items");
            System.out.println("3. Update Item");
            System.out.println("4. Delete Item");
            System.out.println("5. Search Item");
            System.out.println("6. Logout");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    addItem();
                    break;
                case 2:
                    viewItems();
                    break;
                case 3:
                    updateItem();
                    break;
                case 4:
                    deleteItem();
                    break;
                case 5:
                    searchItem();
                    break;
                case 6:
                    System.out.println("Logged out successfully!");
                    saveItems();
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // Add Item
    static void addItem() {
        System.out.print("Enter item name: ");
        String name = sc.nextLine();
        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();
        System.out.print("Enter price: ");
        double price = sc.nextDouble();
        sc.nextLine();

        Item item = new Item(itemId++, name, qty, price);
        itemList.add(item);
        saveItems();
        System.out.println("✅ Item added successfully!");
    }

    // View Items
    static void viewItems() {
        if (itemList.isEmpty()) {
            System.out.println("No items found!");
            return;
        }
        System.out.println("\n--- Inventory List ---");
        for (Item item : itemList) {
            System.out.println("ID: " + item.id + ", Name: " + item.name + ", Qty: " + item.quantity + ", Price: ₹" + item.price);
        }
    }

    // Update Item
    static void updateItem() {
        System.out.print("Enter Item ID to update: ");
        int id = sc.nextInt();
        sc.nextLine();
        for (Item item : itemList) {
            if (item.id == id) {
                System.out.print("Enter new name: ");
                item.name = sc.nextLine();
                System.out.print("Enter new quantity: ");
                item.quantity = sc.nextInt();
                System.out.print("Enter new price: ");
                item.price = sc.nextDouble();
                sc.nextLine();
                saveItems();
                System.out.println("✅ Item updated successfully!");
                return;
            }
        }
        System.out.println("❌ Item not found!");
    }

    // Delete Item
    static void deleteItem() {
        System.out.print("Enter Item ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine();
        Iterator<Item> iterator = itemList.iterator();
        while (iterator.hasNext()) {
            Item item = iterator.next();
            if (item.id == id) {
                iterator.remove();
                saveItems();
                System.out.println("✅ Item deleted successfully!");
                return;
            }
        }
        System.out.println("❌ Item not found!");
    }

    // Search Item
    static void searchItem() {
        System.out.print("Enter item name to search: ");
        String name = sc.nextLine().toLowerCase();
        boolean found = false;
        for (Item item : itemList) {
            if (item.name.toLowerCase().contains(name)) {
                System.out.println("Found: ID " + item.id + ", " + item.name + ", Qty: " + item.quantity + ", Price: ₹" + item.price);
                found = true;
            }
        }
        if (!found)
            System.out.println("❌ No item found with that name!");
    }

    // Email Validation
    static boolean isValidEmail(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email.matches(regex);
    }

    // Password Validation
    static boolean isValidPassword(String password) {
        String regex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$";
        return password.matches(regex);
    }

    // Save users to file
    static void saveUsers() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (Map.Entry<String, String> entry : users.entrySet()) {
                bw.write(entry.getKey() + "," + entry.getValue());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving users!");
        }
    }

    // Load users from file
    static void loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 2) {
                    users.put(data[0], data[1]);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading users!");
        }
    }

    // Save items to file
    static void saveItems() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ITEMS_FILE))) {
            for (Item item : itemList) {
                bw.write(item.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving items!");
        }
    }

    // Load items from file
    static void loadItems() {
        File file = new File(ITEMS_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 4) {
                    Item item = new Item(Integer.parseInt(data[0]), data[1],
                            Integer.parseInt(data[2]), Double.parseDouble(data[3]));
                    itemList.add(item);
                    itemId = Math.max(itemId, item.id + 1);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading items!");
        }
    }
}
