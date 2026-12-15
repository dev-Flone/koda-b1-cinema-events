#!/usr/bin/env bash

set -euo pipefail

# Verify Docker daemon availability
docker info > /dev/null

# Ensure shared Docker network exists
if docker network inspect koda_data_network > /dev/null 2>&1; then
    echo "koda_data_network already exists."
else
    docker network create koda_data_network
    echo "koda_data_network created."
fi

echo "Infrastructure bootstrap completed."

