package service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class FeeCalculatorTest {

    @Test
    void testCalculateFee() {
        assertEquals(0.99, FeeCalculator.feeFor(new model.Single("Test Single", LocalDate.now(), new ArrayList<>())));
        assertEquals(2.99, FeeCalculator.feeFor(new model.EP("Test EP", LocalDate.now(), new ArrayList<>())));
        assertEquals(9.99, FeeCalculator.feeFor(new model.Album("Test Album", LocalDate.now(), new ArrayList<>())));
    }
}