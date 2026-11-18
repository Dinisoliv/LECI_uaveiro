#!/usr/bin/env bash
# run.sh — runs the last compiled SafeLang program (or a named one)
# Usage:  ./run.sh             (runs last compiled program)
#         ./run.sh <program>   (program = path to .sl or .py file, or just the base name)

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="$SCRIPT_DIR/build"
LAST_FILE="$BUILD_DIR/.last_compiled"

# ── Resolve which .py to run ──────────────────────────────────────────────────
if [ $# -ge 1 ]; then
    # Caller passed a name — resolve it to a .py path
    ARG="$1"

    # Strip .sl extension if given
    ARG="${ARG%.sl}"
    # Add .py if not already there
    [[ "$ARG" != *.py ]] && ARG="$ARG.py"

    if [ -f "$ARG" ]; then
        PY_FILE="$(realpath "$ARG")"
    elif [ -f "$SCRIPT_DIR/examples/$ARG" ]; then
        PY_FILE="$SCRIPT_DIR/examples/$ARG"
    else
        echo "ERROR: cannot find '$ARG'"
        echo "       Pass the path to the .py file, or compile first with ./compile.sh"
        exit 1
    fi
else
    # Use last compiled program
    if [ ! -f "$LAST_FILE" ]; then
        echo "ERROR: no program has been compiled yet."
        echo "       Run ./compile.sh <source.sl> first."
        exit 1
    fi
    PY_FILE="$(cat "$LAST_FILE")"
    if [ ! -f "$PY_FILE" ]; then
        echo "ERROR: last compiled file not found: $PY_FILE"
        echo "       Run ./compile.sh <source.sl> again."
        exit 1
    fi
fi

# ── Run ───────────────────────────────────────────────────────────────────────
echo "Running $(basename "$PY_FILE") ..."
echo ""
python3 "$PY_FILE"
