@echo off
rem ==================================================================================
rem  Builds Weather Instruments for every supported Minecraft version and every loader.
rem  The finished jars are collected in the dist\ folder.
rem  Same as `gradlew buildAllTargets`; kept for people used to the script.
rem  Usage: scripts\build-all.bat   (run from the project root or from this folder)
rem ==================================================================================
setlocal
cd /d "%~dp0.."
call gradlew.bat buildAllTargets || exit /b 1
endlocal
