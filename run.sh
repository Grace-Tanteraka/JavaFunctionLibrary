#! /bin/bash

# 1. Compile: Include the lib folder and your source folder
# -d ./bin sends the .class files to the bin directory
javac -d ./bin -cp "lib/*:." Main.java */*.java

# 2. Run: Include the bin directory and the PostgreSQL driver in the classpath
# Note: Use ":" for Linux/Mac and ";" for Windows
java -cp "./bin:lib/*" Main