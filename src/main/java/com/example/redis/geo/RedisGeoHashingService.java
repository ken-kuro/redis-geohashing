package com.example.redis.geo;

import com.example.redis.geo.model.GeoCoordinate;
import com.example.redis.geo.model.GeoDistanceUnit;
import com.example.redis.geo.model.GeoSearchResult;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.params.GeoRadiusParam;
import redis.clients.jedis.GeoRadiusResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class for Redis geohashing operations using Jedis.
 * Provides methods for adding locations, searching by radius, calculating distances,
 * and retrieving positions.
 * 
 * This class is designed to be framework-agnostic and JDK 8 compatible.
 */
public class RedisGeoHashingService {
    
    private final Jedis jedis;

    /**
     * Creates a new RedisGeoHashingService with the provided Jedis instance.
     * 
     * @param jedis the Jedis client instance
     */
    public RedisGeoHashingService(Jedis jedis) {
        this.jedis = jedis;
    }

    /**
     * Adds a single location to a geospatial index.
     * Uses Redis GEOADD command.
     * 
     * @param key the Redis key for the geospatial index
     * @param longitude the longitude of the location
     * @param latitude the latitude of the location
     * @param member the name/identifier of the location
     * @return the number of elements added to the sorted set (1 if new, 0 if updated)
     */
    public Long addLocation(String key, double longitude, double latitude, String member) {
        return jedis.geoadd(key, longitude, latitude, member);
    }

    /**
     * Adds multiple locations to a geospatial index.
     * Uses Redis GEOADD command with multiple members.
     * 
     * @param key the Redis key for the geospatial index
     * @param locations map of member names to their coordinates
     * @return the number of elements added to the sorted set
     */
    public Long addLocations(String key, Map<String, GeoCoordinate> locations) {
        Map<String, redis.clients.jedis.GeoCoordinate> jedisCoordinates = new HashMap<String, redis.clients.jedis.GeoCoordinate>();
        for (Map.Entry<String, GeoCoordinate> entry : locations.entrySet()) {
            GeoCoordinate coord = entry.getValue();
            jedisCoordinates.put(
                entry.getKey(),
                new redis.clients.jedis.GeoCoordinate(coord.getLongitude(), coord.getLatitude())
            );
        }
        return jedis.geoadd(key, jedisCoordinates);
    }

    /**
     * Searches for locations within a specified radius from a coordinate.
     * Uses Redis GEORADIUS command.
     * 
     * @param key the Redis key for the geospatial index
     * @param longitude the longitude of the search center
     * @param latitude the latitude of the search center
     * @param radius the search radius
     * @param unit the unit of the radius
     * @return list of search results with member names, coordinates, and distances
     */
    public List<GeoSearchResult> searchByRadius(String key, double longitude, double latitude, 
                                                  double radius, GeoDistanceUnit unit) {
        GeoRadiusParam param = GeoRadiusParam.geoRadiusParam()
                .withCoord()
                .withDist()
                .sortAscending();
        
        List<GeoRadiusResponse> responses = jedis.georadius(
            key, 
            longitude, 
            latitude, 
            radius, 
            unit.toJedisGeoUnit(), 
            param
        );
        
        return convertToSearchResults(responses);
    }

    /**
     * Searches for locations within a specified radius from an existing member.
     * Uses Redis GEORADIUSBYMEMBER command.
     * 
     * @param key the Redis key for the geospatial index
     * @param member the member to search around
     * @param radius the search radius
     * @param unit the unit of the radius
     * @return list of search results with member names, coordinates, and distances
     */
    public List<GeoSearchResult> searchByRadiusFromMember(String key, String member, 
                                                            double radius, GeoDistanceUnit unit) {
        GeoRadiusParam param = GeoRadiusParam.geoRadiusParam()
                .withCoord()
                .withDist()
                .sortAscending();
        
        List<GeoRadiusResponse> responses = jedis.georadiusByMember(
            key, 
            member, 
            radius, 
            unit.toJedisGeoUnit(), 
            param
        );
        
        return convertToSearchResults(responses);
    }

