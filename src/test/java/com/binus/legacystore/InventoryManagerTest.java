package com.binus.legacystore;

import com.binus.legacystore.model.*;
import com.binus.legacystore.service.*;

import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class InventoryManagerTest {

    @Test
    void stockOperations_updateAndReportStock() {
        Product laptop = new Product(101, "Laptop", 1_000_000, 1, 2.0, 10);
        InventoryManager inventory = new InventoryManager(Collections.singletonList(laptop));

        assertTrue(inventory.isInStock(101, 5));
        assertFalse(inventory.isInStock(101, 20));
        assertFalse(inventory.isInStock(999, 1));

        inventory.reduceStock(101, 3);
        assertEquals(7, inventory.getStockLevel(101));

        inventory.restoreStock(101, 2);
        assertEquals(9, inventory.getStockLevel(101));

        assertEquals(0, inventory.getStockLevel(999));
    }
}