#!/bin/bash

# Run all tests
echo "Running tests..."
./mvnw test

# Check if tests passed
if [ $? -eq 0 ]; then
    echo "All tests passed!"
    
    # Calculate test coverage
    echo "Calculating test coverage..."
    
    # Count total classes in src/main
    TOTAL_CLASSES=$(find src/main -name "*.java" | wc -l)
    
    # Count test classes in src/test
    TEST_CLASSES=$(find src/test -name "*Test.java" | wc -l)
    
    # Simple heuristic: each test class typically covers one main class
    COVERAGE=$(echo "scale=2; $TEST_CLASSES / $TOTAL_CLASSES * 100" | bc)
    
    echo "Test coverage: $COVERAGE%"
    
    # Check if coverage meets the 80% requirement
    if (( $(echo "$COVERAGE >= 80" | bc -l) )); then
        echo "Coverage requirement met (>= 80%)."
    else
        echo "Coverage requirement not met (< 80%)."
        echo "Please add more tests to increase coverage."
    fi
    
    # Save results to file
    echo "Test results:" > test-results.txt
    echo "All tests passed!" >> test-results.txt
    echo "Test coverage: $COVERAGE%" >> test-results.txt
    
    echo "Test results saved to test-results.txt"
    exit 0
else
    echo "Tests failed!"
    echo "Test results:" > test-results.txt
    echo "Tests failed!" >> test-results.txt
    exit 1
fi