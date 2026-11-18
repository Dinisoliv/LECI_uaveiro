
#!/usr/bin/env bash

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

BUILD_DIR="$SCRIPT_DIR/build"

echo "Cleaning project ..."

# remove build directory

if [ -d "$BUILD_DIR" ]; then
    rm -rf "$BUILD_DIR"
    echo "  removed build/"
fi

# remove generated python files

find "$SCRIPT_DIR/examples" \
    -type f \
    -name "*.py" \
    | while read -r file
do
    rel="${file#$SCRIPT_DIR/}"

    rm "$file"

    echo "  removed $rel"
done

find "$SCRIPT_DIR/runtime_err" \
    -type f \
    -name "*.py" \
    | while read -r file
do
    rel="${file#$SCRIPT_DIR/}"

    rm "$file"

    echo "  removed $rel"
done

find "$SCRIPT_DIR/compile_err" \
    -type f \
    -name "*.py" \
    | while read -r file
do
    rel="${file#$SCRIPT_DIR/}"

    rm "$file"

    echo "  removed $rel"
done

echo "Done."
