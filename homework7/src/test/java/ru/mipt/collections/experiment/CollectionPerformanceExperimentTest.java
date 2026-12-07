package ru.mipt.collections.experiment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class CollectionPerformanceExperimentTest {
    @Test
    void experimentRuns() {
        assertDoesNotThrow(() -> CollectionPerformanceExperiment.main(new String[0]));
    }
}
