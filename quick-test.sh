#!/bin/bash

# Redis Geohashing Library - Quick Test Script

set -e

echo "🚀 Redis Geohashing Library - Quick Test"
echo "========================================"
echo ""

# Check if docker-compose is available
if ! command -v docker-compose &> /dev/null; then
    echo "❌ docker-compose not found. Please install Docker and Docker Compose."
    exit 1
fi

echo "✅ Docker Compose found"
echo ""

# Parse command line arguments
COMMAND=${1:-run}

case $COMMAND in
    run)
        echo "📦 Running the example with Docker..."
        echo ""
        docker-compose up --build
        ;;
    test)
        echo "🧪 Running tests..."
        echo ""
        echo "Starting Redis..."
        docker-compose up -d redis
        sleep 2
        echo ""
        echo "Running tests..."
        mvn test
        echo ""
        echo "Cleaning up..."
        docker-compose down
        ;;
    redis)
        echo "🗄️  Starting Redis only..."
        echo ""
        docker-compose up redis
        ;;
    clean)
        echo "🧹 Cleaning up Docker containers..."
        docker-compose down -v
        echo "✅ Cleanup complete"
        ;;
    help|--help|-h)
        echo "Usage: ./quick-test.sh [COMMAND]"
        echo ""
        echo "Commands:"
        echo "  run     - Run the example application (default)"
        echo "  test    - Run the test suite"
        echo "  redis   - Start only Redis server"
        echo "  clean   - Clean up Docker containers"
        echo "  help    - Show this help message"
        echo ""
        ;;
    *)
        echo "❌ Unknown command: $COMMAND"
        echo "Run './quick-test.sh help' for usage information"
        exit 1
        ;;
esac
