#!/bin/sh
set -eu

ROOT="$(cd "$SRCROOT/.." && pwd)"
CARGO_BIN="${CARGO:-$HOME/.cargo/bin/cargo}"
if [ ! -x "$CARGO_BIN" ]; then
    CARGO_BIN="$(command -v cargo || true)"
fi
if [ -z "$CARGO_BIN" ]; then
    echo "Rust cargo was not found; install Rust or set CARGO to its path" >&2
    exit 1
fi

PROFILE=debug
PROFILE_FLAG=
if [ "$CONFIGURATION" = "Release" ]; then
    PROFILE=release
    PROFILE_FLAG=--release
fi

set --
for ARCH in $ARCHS; do
    case "$PLATFORM_NAME/$ARCH" in
        iphoneos/arm64) TARGET=aarch64-apple-ios ;;
        iphonesimulator/arm64) TARGET=aarch64-apple-ios-sim ;;
        iphonesimulator/x86_64) TARGET=x86_64-apple-ios ;;
        *) echo "Unsupported iOS architecture: $PLATFORM_NAME/$ARCH" >&2; exit 1 ;;
    esac

    CARGO_TARGET_DIR="$ROOT/target" "$CARGO_BIN" build --manifest-path "$ROOT/Cargo.toml" --lib --target "$TARGET" $PROFILE_FLAG
    set -- "$@" "$ROOT/target/$TARGET/$PROFILE/libytm_rs.a"
done

mkdir -p "$BUILT_PRODUCTS_DIR"
if [ "$#" -eq 1 ]; then
    cp "$1" "$BUILT_PRODUCTS_DIR/libytm_rs.a"
else
    xcrun lipo -create "$@" -output "$BUILT_PRODUCTS_DIR/libytm_rs.a"
fi
