#!/usr/bin/env bash
set -euo pipefail

IMAGE="n1kh1lkumar/shortly:latest"
BUILDER="shortly-builder"

# Resolve project root
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

# Validate Dockerfile
if [[ ! -f "$PROJECT_ROOT/Dockerfile" ]]; then
    echo "ERROR: Dockerfile not found: $PROJECT_ROOT/Dockerfile"
    exit 1
fi

echo "Project root: $PROJECT_ROOT"
echo "Building image: $IMAGE"

# Create builder if needed
if ! docker buildx inspect "$BUILDER" >/dev/null 2>&1; then
    docker buildx create \
        --name "$BUILDER" \
        --driver docker-container \
        --use
fi

# Build and push
docker buildx build \
    --builder "$BUILDER" \
    --platform linux/amd64,linux/arm64 \
    --tag "$IMAGE" \
    --push \
    "$PROJECT_ROOT"

echo "Successfully pushed $IMAGE"
