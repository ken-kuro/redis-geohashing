package com.example.redis.geo.model;

/**
 * Enum representing distance units for geospatial operations.
 * Compatible with Jedis 3.x redis.clients.jedis.GeoUnit.
 */
public enum GeoDistanceUnit {
    METERS("m"),
    KILOMETERS("km"),
    MILES("mi"),
    FEET("ft");

    private final String unit;

    GeoDistanceUnit(String unit) {
        this.unit = unit;
    }

    public String getUnit() {
        return unit;
    }
    
    /**
     * Convert to Jedis GeoUnit for API calls.
     * Uses reflection-free approach compatible with Jedis 3.x.
     */
    public redis.clients.jedis.GeoUnit toJedisGeoUnit() {
        switch (this) {
            case METERS: return redis.clients.jedis.GeoUnit.M;
            case KILOMETERS: return redis.clients.jedis.GeoUnit.KM;
            case MILES: return redis.clients.jedis.GeoUnit.MI;
            case FEET: return redis.clients.jedis.GeoUnit.FT;
            default: throw new IllegalStateException("Unknown unit: " + this);
        }
    }
}
