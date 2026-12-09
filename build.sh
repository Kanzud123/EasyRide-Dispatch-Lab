#!/usr/bin/env sh
# macOS / Linux build: compile, run all tests, then rebuild dist/easyride-dispatch-lab.jar
set -eu
cd "$(dirname "$0")"
rm -rf target/manual
mkdir -p target/manual/classes target/manual/test-classes dist
javac --release 17 -encoding UTF-8 -d target/manual/classes $(find src/main/java -name '*.java')
cp -R src/main/resources/. target/manual/classes/
javac --release 17 -encoding UTF-8 -cp 'target/manual/classes:lib/*:test-lib/*' -d target/manual/test-classes $(find src/test/java -name '*.java')
java -cp 'target/manual/classes:target/manual/test-classes:lib/*:test-lib/*' org.junit.platform.console.ConsoleLauncher execute --scan-class-path --disable-ansi-colors --details=tree --reports-dir=target/test-reports
jar --create --file dist/easyride-dispatch-lab.jar --main-class easyride.Main -C target/manual/classes .
echo "BUILD PASSED. Start the app with: sh run.sh"
