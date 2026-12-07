package dataservice.decorator;

import dataservice.core.InMemoryDataService;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationDataServiceDecoratorTest {
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "   ", "\t\n"})
    void rejectsInvalidKeysBeforeCallingDelegate(String key) {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);

        if (key == null) {
            assertThrows(NullPointerException.class, () -> service.findDataByKey(key));
            assertThrows(NullPointerException.class, () -> service.saveData(key, "value"));
            assertThrows(NullPointerException.class, () -> service.deleteData(key));
        } else {
            assertThrows(IllegalArgumentException.class, () -> service.findDataByKey(key));
            assertThrows(IllegalArgumentException.class, () -> service.saveData(key, "value"));
            assertThrows(IllegalArgumentException.class, () -> service.deleteData(key));
        }

        assertEquals(0, delegate.findCalls);
        assertEquals(0, delegate.saveCalls);
        assertEquals(0, delegate.deleteCalls);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "   ", "\t\n"})
    void rejectsInvalidValuesBeforeCallingDelegate(String data) {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);

        if (data == null) {
            assertThrows(NullPointerException.class, () -> service.saveData("key", data));
        } else {
            assertThrows(IllegalArgumentException.class, () -> service.saveData("key", data));
        }

        assertEquals(0, delegate.saveCalls);
    }

    @Test
    void acceptsValueWithExactlyOneThousandCharacters() {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);
        String data = "a".repeat(1000);

        service.saveData("key", data);

        assertEquals(1, delegate.saveCalls);
        assertEquals(data, service.findDataByKey("key").orElseThrow());
    }

    @Test
    void rejectsValueLongerThanOneThousandCharacters() {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);

        assertThrows(IllegalArgumentException.class, () -> service.saveData("key", "a".repeat(1001)));
        assertEquals(0, delegate.saveCalls);
    }
}
