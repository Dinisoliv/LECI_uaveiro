
#!/usr/bin/env bash
# build.sh
# Builds the SafeLang compiler toolchain

set -euo pipefail

# ──────────────────────────────────────────────────────────────────────────────
# Paths
# ──────────────────────────────────────────────────────────────────────────────

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

SRC_DIR="$SCRIPT_DIR/src"
BUILD_DIR="$SCRIPT_DIR/build"

GRAMMAR_FILE="$SRC_DIR/SafeLang.g4"
STG_FILE="$SRC_DIR/safelang.stg"

# ──────────────────────────────────────────────────────────────────────────────
# Find ANTLR complete jar
# ──────────────────────────────────────────────────────────────────────────────

find_antlr() {

    for candidate in \
        "$SCRIPT_DIR"/lib/antlr*-complete.jar \
        /usr/local/lib/antlr*-complete.jar \
        /usr/share/java/antlr*-complete.jar \
        "$HOME"/antlr*-complete.jar
    do
        if [ -f "$candidate" ]; then
            echo "$candidate"
            return 0
        fi
    done

    return 1
}

ANTLR_JAR="$(find_antlr || true)"

if [ -z "$ANTLR_JAR" ]; then
    echo "ERROR: ANTLR4 complete jar not found."
    exit 1
fi

# ──────────────────────────────────────────────────────────────────────────────
# Validate required files
# ──────────────────────────────────────────────────────────────────────────────

if [ ! -f "$GRAMMAR_FILE" ]; then
    echo "ERROR: missing grammar:"
    echo "  $GRAMMAR_FILE"
    exit 1
fi

if [ ! -f "$STG_FILE" ]; then
    echo "ERROR: missing StringTemplate file:"
    echo "  $STG_FILE"
    exit 1
fi

# ──────────────────────────────────────────────────────────────────────────────
# Clean old build
# ──────────────────────────────────────────────────────────────────────────────

rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR"

# ──────────────────────────────────────────────────────────────────────────────
# Copy runtime resources
# ──────────────────────────────────────────────────────────────────────────────

cp "$STG_FILE" "$BUILD_DIR/safelang.stg"

# ──────────────────────────────────────────────────────────────────────────────
# Generate parser with ANTLR
# ──────────────────────────────────────────────────────────────────────────────

echo "Generating ANTLR sources..."

java -jar "$ANTLR_JAR" \
    -visitor \
    -no-listener \
    -o "$BUILD_DIR" \
    "$GRAMMAR_FILE"

# ──────────────────────────────────────────────────────────────────────────────
# Collect Java sources
# ──────────────────────────────────────────────────────────────────────────────

JAVA_SOURCES=(
    "$BUILD_DIR"/*.java
    "$SRC_DIR"/*.java
    "$SRC_DIR"/semantic/*.java
    "$SRC_DIR"/measurements/*.java
)

# ──────────────────────────────────────────────────────────────────────────────
# Compile Java compiler
# ──────────────────────────────────────────────────────────────────────────────

echo "Compiling SafeLang compiler..."

javac \
    -cp "$ANTLR_JAR" \
    -d "$BUILD_DIR" \
    "${JAVA_SOURCES[@]}"

echo ""
echo "Build successful."


