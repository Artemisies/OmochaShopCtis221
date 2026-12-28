package com.omochashop.io;

import com.omochashop.exception.ShopException;
import com.omochashop.model.Customer;
import com.omochashop.model.LPS;
import com.omochashop.model.SylvanianFamilies;
import com.omochashop.model.Toy;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Reads, writes, and parses semicolon-separated data files.
 */
public final class FileManager {

    private FileManager() {
    }

    /** Reads non-empty, non-comment lines from a text file. */
    public static ArrayList<String> readLines(String fileName) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) {
            return lines;
        }
        try (Scanner sc = new Scanner(file, "UTF-8")) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    lines.add(line);
                }
            }
        }
        return lines;
    }

    /** Writes lines to a text file, creating parent folders if needed. */
    public static void writeLines(String fileName, ArrayList<String> lines) throws IOException {
        File file = new File(fileName);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
            for (String line : lines) {
                out.println(line);
            }
        }
    }

    /** Splits a line by semicolon and verifies the expected field count. */
    public static String[] splitLine(String line, int fieldCount) throws ShopException {
        String[] parts = line.split(";");
        if (parts.length != fieldCount) {
            throw new ShopException("Expected " + fieldCount + " fields but found " + parts.length + ".");
        }
        return parts;
    }

    /** Parses one line from toys.txt into an LPS or SylvanianFamilies object. */
    public static Toy parseToy(String line) throws ShopException {
        String[] parts = splitLine(line, 7);
        double price = parseNumber(parts[3]);
        int stock = parseWholeNumber(parts[4]);
        boolean flag = Boolean.parseBoolean(parts[6].trim());

        if (parts[0].equals("LPS")) {
            return new LPS(parts[1], parts[2], price, stock, parts[5], flag);
        }
        if (parts[0].equals("SYLVANIAN")) {
            return new SylvanianFamilies(parts[1], parts[2], price, stock, parts[5], flag);
        }
        throw new ShopException("Unknown toy code: " + parts[0]);
    }

    /** Parses one line from customers.txt into a Customer object. */
    public static Customer parseCustomer(String line) throws ShopException {
        String[] parts = splitLine(line, 4);
        int points = parseWholeNumber(parts[3]);
        return new Customer(parts[0], parts[1], parts[2], points);
    }

    public static double parseNumber(String text) throws ShopException {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new ShopException("Not a valid number: " + text);
        }
    }

    public static int parseWholeNumber(String text) throws ShopException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ShopException("Not a valid whole number: " + text);
        }
    }
}
