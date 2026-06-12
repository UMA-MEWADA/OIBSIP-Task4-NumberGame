@echo off
title Number Guessing Game - OIBSIP Task 2 - Uma Mewada
color 0D
echo.
echo  ===================================
echo   Number Guessing Game
echo   OIBSIP Task 2 - Uma Mewada
echo  ===================================
echo.

set JAVAC="C:\Users\a2z\AppData\Roaming\Code\User\globalStorage\pleiades.java-extension-pack-jdk\java\latest\bin\javac.exe"
set JAVA="C:\Users\a2z\AppData\Roaming\Code\User\globalStorage\pleiades.java-extension-pack-jdk\java\latest\bin\java.exe"

echo [1/2] Compiling...
cd src
%JAVAC% game\NumberGuessingGame.java
if %errorlevel% neq 0 ( echo Compilation failed! & pause & exit /b 1 )
echo Done!

echo [2/2] Launching game...
%JAVA% game.NumberGuessingGame
cd ..
pause
