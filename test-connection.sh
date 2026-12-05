#!/bin/bash
cd "$(dirname "$0")"
mkdir -p out
javac -cp "frontend/backend/lib/*" -d out frontend/backend/src/*.java frontend/backend/src/servlets/*.java || exit 1
java -cp "out:frontend/backend/lib/*" TestConnection
