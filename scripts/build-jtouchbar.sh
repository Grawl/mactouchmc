#!/usr/bin/env bash
# Rebuilds libs/jtouchbar-1.0.0.jar: the upstream jTouchBar Java classes plus a universal
# (x86_64 + arm64) libJTouchBar.dylib compiled from pinned Thizzer/jtouchbar source.
# scripts/patches/jtouchbar-button-tweaks.patch adds TouchBarButton.setPreferredWidth, per-button title colour, transparent bezel and clearing the bezel when no colour is set.
set -euo pipefail

JT_REPO="https://github.com/Thizzer/jtouchbar.git"
JT_COMMIT="ee71253df2b49c50dc76b5330dd86648f774c4e6"
JT_MAVEN="https://repo1.maven.org/maven2/com/thizzer/jtouchbar/jtouchbar/1.0.0/jtouchbar-1.0.0.jar"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PATCH="$ROOT/scripts/patches/jtouchbar-button-tweaks.patch"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

if [ -n "${JT_SRC:-}" ] && [ -d "$JT_SRC" ]; then
	SRC="$JT_SRC"
else
	git clone --quiet "$JT_REPO" "$WORK/jtouchbar"
	git -C "$WORK/jtouchbar" checkout --quiet "$JT_COMMIT"
	SRC="$WORK/jtouchbar"
fi

if [ -z "${JAVA_HOME:-}" ]; then
	JAVA_HOME="$(/usr/libexec/java_home -v 21)"
fi

# Apply the preferred-width patch unless the checkout already carries it.
if git -C "$SRC" apply --check "$PATCH" 2>/dev/null; then
	git -C "$SRC" apply "$PATCH"
elif ! git -C "$SRC" apply --reverse --check "$PATCH" 2>/dev/null; then
	echo "Cannot apply $PATCH to $SRC" >&2
	exit 1
fi

# Upstream includes <JavaVM/JavaVM.h>, which Xcode maps to the JDK's jni.h.
mkdir -p "$SRC/compat/JavaVM"
printf '#include <jni.h>\n' > "$SRC/compat/JavaVM/JavaVM.h"

clang++ -arch arm64 -arch x86_64 -mmacosx-version-min=10.14 -dynamiclib -std=c++17 -framework Cocoa \
	-I"$SRC/compat" -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/darwin" \
	-I"$SRC/src/main/objective-c++" -I"$SRC/src/main/objective-c++/Bridged" -I"$SRC/src/main/objective-c++/Bridged/JNI" \
	-o "$WORK/libJTouchBar.dylib" \
	"$SRC"/src/main/objective-c++/JavaTouchBarResponder.mm \
	"$SRC"/src/main/objective-c++/Bridged/*.mm \
	"$SRC"/src/main/objective-c++/Bridged/JNI/*.mm \
	-x objective-c++ "$SRC/src/main/objective-c++/Bridged/JNI/JTouchBarJNI.cpp"

curl -fsSL -o "$WORK/jtouchbar-1.0.0.jar" "$JT_MAVEN"
mkdir -p "$WORK/jar/lib"
unzip -q "$WORK/jtouchbar-1.0.0.jar" -d "$WORK/jar" -x 'META-INF/*' 'lib/*'
cp "$WORK/libJTouchBar.dylib" "$WORK/jar/lib/libJTouchBar.dylib"
"$JAVA_HOME/bin/javac" -nowarn -cp "$WORK/jtouchbar-1.0.0.jar" -d "$WORK/jar" \
	"$SRC/src/main/java/com/thizzer/jtouchbar/item/view/TouchBarButton.java"
(cd "$WORK/jar" && jar --create --file "$ROOT/libs/jtouchbar-1.0.0.jar" .)
echo "Wrote $ROOT/libs/jtouchbar-1.0.0.jar"
