package com.omochashop.model;

import static org.junit.jupiter.api.Assertions.*;

import com.omochashop.event.ShopEventType;
import com.omochashop.exception.OutOfStockException;
import com.omochashop.exception.ShopException;
import com.omochashop.io.FileManager;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * JUnit 5 tests for OmochaShop business logic.
 */
class OmochaShopTest {

    @TempDir
    Path folder;

    private OmochaShop shop;
    private Toy cat;
    private Toy rabbit;
    private Customer elif;

    @BeforeEach
    void setUp() throws ShopException {
        shop = new OmochaShop("Test Shop", folder.toString());
        cat = new LPS("LPS-1", "Cat", 20.00, 1, "Cat", true);
        rabbit = new SylvanianFamilies("SYL-1", "Rabbit Family", 50.00, 3, "Rabbit", false);
        elif = new Customer("C-1", "Elif", "elif@example.com", 95);
        shop.addToy(rabbit);
        shop.addToy(cat);
        shop.addCustomer(elif);
    }

    @Test
    void sellToyUpdatesStockPointsAndRevenue() throws ShopException {
        Sale sale = shop.sellToy(elif, cat);
        assertEquals(18.00, sale.getPaid(), 0.001);
        assertEquals(0, cat.getStock());
        assertEquals(105, elif.getPoints());
        assertEquals("Silver", elif.getTier());
        assertEquals(18.00, shop.calculateRevenue(), 0.001);
    }

    @Test
    void sellToyThrowsWhenOutOfStock() throws ShopException {
        shop.sellToy(elif, cat);
        assertThrows(OutOfStockException.class, () -> shop.sellToy(elif, cat));
        assertEquals(18.00, shop.calculateRevenue(), 0.001);
    }

    @Test
    void sellToyRejectsNullInputs() {
        assertThrows(ShopException.class, () -> shop.sellToy(null, cat));
        assertThrows(ShopException.class, () -> shop.sellToy(elif, null));
        assertEquals(1, cat.getStock());
    }

    @Test
    void toyDiscountsWorkPerSubclass() throws ShopException {
        assertEquals(18.00, cat.getFinalPrice(), 0.001);
        assertEquals(44.00, rabbit.getFinalPrice(), 0.001);
        assertEquals(19.00, new LPS("A", "Dog", 20, 1, "Dog", false).getFinalPrice(), 0.001);
        assertEquals(47.50, new SylvanianFamilies("B", "Bear", 50, 1, "Bear", true).getFinalPrice(), 0.001);
    }

    @Test
    void invalidToyInputsAreRejected() {
        assertThrows(ShopException.class, () -> new LPS("", "Cat", 10, 1, "Cat", true));
        assertThrows(ShopException.class, () -> new LPS("X", "Cat; Limited", 10, 1, "Cat", true));
        assertThrows(ShopException.class, () -> new LPS("X", "Cat", -1, 1, "Cat", true));
        assertThrows(ShopException.class, () -> new LPS("X", "Cat", Double.NaN, 1, "Cat", true));
        assertThrows(ShopException.class, () -> new LPS("X", "Cat", 10, -1, "Cat", true));
    }

    @Test
    void duplicateIdIsRejected() {
        assertThrows(ShopException.class, () -> shop.addToy(new LPS("lps-1", "Copy", 5, 1, "Cat", true)));
        assertEquals(2, shop.searchToys("", "ID").length);
    }

    @Test
    void searchAndSortWork() {
        assertEquals(1, shop.searchToys("rabbit", "ID").length);
        assertEquals(0, shop.searchToys("dragon", "ID").length);
        assertArrayEquals(new Toy[] {cat, rabbit}, shop.searchToys("", "ID"));
        assertArrayEquals(new Toy[] {cat, rabbit}, shop.searchToys("", "Price"));
        assertArrayEquals(new Toy[] {cat, rabbit}, shop.searchToys("", "Stock"));
        assertNotNull(shop.findToy("syl-1"));
        assertNull(shop.findToy("nothing"));
        assertNull(shop.findToy(null));
    }

    @Test
    void stockCannotGoBelowZero() throws ShopException {
        shop.updateStock(rabbit, -3);
        assertEquals(0, rabbit.getStock());
        assertThrows(ShopException.class, () -> shop.updateStock(rabbit, -1));
    }

    @Test
    void deletedIdCanBeReused() throws ShopException {
        shop.removeToy(cat);
        assertNull(shop.findToy("LPS-1"));
        shop.addToy(new LPS("LPS-1", "New Cat", 5, 1, "Cat", true));
        assertNotNull(shop.findToy("LPS-1"));
    }

    @Test
    void soldToyOrCustomerCannotBeDeleted() throws ShopException {
        shop.sellToy(elif, cat);
        assertThrows(ShopException.class, () -> shop.removeToy(cat));
        assertThrows(ShopException.class, () -> shop.removeCustomer(elif));
    }

    @Test
    void listenerReceivesShopEvents() throws ShopException {
        ArrayList<ShopEventType> received = new ArrayList<>();
        shop.addListener(event -> received.add(event.getType()));

        shop.updateStock(cat, 5);
        shop.sellToy(elif, cat);
        shop.removeToy(rabbit);

        assertEquals(Arrays.asList(ShopEventType.UPDATED, ShopEventType.SOLD, ShopEventType.REMOVED), received);
    }

    @Test
    void saveAndLoadPreserveShopState() throws ShopException, IOException {
        shop.sellToy(elif, cat);
        shop.save();

        OmochaShop loaded = new OmochaShop("Loaded", folder.toString());
        assertEquals("", loaded.load());
        assertEquals(2, loaded.searchToys("", "ID").length);
        assertEquals(0, loaded.findToy("LPS-1").getStock());
        assertEquals(cat.getDetails(), loaded.findToy("LPS-1").getDetails());
        assertEquals(105, loaded.findCustomer("C-1").getPoints());
        assertEquals(18.00, loaded.calculateRevenue(), 0.001);
    }

    @Test
    void invalidFileLinesAreSkipped() throws IOException {
        ArrayList<String> lines = new ArrayList<>(Arrays.asList(
                "LPS;LPS-1;Cat;abc;1;Cat;true",
                "LPS;LPS-2;Cat; Limited;10.0;1;Cat;true",
                "LPS;LPS-3;Dog;10.0;1;Dog;true"
        ));
        FileManager.writeLines(folder.toString() + "/toys.txt", lines);

        OmochaShop loaded = new OmochaShop("Loaded", folder.toString());
        String problems = loaded.load();
        assertEquals(2, problems.split("\n").length);
        assertEquals(1, loaded.searchToys("", "ID").length);
    }

    @Test
    void nullOperationsThrowShopException() {
        assertThrows(ShopException.class, () -> shop.addToy(null));
        assertThrows(ShopException.class, () -> shop.addCustomer(null));
        assertThrows(ShopException.class, () -> shop.removeToy(null));
        assertThrows(ShopException.class, () -> shop.removeCustomer(null));
        assertThrows(ShopException.class, () -> shop.updateStock(null, 2));
    }
}
