
#!/usr/bin/env bash
# compile.sh
# Compiles a SafeLang program into Python

set -euo pipefail

# ──────────────────────────────────────────────────────────────────────────────
# Paths
# ──────────────────────────────────────────────────────────────────────────────

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

BUILD_DIR="$SCRIPT_DIR/build"

LAST_COMPILED_FILE="$BUILD_DIR/.last_compiled"

# ──────────────────────────────────────────────────────────────────────────────
# Validate arguments
# ──────────────────────────────────────────────────────────────────────────────

if [ $# -ne 1 ]; then
    echo "Usage:"
    echo "  ./compile.sh <program.sl>"
    exit 1
fi

SOURCE_FILE="$1"

if [ ! -f "$SOURCE_FILE" ]; then
    echo "ERROR: source file not found:"
    echo "  $SOURCE_FILE"
    exit 1
fi

# ──────────────────────────────────────────────────────────────────────────────
# Validate build
# ──────────────────────────────────────────────────────────────────────────────

if [ ! -d "$BUILD_DIR" ]; then
    echo "ERROR: build directory not found."
    echo "Run ./build.sh first."
    exit 1
fi

if [ ! -f "$BUILD_DIR/SafeLangMain.class" ]; then
    echo "ERROR: compiler not built."
    echo "Run ./build.sh first."
    exit 1
fi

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
# Output file
# ──────────────────────────────────────────────────────────────────────────────

SOURCE_DIR="$(dirname "$SOURCE_FILE")"

SOURCE_NAME="$(basename "$SOURCE_FILE" .sl)"

OUTPUT_FILE="$SOURCE_DIR/$SOURCE_NAME.py"

# ──────────────────────────────────────────────────────────────────────────────
# Relative paths for clean output
# ──────────────────────────────────────────────────────────────────────────────

REL_SOURCE="${SOURCE_FILE#$SCRIPT_DIR/}"

REL_OUTPUT="${OUTPUT_FILE#$SCRIPT_DIR/}"

# ──────────────────────────────────────────────────────────────────────────────
# Compile SafeLang program
# ──────────────────────────────────────────────────────────────────────────────

echo "Compiling:"
echo "  $REL_SOURCE"


java \
    -cp "$BUILD_DIR:$ANTLR_JAR" \
    SafeLangMain \
    --compile \
    "$REL_SOURCE" \
    "$REL_OUTPUT"

# ──────────────────────────────────────────────────────────────────────────────
# Save last compiled program
# ──────────────────────────────────────────────────────────────────────────────

echo "$REL_OUTPUT" > "$LAST_COMPILED_FILE"

