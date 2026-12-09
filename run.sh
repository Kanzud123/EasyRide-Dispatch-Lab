#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
exec java -cp 'dist/easyride-dispatch-lab.jar:lib/*' easyride.Main
