#!/bin/bash
# ==========================================================
# collect_aars.sh
# Collect all built AARs from submodules into /all_aar_libs
# ==========================================================

set -e

# Where to collect all AARs
OUTPUT_DIR="./all_aar_libs"

# Clean output folder
rm -rf "$OUTPUT_DIR"
mkdir -p "$OUTPUT_DIR"

echo "🔍 Searching for all .aar files..."

# Find all AARs under build/outputs/aar or tflite AARs
find . -type f \( \
    -path "*/build/outputs/aar/*.aar" -o \
    -path "*/build/intermediates/local_aar_for_lint/release/out.aar" -o \
    -path "*/stripecardscan-tflite/*.aar" \
\) | while read -r AAR_PATH; do
    # Extract a readable file name (module + file name)
    MODULE_NAME=$(echo "$AAR_PATH" | sed -E 's|^\./||; s|/build.*||; s|/|-|g')
    FILE_NAME=$(basename "$AAR_PATH")
    DEST_NAME="${MODULE_NAME}-${FILE_NAME}"

    cp "$AAR_PATH" "$OUTPUT_DIR/$DEST_NAME"
    echo "✅ Copied: $DEST_NAME"
done

echo ""
echo "🎉 Done! All AARs are collected in: $OUTPUT_DIR"
echo "You can now copy them into your app/libs folder."
