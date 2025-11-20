# Redis Geohashing Library

A simple, framework-agnostic Java library showcasing Redis geohashing operations using Jedis. Built for JDK 8 compatibility, making it easy to integrate into existing Java 8 projects.

## Features

This library demonstrates the following Redis geospatial commands:

- **GEOADD** - Add locations with geographic coordinates
- **GEOSEARCH/GEORADIUS** - Search for locations within a radius
- **GEORADIUSBYMEMBER** - Search for locations around an existing member
- **GEODIST** - Calculate distances between locations
- **GEOPOS** - Retrieve coordinates of locations
- **ZREM** - Remove locations from the index

## Prerequisites

- **JDK 8** or higher
- **Maven 3.x**
- **Redis Server** (tested with Redis 6.x+)

## Quick Start

### 1. Clone or Copy the Library

You can either clone this repository or copy the source files into your project:

```bash
# Clone the repository
git clone <repository-url>
cd redis-geohashing

# Or copy the src/main/java files into your project
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Example

Make sure Redis is running on `localhost:6379`, then:

```bash
mvn exec:java -Dexec.mainClass="com.example.redis.geo.example.LibraryUsageExample"
```

## Quick Start with Docker

The easiest way to test the library without installing Redis locally:

### 1. Run with Docker Compose

```bash
docker-compose up
```

This will:
- Start a Redis container
- Build and run the example application
- Automatically connect them together

### 2. Run Tests with Docker

```bash
# Start Redis in the background
docker-compose up -d redis

# Run tests
mvn test

# Clean up
docker-compose down
```

### 3. Run Only Redis

If you just want Redis for local development:

```bash
docker-compose up redis
# Redis will be available at localhost:6379
```

### 4. Use the Convenience Script

For even easier testing:

```bash
# Run the example
./quick-test.sh run

# Run tests
./quick-test.sh test

# Start only Redis
./quick-test.sh redis

# Clean up
./quick-test.sh clean
```

## Usage

### Basic Setup

```java
import com.example.redis.geo.RedisGeoHashingService;
import com.example.redis.geo.model.*;
import redis.clients.jedis.Jedis;

// Create Jedis connection
Jedis jedis = new Jedis("localhost", 6379);

// Create the geohashing service
RedisGeoHashingService geoService = new RedisGeoHashingService(jedis);
```

### Adding Locations

```java
// Add a single location
geoService.addLocation("cities", -122.4194, 37.7749, "San Francisco");

// Add multiple locations
Map<String, GeoCoordinate> cities = new HashMap<>();
cities.put("Los Angeles", new GeoCoordinate(-118.2437, 34.0522));
cities.put("San Diego", new GeoCoordinate(-117.1611, 32.7157));
cities.put("San Jose", new GeoCoordinate(-121.8863, 37.3382));

geoService.addLocations("cities", cities);
```

### Searching by Radius

```java
// Search within 200 km of specific coordinates
List<GeoSearchResult> results = geoService.searchByRadius(
    "cities",
    -122.4194,  // longitude
    37.7749,    // latitude
    200,        // radius
    GeoDistanceUnit.KILOMETERS
);

for (GeoSearchResult result : results) {
    System.out.println(result.getMember() + ": " + result.getDistance() + " km");
}

// Search around an existing member
List<GeoSearchResult> nearby = geoService.searchByRadiusFromMember(
    "cities",
    "San Francisco",
    150,
    GeoDistanceUnit.KILOMETERS
);
```

### Calculating Distances

```java
// Get distance between two cities
Double distance = geoService.getDistance(
    "cities",
    "San Francisco",
    "Los Angeles",
    GeoDistanceUnit.KILOMETERS
);

System.out.println("Distance: " + distance + " km");
```

### Getting Positions

```java
// Get position of a single member
GeoCoordinate position = geoService.getPosition("cities", "San Francisco");
System.out.println("Longitude: " + position.getLongitude());
System.out.println("Latitude: " + position.getLatitude());

// Get multiple positions at once
Map<String, GeoCoordinate> positions = geoService.getPositions(
    "cities",
    "San Francisco",
    "Los Angeles",
    "San Diego"
);
```

### Removing Locations

```java
// Remove a single location
geoService.removeLocation("cities", "San Francisco");

// Remove multiple locations
geoService.removeLocations("cities", "Los Angeles", "San Diego");
```

## Integration into Existing Projects

### Option 1: Copy Source Files

Simply copy the following files into your project:

```
src/main/java/com/example/redis/geo/
├── RedisGeoHashingService.java
└── model/
    ├── GeoCoordinate.java
    ├── GeoDistanceUnit.java
    └── GeoSearchResult.java
```

### Option 2: Add as Maven Dependency

Add to your `pom.xml`:

```xml
<dependency>
    <groupId>redis.clients</groupId>
    <artifactId>jedis</artifactId>
    <version>3.10.0</version>
</dependency>
```

Then include the library classes in your project.

## Redis Geohashing Commands Reference

| Command | Method | Description |
|---------|--------|-------------|
| `GEOADD` | `addLocation()`, `addLocations()` | Add one or more locations to a geospatial index |
| `GEORADIUS` | `searchByRadius()` | Query locations within a radius from coordinates |
| `GEORADIUSBYMEMBER` | `searchByRadiusFromMember()` | Query locations within a radius from a member |
| `GEODIST` | `getDistance()` | Get distance between two members |
| `GEOPOS` | `getPosition()`, `getPositions()` | Get coordinates of members |
| `ZREM` | `removeLocation()`, `removeLocations()` | Remove members from index |
| `ZRANGE` | `getAllMembers()` | Get all members in the index |

## Distance Units

The library supports the following distance units via the `GeoDistanceUnit` enum:

- `METERS` - Meters
- `KILOMETERS` - Kilometers
- `MILES` - Miles
- `FEET` - Feet

## Testing

Run the test suite (requires Redis running on localhost:6379):

```bash
mvn test
```

## Project Structure

```
redis-geohashing/
├── pom.xml
├── README.md
├── Dockerfile
├── docker-compose.yml
└── src/
    ├── main/
    │   └── java/
    │       └── com/example/redis/geo/
    │           ├── RedisGeoHashingService.java
    │           ├── example/
    │           │   └── LibraryUsageExample.java
    │           └── model/
    │               ├── GeoCoordinate.java
    │               ├── GeoDistanceUnit.java
    │               └── GeoSearchResult.java
    └── test/
        └── java/
            └── com/example/redis/geo/
                └── RedisGeoHashingServiceTest.java
```

## Dependencies

- **Jedis 3.10.0** - Redis Java client (JDK 8 compatible)
- **JUnit 4.13.2** - Testing framework (test scope only)

## JDK 8 Compatibility

This library is fully compatible with JDK 8:
- No use of Java 9+ APIs
- Uses Jedis 3.x (last major version supporting JDK 8)
- JUnit 4 for testing (instead of JUnit 5)
- Traditional for-loops and explicit type declarations where needed

## License

This is a sample library for educational and demonstration purposes.

## Contributing

Feel free to enhance this library with additional features or improvements!

## Resources

- [Redis Geospatial Commands](https://redis.io/commands/?group=geo)
- [Jedis Documentation](https://github.com/redis/jedis)
- [Redis Geohashing Internals](https://redis.io/topics/indexes#geospatial-indexes)
