@echo off
cd /d "%~dp0\.."
if not exist out mkdir out
if not exist data mkdir data
javac -encoding UTF-8 -d out src\MergeSort.java src\GenerateDataset.java
if errorlevel 1 exit /b 1
java -cp out GenerateDataset
java -Xmx2g -cp out MergeSort
python scripts\tao_bao_cao.py
pause
