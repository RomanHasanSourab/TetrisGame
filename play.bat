@echo off
echo === TETRIS GAME ===
echo.
echo Classic Tetris-style block falling game!
echo Controls: A/D (move), S (drop), W (rotate), P (pause), Q (quit)
echo.
echo Trying to compile and run...

REM Try to compile and run
javac TetrisGame.java 2>nul
if exist TetrisGame.class (
    echo Compilation successful! Starting Tetris game...
    echo.
    java TetrisGame
) else (
    echo Java compiler not found. Please install Java JDK.
    echo.
    echo Alternative: Copy the TetrisGame.java code to an online compiler:
    echo Visit: https://www.jdoodle.com/online-java-compiler/
    echo.
    echo This Tetris game features:
    echo - Continuous falling blocks (7 classic Tetris pieces)
    echo - Real-time controls with keyboard
    echo - Score and level system
    echo - Line clearing mechanics
    echo - Increasing difficulty
)

echo.
pause