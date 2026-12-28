package com.omochashop.model;

import com.omochashop.event.ShopEvent;
import com.omochashop.event.ShopEventType;
import com.omochashop.event.ShopListener;
import com.omochashop.exception.OutOfStockException;
import com.omochashop.exception.ShopException;
import com.omochashop.io.FileManager;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Main manager class for OmochaShop. Manages toys, customers, sales, files, and listeners.
 */
public class OmochaShop {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String name;
    private final String dataFolder;
    private final ArrayList<Toy> toys = new ArrayList<>();
    private final ArrayList<Customer> customers = new ArrayList<>();
    private final ArrayList<Sale> sales = new ArrayList<>();
    private final HashSet<String> usedIds = new HashSet<>();
    private final ArrayList<ShopListener> listeners = new ArrayList<>();

    public OmochaShop(String name, String dataFolder) {
        this.name = name;
        this.dataFolder = dataFolder;
    }

    /** Registers a listener to get notified on shop updates. */
    public void addListener(ShopListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    private <T> void fireEvent(ShopEventType type, T item) {
        ShopEvent<T> event = new ShopEvent<>(type, item);
        for (ShopListener listener : listeners) {
            listener.shopChanged(event);
        }
    }

    /** Adds a toy if its ID is not already used. */ 
    public void addToy(Toy toy) throws ShopException {
        if (toy == null) {
            throw new ShopException("Toy cannot be null.");
        }
        reserveId(toy.getId());
        toys.add(toy);
        fireEvent(ShopEventType.ADDED, toy);
    }

    /** Adds a customer if their ID is not already used. */
    public void addCustomer(Customer customer) throws ShopException {
        if (customer == null) {
            throw new ShopException("Customer cannot be null.");
        }
        reserveId(customer.getId());
        customers.add(customer);
        fireEvent(ShopEventType.ADDED, customer);
    }

    private void reserveId(String id) throws ShopException {
        if (!usedIds.add(id)) {
            throw new ShopException("The ID " + id + " is already used.");
        }
    }

    /** Removes a toy as long as it has no recorded sales. */
    public void removeToy(Toy toy) throws ShopException {
        if (toy == null) {
            throw new ShopException("Please select a toy.");
        }
        if (findFirst(sales, s -> s.getToy().equals(toy)) != null) {
            throw new ShopException(toy.getName() + " has sales, so it cannot be deleted.");
        }
        if (!toys.remove(toy)) {
            throw new ShopException("This toy is not in the shop.");
        }
        usedIds.remove(toy.getId());
        fireEvent(ShopEventType.REMOVED, toy);
    }

    /** Removes a customer as long as they have no recorded sales. */
    public void removeCustomer(Customer customer) throws ShopException {
        if (customer == null) {
            throw new ShopException("Please select a customer.");
        }
        if (findFirst(sales, s -> s.getCustomer().equals(customer)) != null) {
            throw new ShopException(customer.getName() + " has sales, so they cannot be deleted.");
        }
        if (!customers.remove(customer)) {
            throw new ShopException("This customer is not in the shop.");
        }
        usedIds.remove(customer.getId());
        fireEvent(ShopEventType.REMOVED, customer);
    }

    /** Returns the first item in a list matching the given condition, or null. */
    public static <T> T findFirst(ArrayList<T> list, Predicate<T> condition) {
        for (T item : list) {
            if (condition.test(item)) {
                return item;
            }
        }
        return null;
    }

    /** Finds a toy by ID. */
    public Toy findToy(String id) {
        if (id == null) {
            return null;
        }
        String target = id.trim();
        return findFirst(toys, t -> t.getId().equalsIgnoreCase(target));
    }

    /** Finds a customer by ID. */
    public Customer findCustomer(String id) {
        if (id == null) {
            return null;
        }
        String target = id.trim();
        return findFirst(customers, c -> c.getId().equalsIgnoreCase(target));
    }

    /** Filters toys by text and sorts them by Name, Price, Stock, or ID. */
    public Toy[] searchToys(String text, String sortBy) {
        String wanted = (text == null) ? "" : text.trim().toLowerCase(Locale.ENGLISH);
        String order = (sortBy == null) ? "ID" : sortBy;

        ArrayList<Toy> result = new ArrayList<>();
        for (Toy toy : toys) {
            String combined = (toy.getId() + " " + toy.getName() + " " + toy.getCategory())
                    .toLowerCase(Locale.ENGLISH);
            if (combined.contains(wanted)) {
                result.add(toy);
            }
        }

        if (order.equals("Name")) {
            result.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        } else if (order.equals("Price")) {
            result.sort((a, b) -> Double.compare(a.getFinalPrice(), b.getFinalPrice()));
        } else if (order.equals("Stock")) {
            result.sort((a, b) -> Integer.compare(a.getStock(), b.getStock()));
        } else {
            Collections.sort(result);
        }
        return result.toArray(new Toy[0]);
    }

    public Customer[] getCustomers() {
        return customers.toArray(new Customer[0]);
    }

    /** Updates a toy's stock and notifies listeners. */
    public void updateStock(Toy toy, int amount) throws ShopException {
        if (toy == null) {
            throw new ShopException("Please select a toy.");
        }
        toy.changeStock(amount);
        fireEvent(ShopEventType.UPDATED, toy);
    }

    /** Sells one unit of a toy to a customer and records the sale. */
    public Sale sellToy(Customer customer, Toy toy) throws ShopException {
        if (customer == null || toy == null || !customers.contains(customer) || !toys.contains(toy)) {
            throw new ShopException("Please choose a customer and a toy from the shop.");
        }
        if (!toy.isInStock()) {
            throw new OutOfStockException(toy.getName());
        }
        toy.changeStock(-1);
        double paid = toy.getFinalPrice();
        customer.addPointsFor(paid);

        String now = LocalDateTime.now().format(DATE_FORMAT);
        Sale sale = new Sale(customer, toy, paid, now);
        sales.add(sale);
        fireEvent(ShopEventType.SOLD, sale);
        return sale;
    }

    /** Calculates total revenue from all sales. */
    public double calculateRevenue() {
        double total = 0;
        for (Sale sale : sales) {
            total += sale.getPaid();
        }
        return Math.round(total * 100) / 100.0;
    }

    /** Counts how many sellable items currently have stock. */
    public int countAvailable() {
        int count = 0;
        for (Sellable item : toys) {
            if (item.isInStock()) {
                count++;
            }
        }
        return count;
    }

    /** Builds a text report of the shop and its sales history. */
    public String displayReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== ").append(name).append(" Report =====\n");
        sb.append("Toys: ").append(toys.size()).append(" (").append(countAvailable()).append(" in stock)\n");
        sb.append("Customers: ").append(customers.size()).append("\n");
        sb.append("Sales: ").append(sales.size()).append("\n");
        sb.append(String.format(Locale.ENGLISH, "Revenue: $%.2f\n", calculateRevenue()));
        sb.append("Toy objects created since start: ").append(Toy.getCreatedCount()).append("\n\n");
        for (Sale sale : sales) {
            sb.append(sale).append("\n");
        }
        return sb.toString();
    }

