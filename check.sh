#!/usr/bin/env bash
set -eu
mkdir -p out/check
java -jar deps/ecj-3.39.0.jar -17 -proc:none -d out/check app/Changes.java CheckUpdates.java
java -ea -cp out/check party.en.local.CheckUpdates
