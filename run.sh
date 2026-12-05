#!/bin/bash
cd "$(dirname "$0")"
mkdir -p out
echo "Compiling..."
javac -cp "frontend/backend/lib/*" -d out frontend/backend/src/*.java frontend/backend/src/servlets/*.java || exit 1
echo "Starting HireSphere server..."
java -cp "out:frontend/backend/lib/*" SignupServer
