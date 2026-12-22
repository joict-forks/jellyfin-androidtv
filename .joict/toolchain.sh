#!/usr/bin/env bash
# toolchain.sh <upstream checkout>: the JDK upstream names in .tools-versions.
# The runner image has the Android SDK.
sed -n 's/^java \([0-9][0-9.]*\).*/java=\1/p' "$1/.tools-versions"
