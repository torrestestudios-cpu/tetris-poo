@echo off
if not exist out mkdir out
javac -encoding UTF-8 -d out -sourcepath src;test test\tetris\pruebas\EjecutarPruebas.java || exit /b 1
java -cp out tetris.pruebas.EjecutarPruebas
