#!/bin/sh
# Compiles the system, runs the sample day and the tests, and saves both outputs.
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out output
javac --release 11 -Xlint:all -d out $(find src test -name '*.java')
java -cp out healthcentre.app.HealthCentreApp 2027-01-04 TBM input/day1.txt > output/day1.txt
java -cp out healthcentre.test.CoreTest > output/CoreTest.txt
tail -n 1 output/CoreTest.txt
