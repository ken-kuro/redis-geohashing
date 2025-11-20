package com.example.redis.geo;

import com.example.redis.geo.model.GeoCoordinate;
import com.example.redis.geo.model.GeoDistanceUnit;
import com.example.redis.geo.model.GeoSearchResult;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import redis.clients.jedis.Jedis;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for RedisGeoHashingService.
 * 
 * Prerequisites:
 * - Redis server running on localhost:6379
 */
public class RedisGeoHashingServiceTest {

    private Jedis jedis;
    private RedisGeoHashingService geoService;
    private static final String TEST_KEY = "test:geo";

    @Before
    public void setUp() {
        jedis = new Jedis("localhost", 6379);
        geoService = new RedisGeoHashingService(jedis);
        // Clean up test key before each test
        jedis.del(TEST_KEY);
    }

    @After
    public void tearDown() {
        // Clean up test key after each test
        if (jedis != null) {
            jedis.del(TEST_KEY);
            jedis.close();
        }
    }

    @Test
    public void testAddSingleLocation() {
        Long result = geoService.addLocation(TEST_KEY, -122.4194, 37.7749, "San Francisco");
        assertEquals(Long.valueOf(1), result);
        
        // Verify the location was added
        GeoCoordinate position = geoService.getPosition(TEST_KEY, "San Francisco");
        assertNotNull(position);
        assertEquals(-122.4194, position.getLongitude(), 0.001);
        assertEquals(37.7749, position.getLatitude(), 0.001);
    }

    @Test
    public void testAddMultipleLocations() {
        Map<String, GeoCoordinate> locations = new HashMap<String, GeoCoordinate>();
        locations.put("San Francisco", new GeoCoordinate(-122.4194, 37.7749));
        locations.put("Los Angeles", new GeoCoordinate(-118.2437, 34.0522));
        locations.put("San Diego", new GeoCoordinate(-117.1611, 32.7157));
        
        Long result = geoService.addLocations(TEST_KEY, locations);
        assertEquals(Long.valueOf(3), result);
        
        // Verify all locations were added
        List<String> members = geoService.getAllMembers(TEST_KEY);
        assertEquals(3, members.size());
        assertTrue(members.contains("San Francisco"));
        assertTrue(members.contains("Los Angeles"));
        assertTrue(members.contains("San Diego"));
    }

    @Test
    public void testSearchByRadius() {
        // Add test locations
        Map<String, GeoCoordinate> locations = new HashMap<String, GeoCoordinate>();
        locations.put("San Francisco", new GeoCoordinate(-122.4194, 37.7749));
        locations.put("Oakland", new GeoCoordinate(-122.2711, 37.8044));
        locations.put("San Jose", new GeoCoordinate(-121.8863, 37.3382));
        locations.put("Los Angeles", new GeoCoordinate(-118.2437, 34.0522));
        geoService.addLocations(TEST_KEY, locations);
        
        // Search within 100 km of San Francisco
        List<GeoSearchResult> results = geoService.searchByRadius(
            TEST_KEY, -122.4194, 37.7749, 100, GeoDistanceUnit.KILOMETERS
        );
        
        // Should find San Francisco, Oakland, and San Jose, but not LA
        assertTrue(results.size() >= 2);
        boolean foundSF = false;
        boolean foundOakland = false;
        
        for (GeoSearchResult result : results) {
            if ("San Francisco".equals(result.getMember())) {
                foundSF = true;
                assertTrue(result.getDistance() < 1.0); // Very close to center
            }
            if ("Oakland".equals(result.getMember())) {
                foundOakland = true;
            }
            assertNotNull(result.getCoordinate());
            assertNotNull(result.getDistance());
        }
        
        assertTrue(foundSF);
        assertTrue(foundOakland);
    }

    @Test
    public void testSearchByRadiusFromMember() {
        // Add test locations
        Map<String, GeoCoordinate> locations = new HashMap<String, GeoCoordinate>();
        locations.put("San Francisco", new GeoCoordinate(-122.4194, 37.7749));
        locations.put("Oakland", new GeoCoordinate(-122.2711, 37.8044));
        locations.put("San Jose", new GeoCoordinate(-121.8863, 37.3382));
        geoService.addLocations(TEST_KEY, locations);
        
        // Search within 50 km of Oakland
        List<GeoSearchResult> results = geoService.searchByRadiusFromMember(
            TEST_KEY, "Oakland", 50, GeoDistanceUnit.KILOMETERS
        );
        
        assertTrue(results.size() >= 2);
        boolean foundOakland = false;
        boolean foundSF = false;
        
        for (GeoSearchResult result : results) {
            if ("Oakland".equals(result.getMember())) {
                foundOakland = true;
                assertEquals(0.0, result.getDistance(), 0.1); // Distance to itself
            }
            if ("San Francisco".equals(result.getMember())) {
                foundSF = true;
            }
        }
        
        assertTrue(foundOakland);
        assertTrue(foundSF);
    }

