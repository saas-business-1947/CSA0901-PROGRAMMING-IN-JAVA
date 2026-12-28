#!/bin/sh
# Compiles the extended system, runs both sample days and all tests, and saves the outputs.
set -e
cd "$(dirname "$0")"
OLD=../Q9_Encapsulation_Packages
rm -rf out && mkdir -p out/new out/old output
javac --release 11 -Xlint:all -d out/new $(find src test -name '*.java')
javac --release 11 -d out/old $(find $OLD/src -name '*.java')

APP=healthcentre.app.HealthCentreApp
java -cp out/new $APP 2027-01-04 TBM input/day1.txt > output/day1.txt
java -cp out/new $APP 2027-01-04 TBM input/day2_extension.txt > output/day2_extension.txt
java -cp out/old $APP 2027-01-04 TBM input/tele_on_original.txt > output/tele_on_original.txt

java -cp out/new healthcentre.test.CoreTest > output/CoreTest.txt
java -cp out/new healthcentre.test.ExtensionTest > output/ExtensionTest.txt
tail -n 1 output/CoreTest.txt
tail -n 1 output/ExtensionTest.txt

# Regression evidence: the core test file is the one from Q9, and day 1 gives the same results.
cmp $OLD/test/healthcentre/test/CoreTest.java test/healthcentre/test/CoreTest.java && echo "CoreTest.java is identical to Q9"
java -cp out/old $APP 2027-01-04 TBM input/day1.txt | diff - output/day1.txt > output/day1_changes.txt || true
cat output/day1_changes.txt
