#!/usr/bin/zsh

# JEP 514: Ahead-of-Time Command-Line Ergonomics Demo Script
# This script demonstrates how to run Java source files directly

echo "=== JEP 514: Ahead-of-Time Command-Line Ergonomics Demo ==="
echo ""

# Get the directory of this script
SCRIPT_DIR="${0:a:h}"
cd "$SCRIPT_DIR"

echo "1. Running App.java directly (source file launching)"
echo "   Command: java --enable-preview --source 25 App.java"
echo ""
java --enable-preview --source 25 App.java
java -XX:AOTMode=record -XX:AOTConfiguration=app.aotconf -cp app.jar io.inorwa.jep514.App

echo ""
echo "---"
echo ""

echo "2. Running SimpleExample.java (minimal syntax)"
echo "   Command: java --enable-preview --source 25 SimpleExample.java"
echo ""
java --enable-preview --source 25 SimpleExample.java

echo ""
echo "---"
echo ""

echo "3. Running GreetingApp.java with arguments"
echo "   Command: java --enable-preview --source 25 GreetingApp.java Alice Bob Charlie"
echo ""
java --enable-preview --source 25 GreetingApp.java Alice Bob Charlie

echo ""
echo "=== Demo Complete ==="
echo ""
echo "Note: JEP 514 benefits:"
echo "  • No javac needed - run .java files directly"
echo "  • Simplified main() method syntax"
echo "  • Better for scripting and learning"
echo "  • Faster development iteration"