    /**
     * Calculates the distance between two members in the geospatial index.
     * Uses Redis GEODIST command.
     * 
     * @param key the Redis key for the geospatial index
     * @param member1 the first member
     * @param member2 the second member
     * @param unit the unit for the returned distance
     * @return the distance between the two members, or null if one or both don't exist
     */
    public Double getDistance(String key, String member1, String member2, GeoDistanceUnit unit) {
        return jedis.geodist(key, member1, member2, unit.toJedisGeoUnit());
    }

    /**
     * Retrieves the coordinates of a member.
     * Uses Redis GEOPOS command.
     * 
     * @param key the Redis key for the geospatial index
     * @param member the member whose position to retrieve
     * @return the coordinates of the member, or null if the member doesn't exist
     */
    public GeoCoordinate getPosition(String key, String member) {
        List<redis.clients.jedis.GeoCoordinate> positions = jedis.geopos(key, member);
        if (positions == null || positions.isEmpty() || positions.get(0) == null) {
            return null;
        }
        redis.clients.jedis.GeoCoordinate jedisCoord = positions.get(0);
        return new GeoCoordinate(jedisCoord.getLongitude(), jedisCoord.getLatitude());
    }

    /**
     * Retrieves the coordinates of multiple members.
     * Uses Redis GEOPOS command.
     * 
     * @param key the Redis key for the geospatial index
     * @param members the members whose positions to retrieve
     * @return map of member names to their coordinates (null for non-existent members)
     */
    public Map<String, GeoCoordinate> getPositions(String key, String... members) {
        List<redis.clients.jedis.GeoCoordinate> positions = jedis.geopos(key, members);
        Map<String, GeoCoordinate> result = new HashMap<String, GeoCoordinate>();
        
        for (int i = 0; i < members.length && i < positions.size(); i++) {
            redis.clients.jedis.GeoCoordinate jedisCoord = positions.get(i);
            if (jedisCoord != null) {
                result.put(members[i], new GeoCoordinate(
                    jedisCoord.getLongitude(), 
                    jedisCoord.getLatitude()
                ));
            } else {
                result.put(members[i], null);
            }
        }
        
        return result;
    }

    /**
     * Removes a location from the geospatial index.
     * Uses Redis ZREM command (geospatial indexes are implemented as sorted sets).
     * 
     * @param key the Redis key for the geospatial index
     * @param member the member to remove
     * @return the number of members removed (1 if existed, 0 if not)
     */
    public Long removeLocation(String key, String member) {
        return jedis.zrem(key, member);
    }

    /**
     * Removes multiple locations from the geospatial index.
     * Uses Redis ZREM command.
     * 
     * @param key the Redis key for the geospatial index
     * @param members the members to remove
     * @return the number of members removed
     */
    public Long removeLocations(String key, String... members) {
        return jedis.zrem(key, members);
    }

    /**
     * Gets all members in the geospatial index.
     * Uses Redis ZRANGE command.
     * 
     * @param key the Redis key for the geospatial index
     * @return list of all member names
     */
    public List<String> getAllMembers(String key) {
        return new ArrayList<String>(jedis.zrange(key, 0, -1));
    }

    /**
     * Converts Jedis GeoRadiusResponse list to our GeoSearchResult list.
     */
    private List<GeoSearchResult> convertToSearchResults(List<GeoRadiusResponse> responses) {
        List<GeoSearchResult> results = new ArrayList<GeoSearchResult>();
        for (GeoRadiusResponse response : responses) {
            String member = response.getMemberByString();
            redis.clients.jedis.GeoCoordinate jedisCoord = response.getCoordinate();
            GeoCoordinate coordinate = jedisCoord != null 
                ? new GeoCoordinate(jedisCoord.getLongitude(), jedisCoord.getLatitude())
                : null;
            Double distance = response.getDistance();
            
            results.add(new GeoSearchResult(member, coordinate, distance));
        }
        return results;
    }
}
