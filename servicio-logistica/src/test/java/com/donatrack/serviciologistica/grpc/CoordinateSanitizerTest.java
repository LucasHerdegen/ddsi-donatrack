package com.donatrack.serviciologistica.grpc;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoordinateSanitizerTest {

    @Test
    @DisplayName("Valid coordinates on equator and prime meridian")
    void testEquatorAndPrimeMeridian() {
        assertTrue(CoordinateSanitizer.isValid(0.0, 0.0));
    }

    @Test
    @DisplayName("Valid coordinates at North and South poles")
    void testPoles() {
        assertTrue(CoordinateSanitizer.isValid(90.0, 0.0));
        assertTrue(CoordinateSanitizer.isValid(-90.0, 0.0));
        assertTrue(CoordinateSanitizer.isValid(90.0, 180.0));
        assertTrue(CoordinateSanitizer.isValid(-90.0, -180.0));
    }

    @Test
    @DisplayName("Valid coordinates on antimeridian (±180 longitude)")
    void testAntimeridian() {
        assertTrue(CoordinateSanitizer.isValid(0.0, 180.0));
        assertTrue(CoordinateSanitizer.isValid(0.0, -180.0));
        assertTrue(CoordinateSanitizer.isValid(-34.6037, -58.3816));
    }

    @ParameterizedTest
    @ValueSource(doubles = {90.0001, 91.0, 180.0, -90.0001, -91.0, -999.0})
    @DisplayName("Invalid latitude outside [-90, 90] should be rejected")
    void testInvalidLatitude(double lat) {
        assertFalse(CoordinateSanitizer.isValid(lat, 0.0));
    }

    @ParameterizedTest
    @ValueSource(doubles = {180.0001, 181.0, 360.0, -180.0001, -181.0, -500.0})
    @DisplayName("Invalid longitude outside [-180, 180] should be rejected")
    void testInvalidLongitude(double lng) {
        assertFalse(CoordinateSanitizer.isValid(0.0, lng));
    }

    @Test
    @DisplayName("NaN coordinates must be rejected")
    void testNaNRejection() {
        assertFalse(CoordinateSanitizer.isValid(Double.NaN, 0.0));
        assertFalse(CoordinateSanitizer.isValid(0.0, Double.NaN));
        assertFalse(CoordinateSanitizer.isValid(Double.NaN, Double.NaN));
    }

    @Test
    @DisplayName("Infinite coordinates must be rejected")
    void testInfinityRejection() {
        assertFalse(CoordinateSanitizer.isValid(Double.POSITIVE_INFINITY, 0.0));
        assertFalse(CoordinateSanitizer.isValid(Double.NEGATIVE_INFINITY, 0.0));
        assertFalse(CoordinateSanitizer.isValid(0.0, Double.POSITIVE_INFINITY));
        assertFalse(CoordinateSanitizer.isValid(0.0, Double.NEGATIVE_INFINITY));
    }

    @ParameterizedTest
    @CsvSource({
            "95.0, 90.0",
            "-95.0, -90.0",
            "45.0, 45.0",
            "0.0, 0.0"
    })
    @DisplayName("sanitizeLatitud should clamp values within [-90, 90]")
    void testSanitizeLatitude(double input, double expected) {
        assertEquals(expected, CoordinateSanitizer.sanitizeLatitud(input), 1e-9);
    }

    @Test
    @DisplayName("sanitizeLatitud returns 0.0 for non-finite values")
    void testSanitizeLatitudeNonFinite() {
        assertEquals(0.0, CoordinateSanitizer.sanitizeLatitud(Double.NaN), 1e-9);
        assertEquals(0.0, CoordinateSanitizer.sanitizeLatitud(Double.POSITIVE_INFINITY), 1e-9);
        assertEquals(0.0, CoordinateSanitizer.sanitizeLatitud(Double.NEGATIVE_INFINITY), 1e-9);
    }

    @ParameterizedTest
    @CsvSource({
            "190.0, 180.0",
            "-200.0, -180.0",
            "-58.3816, -58.3816",
            "0.0, 0.0"
    })
    @DisplayName("sanitizeLongitud should clamp values within [-180, 180]")
    void testSanitizeLongitude(double input, double expected) {
        assertEquals(expected, CoordinateSanitizer.sanitizeLongitud(input), 1e-9);
    }

    @Test
    @DisplayName("sanitizeLongitud returns 0.0 for non-finite values")
    void testSanitizeLongitudeNonFinite() {
        assertEquals(0.0, CoordinateSanitizer.sanitizeLongitud(Double.NaN), 1e-9);
        assertEquals(0.0, CoordinateSanitizer.sanitizeLongitud(Double.POSITIVE_INFINITY), 1e-9);
        assertEquals(0.0, CoordinateSanitizer.sanitizeLongitud(Double.NEGATIVE_INFINITY), 1e-9);
    }
}