    @Test
    public void testGetDistance() {
        // Add test locations
        geoService.addLocation(TEST_KEY, -122.4194, 37.7749, "San Francisco");
        geoService.addLocation(TEST_KEY, -118.2437, 34.0522, "Los Angeles");
        
        // Get distance in kilometers
        Double distanceKm = geoService.getDistance(TEST_KEY, "San Francisco", "Los Angeles", GeoDistanceUnit.KILOMETERS);
        assertNotNull(distanceKm);
        // Approximate distance is around 559 km
        assertTrue(distanceKm > 550 && distanceKm < 570);
        
        // Get distance in miles
        Double distanceMi = geoService.getDistance(TEST_KEY, "San Francisco", "Los Angeles", GeoDistanceUnit.MILES);
        assertNotNull(distanceMi);
        // Approximate distance is around 347 miles
        assertTrue(distanceMi > 340 && distanceMi < 360);
    }

    @Test
    public void testGetPosition() {
        geoService.addLocation(TEST_KEY, -122.4194, 37.7749, "San Francisco");
        
        GeoCoordinate position = geoService.getPosition(TEST_KEY, "San Francisco");
        assertNotNull(position);
        assertEquals(-122.4194, position.getLongitude(), 0.001);
        assertEquals(37.7749, position.getLatitude(), 0.001);
    }

    @Test
    public void testGetPositionNonExistent() {
        GeoCoordinate position = geoService.getPosition(TEST_KEY, "NonExistent");
        assertNull(position);
    }

    @Test
    public void testGetMultiplePositions() {
        Map<String, GeoCoordinate> locations = new HashMap<String, GeoCoordinate>();
        locations.put("San Francisco", new GeoCoordinate(-122.4194, 37.7749));
        locations.put("Los Angeles", new GeoCoordinate(-118.2437, 34.0522));
        geoService.addLocations(TEST_KEY, locations);
        
        Map<String, GeoCoordinate> positions = geoService.getPositions(TEST_KEY, "San Francisco", "Los Angeles", "NonExistent");
        
        assertEquals(3, positions.size());
        assertNotNull(positions.get("San Francisco"));
        assertNotNull(positions.get("Los Angeles"));
        assertNull(positions.get("NonExistent"));
    }

    @Test
    public void testRemoveLocation() {
        geoService.addLocation(TEST_KEY, -122.4194, 37.7749, "San Francisco");
        geoService.addLocation(TEST_KEY, -118.2437, 34.0522, "Los Angeles");
        
        Long removed = geoService.removeLocation(TEST_KEY, "San Francisco");
        assertEquals(Long.valueOf(1), removed);
        
        // Verify removal
        GeoCoordinate position = geoService.getPosition(TEST_KEY, "San Francisco");
        assertNull(position);
        
        // Verify other location still exists
        GeoCoordinate laPosition = geoService.getPosition(TEST_KEY, "Los Angeles");
        assertNotNull(laPosition);
    }

    @Test
    public void testRemoveMultipleLocations() {
        Map<String, GeoCoordinate> locations = new HashMap<String, GeoCoordinate>();
        locations.put("San Francisco", new GeoCoordinate(-122.4194, 37.7749));
        locations.put("Los Angeles", new GeoCoordinate(-118.2437, 34.0522));
        locations.put("San Diego", new GeoCoordinate(-117.1611, 32.7157));
        geoService.addLocations(TEST_KEY, locations);
        
        Long removed = geoService.removeLocations(TEST_KEY, "San Francisco", "Los Angeles");
        assertEquals(Long.valueOf(2), removed);
        
        List<String> remaining = geoService.getAllMembers(TEST_KEY);
        assertEquals(1, remaining.size());
        assertTrue(remaining.contains("San Diego"));
    }

    @Test
    public void testGetAllMembers() {
        Map<String, GeoCoordinate> locations = new HashMap<String, GeoCoordinate>();
        locations.put("San Francisco", new GeoCoordinate(-122.4194, 37.7749));
        locations.put("Los Angeles", new GeoCoordinate(-118.2437, 34.0522));
        locations.put("San Diego", new GeoCoordinate(-117.1611, 32.7157));
        geoService.addLocations(TEST_KEY, locations);
        
        List<String> members = geoService.getAllMembers(TEST_KEY);
        assertEquals(3, members.size());
        assertTrue(members.contains("San Francisco"));
        assertTrue(members.contains("Los Angeles"));
        assertTrue(members.contains("San Diego"));
    }
}
