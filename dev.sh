#!/bin/bash

# Tennis Reservation Backend Development Helper Script

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to setup database
setup_database() {
    print_status "Setting up PostgreSQL database..."
    
    if ! command_exists docker; then
        print_error "Docker is required but not installed."
        exit 1
    fi
    
    # Start PostgreSQL container
    docker run -d \
        --name postgres-reservation \
        -e POSTGRES_DB=reservation_db_dev \
        -e POSTGRES_USER=reservation_user \
        -e POSTGRES_PASSWORD=reservation_pass \
        -p 5432:5432 \
        postgres:15 || print_warning "Container may already exist"
    
    print_status "Waiting for PostgreSQL to be ready..."
    sleep 10
    
    print_status "Database setup completed!"
}

# Function to run migrations
run_migrations() {
    print_status "Running database migrations..."
    ./mvnw flyway:migrate
    print_status "Migrations completed!"
}

# Function to build application
build_app() {
    print_status "Building application..."
    ./mvnw clean compile
    print_status "Build completed!"
}

# Function to run tests
run_tests() {
    print_status "Running tests..."
    ./mvnw test
    print_status "Tests completed!"
}

# Function to start application
start_app() {
    print_status "Starting application..."
    ./mvnw spring-boot:run
}

# Function to package application
package_app() {
    print_status "Packaging application..."
    ./mvnw clean package -DskipTests
    print_status "Package created successfully!"
}

# Function to start with Docker Compose
start_docker() {
    print_status "Starting application with Docker Compose..."
    docker-compose up -d
    print_status "Application started! Check http://localhost:8080/api/health"
}

# Function to stop Docker Compose
stop_docker() {
    print_status "Stopping Docker Compose services..."
    docker-compose down
    print_status "Services stopped!"
}

# Function to show logs
show_logs() {
    docker-compose logs -f reservation-backend
}

# Function to show help
show_help() {
    echo "Tennis Reservation Backend - Development Helper"
    echo ""
    echo "Usage: $0 [COMMAND]"
    echo ""
    echo "Commands:"
    echo "  setup-db    Setup PostgreSQL database using Docker"
    echo "  migrate     Run database migrations"
    echo "  build       Build the application"
    echo "  test        Run all tests"
    echo "  start       Start the application locally"
    echo "  package     Create JAR package"
    echo "  docker-up   Start application with Docker Compose"
    echo "  docker-down Stop Docker Compose services"
    echo "  logs        Show application logs (Docker)"
    echo "  dev         Full development setup (db + migrate + start)"
    echo "  help        Show this help message"
}

# Main command handler
case "${1:-help}" in
    "setup-db")
        setup_database
        ;;
    "migrate")
        run_migrations
        ;;
    "build")
        build_app
        ;;
    "test")
        run_tests
        ;;
    "start")
        start_app
        ;;
    "package")
        package_app
        ;;
    "docker-up")
        start_docker
        ;;
    "docker-down")
        stop_docker
        ;;
    "logs")
        show_logs
        ;;
    "dev")
        setup_database
        sleep 15
        run_migrations
        start_app
        ;;
    "help"|*)
        show_help
        ;;
esac
