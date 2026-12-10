#!/bin/sh
cd "$(dirname "$0")"
./compile.sh || exit 1
mkdir -p out-tests
javac -encoding UTF-8 -cp out -d out-tests tests/parc/TestsParc.java && java -cp out:out-tests parc.TestsParc
