package dataservice.event;

import dataservice.core.InMemoryDataService;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObservableDataServiceDecoratorTest {
    @Test
    void addsRemovesAndRejectsDuplicateListenerInstances() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new InMemoryDataService());
        DataServiceListener listener = event -> { };

        assertTrue(service.addListener(listener));
        assertFalse(service.addListener(listener));
        assertTrue(service.removeListener(listener));
        assertFalse(service.removeListener(listener));
        assertThrows(NullPointerException.class, () -> service.addListener(null));
        assertThrows(NullPointerException.class, () -> service.removeListener(null));
    }

    @Test
    void publishesCorrectEventsOnlyForSuccessfulMutations() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new InMemoryDataService());
        List<DataEvent> events = new ArrayList<>();
        service.addListener(events::add);

        assertEquals(Optional.empty(), service.findDataByKey("key"));
        service.saveData("key", "value");
        assertFalse(service.deleteData("missing"));
        assertTrue(service.deleteData("key"));

        assertEquals(List.of(
                new DataEvent(DataOperation.SAVED, "key", Optional.of("value")),
                new DataEvent(DataOperation.DELETED, "key", Optional.empty())
        ), events);
    }

    @Test
    void notifiesListenersInRegistrationOrderUsingSnapshot() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new InMemoryDataService());
        List<String> notifications = new ArrayList<>();
        DataServiceListener second = event -> notifications.add("second");
        DataServiceListener third = event -> notifications.add("third");
        DataServiceListener first = event -> {
            notifications.add("first");
            service.removeListener(second);
            service.addListener(third);
        };

        service.addListener(first);
        service.addListener(second);
        service.saveData("first-key", "value");
        assertEquals(List.of("first", "second"), notifications);

        notifications.clear();
        service.saveData("second-key", "value");
        assertEquals(List.of("first", "third"), notifications);
    }

    @Test
    void listenerExceptionStopsCurrentNotificationAndIsPropagated() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new InMemoryDataService());
        RuntimeException failure = new IllegalStateException("listener failure");
        List<String> notifications = new ArrayList<>();
        service.addListener(event -> {
            throw failure;
        });
        service.addListener(event -> notifications.add("last"));

        RuntimeException actual = assertThrows(RuntimeException.class, () -> service.saveData("key", "value"));

        assertTrue(actual == failure);
        assertEquals(List.of(), notifications);
    }

    @Test
    void delegateExceptionsDoNotPublishEvents() {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(delegate);
        List<DataEvent> events = new ArrayList<>();
        service.addListener(events::add);
        RuntimeException failure = new IllegalStateException("delegate failure");
        delegate.saveFailure = failure;
        delegate.deleteFailure = failure;

        RuntimeException saveException = assertThrows(RuntimeException.class,
                () -> service.saveData("key", "value"));
        RuntimeException deleteException = assertThrows(RuntimeException.class,
                () -> service.deleteData("key"));

        assertTrue(saveException == failure);
        assertTrue(deleteException == failure);
        assertEquals(List.of(), events);
    }

    @Test
    void dataEventRejectsNullComponents() {
        assertThrows(NullPointerException.class, () -> new DataEvent(null, "key", Optional.empty()));
        assertThrows(NullPointerException.class, () -> new DataEvent(DataOperation.SAVED, null, Optional.empty()));
        assertThrows(NullPointerException.class, () -> new DataEvent(DataOperation.SAVED, "key", null));
    }
}
