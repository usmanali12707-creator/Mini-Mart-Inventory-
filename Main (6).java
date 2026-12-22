import java.io.*;
import java.util.*;

public class Main {
    static Scanner sc = new Scanner(System.in);
    static String[] code = new String[25], name = new String[25];
    static int[] price = new int[25], stock = new int[25], reorder = new int[25];
    static int count, sold, adj;
    static long sales, open;

    public static void main(String[] args) {
        load();
        open = total();
        int ch;
        do {
            System.out.println("\n===== MINI-MART INVENTORY AND BILLING =====");
            System.out.println("1. Add product\n2. View products\n3. Update product\n4. Remove product");
            System.out.println("5. Search product\n6. Generate bill\n7. Reorder report\n8. End-of-day summary\n9. Exit");
            ch = readInt("Enter choice: ");
            switch (ch) {
                case 1: add(); break;
                case 2: view(); break;
                case 3: update(); break;
                case 4: remove(); break;
                case 5: search(); break;
                case 6: bill(); break;
                case 7: reorderReport(); break;
                case 8: endDay(); break;
                case 9: save(); System.out.println("Inventory saved. Goodbye!"); break;
                default: System.out.println("Invalid choice.");
            }
        } while (ch != 9);
    }
static int readInt(String m) {
    while (true) {
        System.out.print(m);

        try {
            int num = sc.nextInt();
            sc.nextLine();
            return num;

        } catch (InputMismatchException e) {
            System.out.println("Enter a whole number.");
            sc.nextLine();
        }
    }
}

  static int readPrice(String m) {
    while (true) {
        System.out.print(m);

        try {
            double price = sc.nextDouble();
            sc.nextLine();

            if (price >= 0 && price <= 1000000) {
                return (int) Math.round(price * 100);
            }

            System.out.println("Price must be Rs. 0 to 1,000,000.");

        } catch (InputMismatchException e) {
            System.out.println("Enter a valid price.");
            sc.nextLine();
        }
    }
}

    // money is kept in paisa (int) so totals are exact
    


    static int findCode(String c) {
        for (int i = 0; i < count; i++)
            if (code[i].equalsIgnoreCase(c)) return i;
        return -1;
    }

    static long total() {
        long t = 0;
        for (int i = 0; i < count; i++) 
        t += stock[i];
        return t;
    }

    // arrays start at 25 and double when full
    static void put(String c, String n, int p, int q, int r) {
        if (count == code.length) {
            code = Arrays.copyOf(code, count * 2);
            name = Arrays.copyOf(name, count * 2);
            price = Arrays.copyOf(price, count * 2);
            stock = Arrays.copyOf(stock, count * 2);
            reorder = Arrays.copyOf(reorder, count * 2);
        }
        code[count] = c; name[count] = n; price[count] = p;
        stock[count] = q; reorder[count] = r;
        count++;
    }

    // saved after every change and at exit
    static void save() {
        try {
            PrintWriter w = new PrintWriter("products.txt");
            for (int i = 0; i < count; i++)
                w.println(code[i] + "|" + name[i] + "|" + price[i] + "|" + stock[i] + "|" + reorder[i]);
            w.close();
        } catch (IOException e) { System.out.println("Could not save products.txt."); }
    }

    // a damaged or half-written line is skipped
    static void load() {
        int bad = 0;
        boolean fileExists = new File("products.txt").exists();
        try {
            Scanner in = new Scanner(new File("products.txt"));
            while (in.hasNextLine()) {
                String[] d = in.nextLine().split("\\|", -1);
                try {
                    String c = d[0].trim(), n = d[1].trim();
                    int p = Integer.parseInt(d[2].trim()), q = Integer.parseInt(d[3].trim());
                    int r = Integer.parseInt(d[4].trim());
                    if (d.length == 5 && !c.isEmpty() && !n.isEmpty() && p >= 0 && q >= 0 && r >= 0
                            && findCode(c) == -1) put(c, n, p, q, r);
                    else bad++;
                } catch (Exception e) { bad++; }
            }
            in.close();
        } catch (IOException e) { }
        if (bad > 0) System.out.println("Skipped " + bad + " damaged line(s) in products.txt.");
        // defaults are loaded only on a first run (no file yet)
        if (!fileExists && count == 0) {
            String[] n = {"Rice","Sugar","Flour","Milk","Bread","Eggs","Tea","Coffee","Salt","Oil",
                          "Soap","Shampoo","Biscuits","Juice","Water","Chips","Pasta","Lentils","Butter","Cheese"};
            int[] p = {25000,15000,12000,25000,15000,30000,80000,150000,5000,55000,
                       12000,25000,10000,20000,5000,30000,18000,25000,30000,45000};
            int[] s = {50,40,30,8,6,45,35,20,60,25,40,15,50,30,70,9,28,33,5,22};
            int[] r = {10,10,10,10,10,12,8,5,15,10,8,5,10,10,20,10,6,8,6,5};
            for (int i = 0; i < 20; i++) put(String.format("P%02d", i + 1), n[i], p[i], s[i], r[i]);
            save();
        }
    }

