package com.example.redis.geo.example;

import com.example.redis.geo.RedisGeoHashingService;
import com.example.redis.geo.model.GeoCoordinate;
import com.example.redis.geo.model.GeoDistanceUnit;
import com.example.redis.geo.model.GeoSearchResult;
import redis.clients.jedis.Jedis;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Example demonstrating how to use the RedisGeoHashingService.
 * 
 * Prerequisites:
 * - Redis server running on localhost:6379
 * - Or update the connection parameters below
 */
public class LibraryUsageExample {

    public static void main(String[] args) {
        // Get Redis connection details from environment variables or use defaults
        String redisHost = System.getenv("REDIS_HOST");
        if (redisHost == null || redisHost.isEmpty()) {
            redisHost = "localhost";
        }
        
        String redisPortStr = System.getenv("REDIS_PORT");
        int redisPort = 6379;
        if (redisPortStr != null && !redisPortStr.isEmpty()) {
            try {
                redisPort = Integer.parseInt(redisPortStr);
            } catch (NumberFormatException e) {
                System.err.println("Invalid REDIS_PORT, using default 6379");
            }
        }
        
        System.out.println("Connecting to Redis at " + redisHost + ":" + redisPort);
        
        // Create Jedis connection
        Jedis jedis = new Jedis(redisHost, redisPort);
        
        try {
            // Create the service
            RedisGeoHashingService geoService = new RedisGeoHashingService(jedis);
            
            String key = "cities";
            
            // Clean up any existing data
            jedis.del(key);
            
            System.out.println("=== Redis Geohashing Library Demo ===\n");
            
            // 1. Add single location
            System.out.println("1. Adding single location:");
            geoService.addLocation(key, -122.4194, 37.7749, "San Francisco");
            System.out.println("   Added: San Francisco\n");
            
            // 2. Add multiple locations
            System.out.println("2. Adding multiple locations:");
            Map<String, GeoCoordinate> cities = new HashMap<String, GeoCoordinate>();
            cities.put("Los Angeles", new GeoCoordinate(-118.2437, 34.0522));
            cities.put("San Diego", new GeoCoordinate(-117.1611, 32.7157));
            cities.put("San Jose", new GeoCoordinate(-121.8863, 37.3382));
            cities.put("Sacramento", new GeoCoordinate(-121.4944, 38.5816));
            cities.put("Oakland", new GeoCoordinate(-122.2711, 37.8044));
            cities.put("Seattle", new GeoCoordinate(-122.3321, 47.6062));
            
            Long added = geoService.addLocations(key, cities);
            System.out.println("   Added " + added + " cities: " + cities.keySet() + "\n");
            
            // 3. Get position of a specific location
            System.out.println("3. Getting position of San Francisco:");
            GeoCoordinate sfPosition = geoService.getPosition(key, "San Francisco");
            System.out.println("   Position: " + sfPosition + "\n");
            
            // 4. Search by radius from coordinates
            System.out.println("4. Searching for cities within 200 km of San Francisco:");
            List<GeoSearchResult> nearbyFromCoord = geoService.searchByRadius(
                key, 
                -122.4194, 
                37.7749, 
                200, 
                GeoDistanceUnit.KILOMETERS
            );
            
            for (GeoSearchResult result : nearbyFromCoord) {
                System.out.println(String.format("   - %s: %.2f km away at %s", 
                    result.getMember(), 
                    result.getDistance(), 
                    result.getCoordinate()));
            }
            System.out.println();
            
            // 5. Search by radius from existing member
            System.out.println("5. Searching for cities within 150 km of Los Angeles:");
            List<GeoSearchResult> nearbyFromMember = geoService.searchByRadiusFromMember(
                key, 
                "Los Angeles", 
                150, 
                GeoDistanceUnit.KILOMETERS
            );
            
            for (GeoSearchResult result : nearbyFromMember) {
                System.out.println(String.format("   - %s: %.2f km away", 
                    result.getMember(), 
                    result.getDistance()));
            }
            System.out.println();
            
            // 6. Calculate distance between two cities
            System.out.println("6. Calculating distances between cities:");
            Double distanceKm = geoService.getDistance(key, "San Francisco", "Los Angeles", GeoDistanceUnit.KILOMETERS);
            Double distanceMi = geoService.getDistance(key, "San Francisco", "Los Angeles", GeoDistanceUnit.MILES);
            System.out.println(String.format("   San Francisco to Los Angeles: %.2f km (%.2f miles)", distanceKm, distanceMi));
            
            Double seattleDistance = geoService.getDistance(key, "San Francisco", "Seattle", GeoDistanceUnit.KILOMETERS);
            System.out.println(String.format("   San Francisco to Seattle: %.2f km\n", seattleDistance));
            
            // 7. Get multiple positions at once
            System.out.println("7. Getting positions of multiple cities:");
            Map<String, GeoCoordinate> positions = geoService.getPositions(key, "Oakland", "San Jose", "Sacramento");
            for (Map.Entry<String, GeoCoordinate> entry : positions.entrySet()) {
                System.out.println(String.format("   %s: %s", entry.getKey(), entry.getValue()));
            }
            System.out.println();
            
            // 8. List all members
            System.out.println("8. All cities in index:");
            List<String> allCities = geoService.getAllMembers(key);
            System.out.println("   " + allCities + "\n");
            
            // 9. Remove a location
            System.out.println("9. Removing Seattle from index:");
            Long removed = geoService.removeLocation(key, "Seattle");
            System.out.println("   Removed: " + removed + " location(s)");
            
            List<String> remainingCities = geoService.getAllMembers(key);
            System.out.println("   Remaining cities: " + remainingCities + "\n");
            
            System.out.println("=== Demo Complete ===");
            
        } finally {
            // Always close the connection
            if (jedis != null) {
                jedis.close();
            }
        }
    }
}
