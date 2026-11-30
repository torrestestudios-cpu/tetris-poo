#!/bin/sh
mkdir -p out
javac -encoding UTF-8 -d out -sourcepath src src/tetris/Main.java || exit 1
java -cp out tetris.Main "$@"