    public String getName() {
        return name;
    }

    /** Saves toys, customers, and sales to text files. */
    public void save() throws IOException {
        ArrayList<String> toyLines = new ArrayList<>();
        toys.forEach(t -> toyLines.add(t.toFileLine()));
        FileManager.writeLines(dataFolder + "/toys.txt", toyLines);

        ArrayList<String> customerLines = new ArrayList<>();
        customers.forEach(c -> customerLines.add(c.toFileLine()));
        FileManager.writeLines(dataFolder + "/customers.txt", customerLines);

        ArrayList<String> saleLines = new ArrayList<>();
        sales.forEach(s -> saleLines.add(s.toFileLine()));
        FileManager.writeLines(dataFolder + "/sales.txt", saleLines);
    }

    /** Loads toys, customers, and sales from text files, skipping bad lines. */
    public String load() throws IOException {
        StringBuilder problems = new StringBuilder();

        for (String line : FileManager.readLines(dataFolder + "/toys.txt")) {
            try {
                addToy(FileManager.parseToy(line));
            } catch (ShopException e) {
                problems.append(line).append("  ->  ").append(e.getMessage()).append("\n");
            }
        }
        for (String line : FileManager.readLines(dataFolder + "/customers.txt")) {
            try {
                addCustomer(FileManager.parseCustomer(line));
            } catch (ShopException e) {
                problems.append(line).append("  ->  ").append(e.getMessage()).append("\n");
            }
        }
        for (String line : FileManager.readLines(dataFolder + "/sales.txt")) {
            try {
                loadSale(line);
            } catch (ShopException e) {
                problems.append(line).append("  ->  ").append(e.getMessage()).append("\n");
            }
        }
        return problems.toString();
    }

    private void loadSale(String line) throws ShopException {
        String[] parts = FileManager.splitLine(line, 4);
        Customer customer = findCustomer(parts[1]);
        Toy toy = findToy(parts[2]);
        if (customer == null || toy == null) {
            throw new ShopException("The customer or toy of this sale does not exist.");
        }
        double paid = FileManager.parseNumber(parts[3]);
        sales.add(new Sale(customer, toy, paid, parts[0]));
    }
}
