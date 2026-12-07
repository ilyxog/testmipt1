package dataservice.core;

import dataservice.api.DataService;
import dataservice.decorator.DataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryDataServiceTest {
    @Test
    void savesReplacesFindsAndDeletesValues() {
        DataService service = new InMemoryDataService();

        assertEquals(Optional.empty(), service.findDataByKey("key"));
        service.saveData("key", "first");
        assertEquals(Optional.of("first"), service.findDataByKey("key"));
        service.saveData("key", "second");
        assertEquals(Optional.of("second"), service.findDataByKey("key"));
        assertTrue(service.deleteData("key"));
        assertEquals(Optional.empty(), service.findDataByKey("key"));
        assertFalse(service.deleteData("key"));
    }

    @Test
    void rejectsNullKeysAndValues() {
        DataService service = new InMemoryDataService();

        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> service.saveData(null, "value"));
        assertThrows(NullPointerException.class, () -> service.saveData("key", null));
        assertThrows(NullPointerException.class, () -> service.deleteData(null));
    }

    @Test
    void eachInstanceHasItsOwnStorage() {
        DataService first = new InMemoryDataService();
        DataService second = new InMemoryDataService();

        first.saveData("key", "value");

        assertEquals(Optional.of("value"), first.findDataByKey("key"));
        assertEquals(Optional.empty(), second.findDataByKey("key"));
    }

    @Test
    void decoratorRejectsNullDelegate() {
        assertThrows(NullPointerException.class, () -> new DataServiceDecorator(null) {
            @Override
            public Optional<String> findDataByKey(String key) {
                return Optional.empty();
            }

            @Override
            public void saveData(String key, String data) {
            }

            @Override
            public boolean deleteData(String key) {
                return false;
            }
        });
    }
}
