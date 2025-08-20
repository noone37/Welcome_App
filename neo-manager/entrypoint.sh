#!/bin/sh

echo "🚀 Starting Spring Boot application with auto-restart on any exit..."

while true; do
    ./mvnw spring-boot:run -DskipTests
    echo "💥 Spring Boot exited. 🕵️ Waiting for changes before restarting..."
    inotifywait -r -e modify,create,delete /app/src /app/pom.xml
    echo "🔄 Change detected. Restarting application... 🔁"
done