    static void add() {
        System.out.print("Product code: ");
        String c = sc.nextLine().trim();
        if (c.isEmpty() || c.contains("|") || findCode(c) != -1) {
            System.out.println("Code is empty, invalid or already exists.");
            return;
        }
        System.out.print("Product name: ");
        String n = sc.nextLine().trim();
        if (n.isEmpty() || n.contains("|")) {
            System.out.println("Invalid product name.");
            return;
        }
        int p = readPrice("Unit price in Rs: ");
        int q = readInt("Quantity: ");
        int r = readInt("Reorder level: ");
        if (q < 0 || r < 0) {
            System.out.println("Quantity and reorder level cannot be negative.");
            return;
        }
        put(c, n, p, q, r);
        adj += q;
        save();
        System.out.println("Product added.");
    }

    static void view() {
        System.out.printf("%-8s %-12s %-12s %-8s %-8s%n", "Code", "Name", "Price (Rs)", "Stock", "Reorder");
        for (int i = 0; i < count; i++)
            System.out.printf("%-8s %-12s %-12.2f %-8d %-8d%n", code[i], name[i], price[i] / 100.0, stock[i], reorder[i]);
    }

   static void update() {
    System.out.print("Enter product code: ");
    String c = sc.nextLine().trim();

    int i = findCode(c);

    if (i == -1) {
        System.out.println("Product not found.");
        return;
    }

    System.out.println("1. Update Name");
    System.out.println("2. Update Price");
    System.out.println("3. Update Quantity");
    System.out.println("4. Update Reorder Level");

    int choice = readInt("Choose option: ");

    switch (choice) {
        case 1: {
            System.out.print("Enter new name: ");
            String n = sc.nextLine().trim();
            if (n.isEmpty() || n.contains("|")) {
                System.out.println("Invalid product name.");
                return;
            }
            name[i] = n;
            break;
        }

        case 2:
            price[i] = readPrice("Enter new price: ");
            break;

        case 3: {
            int q = readInt("Enter new quantity: ");
            if (q < 0) {
                System.out.println("Quantity cannot be negative.");
                return;
            }
            adj += q - stock[i];
            stock[i] = q;
            break;
        }

        case 4: {
            int r = readInt("Enter new reorder level: ");
            if (r < 0) {
                System.out.println("Reorder level cannot be negative.");
                return;
            }
            reorder[i] = r;
            break;
        }

        default:
            System.out.println("Invalid choice.");
            return;
    }

    save();
    System.out.println("Product updated successfully.");
}

    static void remove() {
        System.out.print("Enter product code: ");
        int i = findCode(sc.nextLine().trim());
        if (i == -1) {
            System.out.println("Product not found.");
            return;
        }
        adj -= stock[i];
        for (int j = i; j < count - 1; j++) {
            code[j] = code[j + 1]; name[j] = name[j + 1]; price[j] = price[j + 1];
            stock[j] = stock[j + 1]; reorder[j] = reorder[j + 1];
        }
        count--;
        save();
        System.out.println("Product removed.");
    }

    static void search() {
        System.out.print("Enter product code or part of its name: ");
        String s = sc.nextLine().trim().toLowerCase();
        boolean found = false;
        for (int i = 0; i < count; i++)
            if (!s.isEmpty() && (code[i].equalsIgnoreCase(s) || name[i].toLowerCase().contains(s))) {
                System.out.printf("%s | %s | Rs. %.2f | Stock: %d | Reorder: %d%n",
                        code[i], name[i], price[i] / 100.0, stock[i], reorder[i]);
                found = true;
            }
        if (found==false) System.out.println("Product not found.");
    }

