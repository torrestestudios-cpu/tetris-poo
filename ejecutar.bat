@echo off
if not exist out mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\tetris\Main.java || exit /b 1
java -cp out tetris.Main %*
