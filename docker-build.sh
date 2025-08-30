#!/bin/bash

# Magic Cards Application - Docker Build Script
# This script provides various Docker operations for the Magic Cards application

set -e  # Exit on any error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
IMAGE_NAME="magic-cards-app"
TAG="latest"
FULL_IMAGE_NAME="${IMAGE_NAME}:${TAG}"

# Functions
print_usage() {
    echo "Usage: $0 {build|run|stop|clean|logs|health}"
    echo ""
    echo "Commands:"
    echo "  build   - Build the Docker image"
    echo "  run     - Run the application in Docker container"
    echo "  stop    - Stop the running container"
    echo "  clean   - Remove container and image"
    echo "  logs    - Show container logs"
    echo "  health  - Check application health"
    echo ""
    echo "Examples:"
    echo "  $0 build        # Build the Docker image"
    echo "  $0 run          # Run the application"
    echo "  $0 logs         # View logs"
}

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

build_image() {
    log_info "Building Docker image: ${FULL_IMAGE_NAME}"
    
    # Create necessary directories
    mkdir -p data logs
    
    # Build the Docker image
    docker build -t "${FULL_IMAGE_NAME}" .
    
    if [ $? -eq 0 ]; then
        log_info "Successfully built Docker image: ${FULL_IMAGE_NAME}"
        docker images | grep "${IMAGE_NAME}"
    else
        log_error "Failed to build Docker image"
        exit 1
    fi
}

run_container() {
    log_info "Running Magic Cards application in Docker container"
    
    # Check if container is already running
    if docker ps | grep -q "${IMAGE_NAME}"; then
        log_warn "Container is already running. Use 'docker-build.sh stop' to stop it first."
        exit 1
    fi
    
    # Create necessary directories if they don't exist
    mkdir -p data logs
    
    # Run the container
    docker run -d \
        --name "${IMAGE_NAME}" \
        -p 8080:8080 \
        -v "$(pwd)/data:/app/data" \
        -v "$(pwd)/logs:/app/logs" \
        -e "SPRING_DATASOURCE_URL=jdbc:h2:file:/app/data/magic_card_db" \
        -e "LOGGING_FILE_NAME=/app/logs/magic-cards.log" \
        "${FULL_IMAGE_NAME}"
    
    if [ $? -eq 0 ]; then
        log_info "Container started successfully"
        log_info "Application will be available at: http://localhost:8080"
        log_info "H2 Console available at: http://localhost:8080/h2-console"
        log_info "Health check available at: http://localhost:8080/actuator/health"
        echo ""
        log_info "Use 'docker-build.sh logs' to view logs"
        log_info "Use 'docker-build.sh health' to check application health"
    else
        log_error "Failed to start container"
        exit 1
    fi
}

stop_container() {
    log_info "Stopping Magic Cards application container"
    
    if docker ps | grep -q "${IMAGE_NAME}"; then
        docker stop "${IMAGE_NAME}"
        docker rm "${IMAGE_NAME}"
        log_info "Container stopped and removed"
    else
        log_warn "Container is not running"
    fi
}

clean_all() {
    log_info "Cleaning up Docker resources"
    
    # Stop and remove container if running
    if docker ps -a | grep -q "${IMAGE_NAME}"; then
        docker stop "${IMAGE_NAME}" 2>/dev/null || true
        docker rm "${IMAGE_NAME}" 2>/dev/null || true
        log_info "Container removed"
    fi
    
    # Remove image
    if docker images | grep -q "${IMAGE_NAME}"; then
        docker rmi "${FULL_IMAGE_NAME}" 2>/dev/null || true
        log_info "Image removed"
    fi
    
    log_info "Cleanup completed"
}

show_logs() {
    if docker ps | grep -q "${IMAGE_NAME}"; then
        log_info "Showing logs for Magic Cards application"
        docker logs -f "${IMAGE_NAME}"
    else
        log_error "Container is not running"
        exit 1
    fi
}

check_health() {
    if docker ps | grep -q "${IMAGE_NAME}"; then
        log_info "Checking application health"
        
        # Wait a bit for the application to start
        sleep 5
        
        # Check health endpoint
        if curl -s -f "http://localhost:8080/actuator/health" > /dev/null; then
            log_info "Application is healthy"
            curl -s "http://localhost:8080/actuator/health" | jq . 2>/dev/null || curl -s "http://localhost:8080/actuator/health"
        else
            log_error "Application health check failed"
            exit 1
        fi
    else
        log_error "Container is not running"
        exit 1
    fi
}

# Main execution
case "${1}" in
    build)
        build_image
        ;;
    run)
        run_container
        ;;
    stop)
        stop_container
        ;;
    clean)
        clean_all
        ;;
    logs)
        show_logs
        ;;
    health)
        check_health
        ;;
    *)
        print_usage
        exit 1
        ;;
esac