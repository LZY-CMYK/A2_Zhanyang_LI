#!/bin/bash
# Compile and run the Assessment Two demonstration.
mkdir -p out
javac -d out src/*.java && java -cp out AssignmentTwo
