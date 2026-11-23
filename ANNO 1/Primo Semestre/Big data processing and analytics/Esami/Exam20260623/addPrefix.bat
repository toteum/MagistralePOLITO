
@echo off
setlocal EnableDelayedExpansion

title Aggiungi prefisso ai file

echo =====================================
echo       AGGIUNGI PREFISSO AI FILE
echo =====================================
echo.

set /p "PREFISSO=Inserisci il prefisso da aggiungere: "

if not defined PREFISSO (
    echo.
    echo Errore: prefisso non specificato.
    pause
    exit /b
)

echo.
echo Prefisso selezionato: %PREFISSO%
echo.

for %%F in (*) do (
    if not exist "%%~fF\" (
        set "NOME=%%~nxF"

        if not "!NOME!"=="%~nx0" (
            if /i "!NOME:~0,1!" neq "#" (
                ren "%%F" "%PREFISSO%%%F"
                echo Rinominato: %%F
            )
        )
    )
)

echo.
echo =====================================
echo          OPERAZIONE COMPLETATA
echo =====================================
pause
