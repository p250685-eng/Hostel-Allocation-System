#!/bin/sh
# Build and run (needs JDK 17+). Windows users: see run.bat
mkdir -p out && javac -d out $(find src -name "*.java") && java -cp out hostel.Main
