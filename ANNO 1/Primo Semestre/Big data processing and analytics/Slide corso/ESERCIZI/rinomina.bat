@echo off
setlocal enabledelayedexpansion

set /p prefisso=Inserisci il prefisso da aggiungere (es. ex15_): 

for %%f in (*.java) do (
    ren "%%f" "!prefisso!%%~nf.txt"
)

echo Fatto!
pause