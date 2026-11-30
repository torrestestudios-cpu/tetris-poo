#!/bin/sh
mkdir -p out
javac -encoding UTF-8 -d out -sourcepath src:test test/tetris/pruebas/EjecutarPruebas.java || exit 1
java -cp out tetris.pruebas.EjecutarPruebas
