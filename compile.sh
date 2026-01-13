#!/bin/bash

# Compile script for centralized logging system

echo "Compiling Java sources..."

# Create output directory
mkdir -p target/classes

# Find all Java files
JAVA_FILES=$(find src/main/java -name "*.java")

# Compile with classpath (you'll need to download Spring Boot jars manually or use an IDE)
javac -d target/classes -cp ".:lib/*" $JAVA_FILES

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo "Note: To run the services, you'll need Spring Boot dependencies."
    echo "Consider using an IDE like Eclipse or IntelliJ IDEA for easier dependency management."
else
    echo "Compilation failed!"
fi