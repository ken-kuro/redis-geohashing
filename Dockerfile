# Use Eclipse Temurin (formerly AdoptOpenJDK) which supports multiple platforms
FROM eclipse-temurin:8-jdk

# Install Maven
RUN apt-get update && \
    apt-get install -y maven && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the project
RUN mvn clean package -DskipTests

# Set the default command to run the example
CMD ["mvn", "exec:java", "-Dexec.mainClass=com.example.redis.geo.example.LibraryUsageExample"]
