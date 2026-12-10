#!/bin/sh
cd "$(dirname "$0")"
[ -d out ] || ./compile.sh || exit 1
java -cp out parc.Main "$@"