    static void bill() {

    int[] bi = new int[count];
    int[] bq = new int[count];
    int n = 0;

    while (true) {

        System.out.print("Enter product code (0 to finish): ");
        String c = sc.nextLine().trim();

        if (c.equals("0")) {
            break;
        }

        int i = findCode(c);

        if (i == -1) {
            System.out.println("Product not found.");
            continue;
        }

        int q = readInt("Enter quantity: ");

        if (q <= 0) {
            System.out.println("Invalid quantity.");
            continue;
        }

        int j = 0;

        while (j < n && bi[j] != i) {
            j++;
        }

        int available = stock[i];

        if (j < n) {
            available = available - bq[j];
        }

        if (q > available) {
            System.out.println("Not enough stock.");
            continue;
        }

        if (j == n) {
            bi[n] = i;
            n++;
        }

        bq[j] = bq[j] + q;

        System.out.println("Item added.");
    }

    if (n == 0) {
        System.out.println("No items in bill.");
        return;
    }

    // all bill amounts are in paisa (long) so they stay exact
    long subtotal = 0;

    for (int j = 0; j < n; j++) {
        subtotal += (long) price[bi[j]] * bq[j];
    }

    long discount = 0;

    if (subtotal >= 100000) {
        discount = subtotal * 5 / 100;
    }

    long total = subtotal - discount;

    System.out.println("\n ========== RECEIPT ==========");

    for (int j = 0; j < n; j++) {

        int i = bi[j];

        System.out.println("Product: " + name[i]);
        System.out.printf("Price: Rs. %.2f%n", price[i] / 100.0);
        System.out.println("Quantity: " + bq[j]);
        System.out.printf("Total: Rs. %.2f%n", price[i] * (long) bq[j] / 100.0);

        System.out.println("-----------------------------");
    }

    System.out.printf("Subtotal: Rs. %.2f%n", subtotal / 100.0);
    System.out.printf("Discount: Rs. %.2f%n", discount / 100.0);
    System.out.printf("Final Total: Rs. %.2f%n", total / 100.0);

    try {

        PrintWriter w = new PrintWriter(
                new FileWriter("transactions.txt", true));

        w.println("BILL");

        for (int j = 0; j < n; j++) {

            int i = bi[j];

            w.println(code[i] + "|" + name[i] + "|" +
                    bq[j] + "|" + price[i] + "|" +
                    price[i] * (long) bq[j]);
        }

        w.println("SUBTOTAL|" + subtotal);
        w.println("DISCOUNT|" + discount);
        w.println("FINAL|" + total);
        w.println("END");

        w.close();

    } catch (IOException e) {
        System.out.println("Error saving bill.");
        return;
    }

    for (int j = 0; j < n; j++) {

        int i = bi[j];

        stock[i] = stock[i] - bq[j];

        sold = sold + bq[j];
    }

    sales = sales + total;

    save();

    System.out.println("Sale completed successfully.");
}

    // urgency = stock / (reorder level + 1); the lowest value is the most urgent
    static double urgency(int i) {
        return stock[i] / (reorder[i] + 1.0);
    }

    static void reorderReport() {
        int[] lowStockItems = new int[count];
        int totalLow = 0;

        // 1. Collect all products that are at or below their reorder level
        for (int i = 0; i < count; i++) {
            if (stock[i] <= reorder[i]) {
                lowStockItems[totalLow] = i;
                totalLow++;
            }
        }

        System.out.println("\n===== REORDER REPORT (most urgent first) =====");

        // If nothing needs reordering, stop here
        if (totalLow == 0) {
            System.out.println("No products need reordering.");
            return;
        }

        // 2. Sort from lowest urgency score (most urgent) to highest
        for (int i = 0; i < totalLow - 1; i++) {
            for (int j = i + 1; j < totalLow; j++) {
                int first = lowStockItems[i];
                int second = lowStockItems[j];

                if (urgency(second) < urgency(first)) {
                    lowStockItems[i] = second;
                    lowStockItems[j] = first;
                }
            }
        }

        // 3. Print the sorted list
        for (int i = 0; i < totalLow; i++) {
            int index = lowStockItems[i];
            System.out.println((i + 1) + ". " + code[index] + " | " + name[index] +
                    " | Stock: " + stock[index] +
                    " | Reorder level: " + reorder[index]);
        }
    }

    static void endDay() {
        long close = total(), expected = open + adj - sold;
        System.out.println("\n===== END-OF-DAY SUMMARY =====");
        System.out.printf("Total sales: Rs. %.2f%n", sales / 100.0);
        System.out.println("Items sold: " + sold);
        System.out.println("Opening stock (units): " + open);
        System.out.println("Stock adjustments (units): " + adj);
        System.out.println("Expected closing stock: " + expected);
        System.out.println("Actual closing stock: " + close);
        System.out.println(close == expected ? "Reconciliation: OK" : "Reconciliation: MISMATCH");
    }
}
