@echo off
setlocal

if not defined GOOGLE_API_KEY (
    echo GOOGLE_API_KEY is not set.
    echo Set it with: set GOOGLE_API_KEY=your-key
    exit /b 1
)

call mvnw.cmd spring-boot:run
endlocal
