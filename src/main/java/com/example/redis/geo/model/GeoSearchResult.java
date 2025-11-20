package com.example.redis.geo.model;

/**
 * Represents a result from a geospatial search operation.
 * Contains the member name, coordinates, and distance from the search point.
 */
public class GeoSearchResult {
    private final String member;
    private final GeoCoordinate coordinate;
    private final Double distance;

    public GeoSearchResult(String member, GeoCoordinate coordinate, Double distance) {
        this.member = member;
        this.coordinate = coordinate;
        this.distance = distance;
    }

    public String getMember() {
        return member;
    }

    public GeoCoordinate getCoordinate() {
        return coordinate;
    }

    public Double getDistance() {
        return distance;
    }

    @Override
    public String toString() {
        return "GeoSearchResult{" +
                "member='" + member + '\'' +
                ", coordinate=" + coordinate +
                ", distance=" + distance +
                '}';
    }
}
