#!/usr/bin/env sh
set -eu

if [ -z "${GOOGLE_API_KEY:-}" ]; then
  echo "GOOGLE_API_KEY is not set. Export it before starting the application."
  exit 1
fi

exec ./mvnw spring-boot:run
