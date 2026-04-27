@echo off
set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_202
set WTK_HOME=C:\WTK2.5.2
set SRC_DIR=src
set BUILD_DIR=build
set CLASSES_DIR=%BUILD_DIR%\classes
set PREVERIFIED_DIR=%BUILD_DIR%\preverified
set BIN_DIR=bin
set APP_NAME=RawatJalan
set MIDLET_CLASS=RawatJalanMIDlet

echo [1/5] Cleaning...
if exist %BUILD_DIR% rd /s /q %BUILD_DIR%
if exist %BIN_DIR% rd /s /q %BIN_DIR%
mkdir %CLASSES_DIR%
mkdir %PREVERIFIED_DIR%
mkdir %BIN_DIR%

echo [2/5] Collecting sources...
dir /s /b %SRC_DIR%\*.java > sources.txt

echo [3/5] Compiling...
"%JAVA_HOME%\bin\javac" -bootclasspath "%WTK_HOME%\lib\cldcapi11.jar;%WTK_HOME%\lib\midpapi20.jar" -d %CLASSES_DIR% -source 1.3 -target 1.3 @sources.txt
if %ERRORLEVEL% neq 0 (
    echo Compilation failed!
    exit /b %ERRORLEVEL%
)

echo [4/5] Preverifying...
"%WTK_HOME%\bin\preverify.exe" -classpath "%WTK_HOME%\lib\cldcapi11.jar;%WTK_HOME%\lib\midpapi20.jar" -d %PREVERIFIED_DIR% %CLASSES_DIR%
if %ERRORLEVEL% neq 0 (
    echo Preverification failed!
    exit /b %ERRORLEVEL%
)

echo [5/5] Packaging...
(
echo MIDlet-1: %APP_NAME%, , %MIDLET_CLASS%
echo MIDlet-Name: %APP_NAME%
echo MIDlet-Vendor: Hospital System Inc.
echo MIDlet-Version: 1.0.0
echo MicroEdition-Configuration: CLDC-1.1
echo MicroEdition-Profile: MIDP-2.0
) > manifest.mf

"%JAVA_HOME%\bin\jar" cvfm %BIN_DIR%\%APP_NAME%.jar manifest.mf -C %PREVERIFIED_DIR% .

echo [DONE] Build successful!
echo Generating JAD file...

:: Get the actual file size of the JAR
for %%I in (%BIN_DIR%\%APP_NAME%.jar) do set JAR_SIZE=%%~zI

(
echo MIDlet-1: %APP_NAME%, , %MIDLET_CLASS%
echo MIDlet-Jar-Size: %JAR_SIZE%
echo MIDlet-Jar-URL: %APP_NAME%.jar
echo MIDlet-Name: %APP_NAME%
echo MIDlet-Vendor: Hospital System Inc.
echo MIDlet-Version: 1.0.0
echo MicroEdition-Configuration: CLDC-1.1
echo MicroEdition-Profile: MIDP-2.0
) > %BIN_DIR%\%APP_NAME%.jad

echo [READY] Run with: %WTK_HOME%\bin\emulator.exe -Xdescriptor:%BIN_DIR%\%APP_NAME%.jad
