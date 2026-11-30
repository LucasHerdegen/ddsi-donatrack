package com.donatrack.serviciologistica.grpc;

/**
 * Geospatial coordinate sanitizer and boundary validator according to WGS84 standards
 * and IEEE 754 floating-point safety.
 */
public final class CoordinateSanitizer {

    public static final double MIN_LATITUDE = -90.0;
    public static final double MAX_LATITUDE = 90.0;
    public static final double MIN_LONGITUDE = -180.0;
    public static final double MAX_LONGITUDE = 180.0;

    private CoordinateSanitizer() {
        // Utility class
    }

    /**
     * Validates whether a coordinate pair is finite and within WGS84 bounds.
     *
     * @param latitud  latitude in decimal degrees
     * @param longitud longitude in decimal degrees
     * @return true if valid and finite, false otherwise
     */
    public static boolean isValid(double latitud, double longitud) {
        if (!Double.isFinite(latitud) || !Double.isFinite(longitud)) {
            return false;
        }
        return latitud >= MIN_LATITUDE && latitud <= MAX_LATITUDE
                && longitud >= MIN_LONGITUDE && longitud <= MAX_LONGITUDE;
    }

    /**
     * Clamps latitude to [-90.0, 90.0], returning 0.0 for non-finite values (NaN, ±Infinity).
     *
     * @param latitud input latitude
     * @return clamped valid latitude
     */
    public static double sanitizeLatitud(double latitud) {
        if (!Double.isFinite(latitud)) {
            return 0.0;
        }
        if (latitud < MIN_LATITUDE) return MIN_LATITUDE;
        if (latitud > MAX_LATITUDE) return MAX_LATITUDE;
        return latitud;
    }

    /**
     * Clamps longitude to [-180.0, 180.0], returning 0.0 for non-finite values (NaN, ±Infinity).
     *
     * @param longitud input longitude
     * @return clamped valid longitude
     */
    public static double sanitizeLongitud(double longitud) {
        if (!Double.isFinite(longitud)) {
            return 0.0;
        }
        if (longitud < MIN_LONGITUDE) return MIN_LONGITUDE;
        if (longitud > MAX_LONGITUDE) return MAX_LONGITUDE;
        return longitud;
    }
}
