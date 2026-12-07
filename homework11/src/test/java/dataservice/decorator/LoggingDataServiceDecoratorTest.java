package dataservice.decorator;

import dataservice.core.InMemoryDataService;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoggingDataServiceDecoratorTest {
    @Test
    void writesExactMessagesForAllOperations() {
        List<String> messages = new ArrayList<>();
        LoggingDataServiceDecorator service = new LoggingDataServiceDecorator(
                new InMemoryDataService(),
                messages::add
        );

        service.findDataByKey("missing");
        service.saveData("key", "value");
        service.findDataByKey("key");
        service.deleteData("key");
        service.deleteData("key");

        assertEquals(List.of(
                "find key=missing found=false",
                "save key=key",
                "find key=key found=true",
                "delete key=key deleted=true",
                "delete key=key deleted=false"
        ), messages);
    }

    @Test
    void doesNotLogWhenDelegateThrows() {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        List<String> messages = new ArrayList<>();
        LoggingDataServiceDecorator service = new LoggingDataServiceDecorator(delegate, messages::add);
        RuntimeException failure = new IllegalStateException("failure");
        delegate.findFailure = failure;
        delegate.saveFailure = failure;
        delegate.deleteFailure = failure;

        assertSame(failure, assertThrows(RuntimeException.class, () -> service.findDataByKey("key")));
        assertSame(failure, assertThrows(RuntimeException.class, () -> service.saveData("key", "value")));
        assertSame(failure, assertThrows(RuntimeException.class, () -> service.deleteData("key")));

        assertEquals(List.of(), messages);
    }

    @Test
    void rejectsNullSink() {
        assertThrows(NullPointerException.class, () ->
                new LoggingDataServiceDecorator(new InMemoryDataService(), null));
    }
}
