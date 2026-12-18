#!/bin/bash

echo "Running unit tests..."
mvn -q test

echo ""
echo "Running tests with verbose output..."
mvn test
