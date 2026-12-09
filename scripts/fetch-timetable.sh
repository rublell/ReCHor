#!/usr/bin/env sh
# Downloads the weekly Swiss timetable used by ReChor (~270 MB unpacked) into timetables/.
set -eu

URL="https://github.com/rublell/ReCHor/releases/download/timetable-2025-05-05/timetable-05-05.zip"
cd "$(dirname "$0")/.."

if [ -d timetables/timetable-05-05 ]; then
    echo "Timetable already present in timetables/timetable-05-05"
    exit 0
fi

mkdir -p timetables
curl -fL --progress-bar -o timetables/timetable-05-05.zip "$URL"
unzip -q timetables/timetable-05-05.zip -d timetables
rm timetables/timetable-05-05.zip
echo "Timetable installed in timetables/timetable-05-05"
