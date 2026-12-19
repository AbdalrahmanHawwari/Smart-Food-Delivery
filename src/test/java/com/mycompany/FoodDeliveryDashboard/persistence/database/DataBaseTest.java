package com.mycompany.FoodDeliveryDashboard.persistence.database;

import com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Tests for {@link DataBase}. The database settings come from environment variables,
 * so each test only runs in the situation it describes.
 */
class DataBaseTest {

    @Test
    void missingCredentialsAreReported() {
        assumeTrue(System.getenv("FOOD_DB_USER") == null || System.getenv("FOOD_DB_PASSWORD") == null,
                "Skipped because database credentials are configured on this machine.");

        assertThrows(SQLException.class, DataBase::getConnection);
    }

    @Test
    void connectsToConfiguredTestDatabase() throws SQLException {
        TestDatabase.assumeAvailable();

        try (Connection connection = DataBase.getConnection()) {
            assertFalse(connection.isClosed());
        }
    }
}
