FROM openjdk:11-jre-slim

WORKDIR /app

# Copy the compiled classes
COPY target/classes /app/classes
COPY lib /app/lib

# Set classpath
ENV CLASSPATH="/app/classes:/app/lib/*"

# Default command (can be overridden)
CMD ["java", "-cp", "/app/classes:/app/lib/*", "org.example.server.LogServerMicroservice"]