@echo off
REM Kart Application Database Setup Script (Windows)
REM This script creates the required PostgreSQL database for the Kart application

echo === Kart Application Database Setup ===
echo.

REM Database configuration
set "DB_NAME=micro"
set "DB_USER=root"
set "DB_PASSWORD=root"
set "DB_HOST=localhost"
set "DB_PORT=5432"

echo Database Configuration:
echo   Name: %DB_NAME%
echo   User: %DB_USER%
echo   Host: %DB_HOST%:%DB_PORT%
echo.

REM Check if PostgreSQL is running
echo Checking PostgreSQL connection...
pg_isready -h %DB_HOST% -p %DB_PORT% >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ PostgreSQL is not running on %DB_HOST%:%DB_PORT%
    echo Please start PostgreSQL service first.
    pause
    exit /b 1
)

echo ✅ PostgreSQL is running

REM Check if database already exists
echo Checking if database '%DB_NAME%' exists...
psql -h %DB_HOST% -p %DB_PORT% -U postgres -lqt | findstr /r /c:" %DB_NAME% " >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Database '%DB_NAME%' already exists
) else (
    echo Creating database '%DB_NAME%'...
    createdb -h %DB_HOST% -p %DB_PORT% -U postgres %DB_NAME% 2>nul
    if %errorlevel% equ 0 (
        echo ✅ Database '%DB_NAME%' created successfully
    ) else (
        echo ❌ Failed to create database '%DB_NAME%'
        echo Trying with psql...
        psql -h %DB_HOST% -p %DB_PORT% -U postgres -c "CREATE DATABASE %DB_NAME%;" 2>nul
        if %errorlevel% equ 0 (
            echo ✅ Database '%DB_NAME%' created successfully with psql
        ) else (
            echo ❌ Failed to create database. Please create it manually:
            echo   psql -U postgres -c "CREATE DATABASE %DB_NAME%;"
            pause
            exit /b 1
        )
    )
)

REM Check if user exists and create if needed
echo Checking if user '%DB_USER%' exists...
psql -h %DB_HOST% -p %DB_PORT% -U postgres -c "SELECT 1 FROM pg_roles WHERE rolname='%DB_USER%';" | findstr "1" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ User '%DB_USER%' already exists
) else (
    echo Creating user '%DB_USER%'...
    psql -h %DB_HOST% -p %DB_PORT% -U postgres -c "CREATE USER %DB_USER% WITH PASSWORD '%DB_PASSWORD%';" 2>nul
    if %errorlevel% equ 0 (
        echo ✅ User '%DB_USER%' created successfully
    ) else (
        echo ❌ Failed to create user '%DB_USER%'
        pause
        exit /b 1
    )
)

REM Grant privileges
echo Granting privileges on database '%DB_NAME%' to user '%DB_USER%'...
psql -h %DB_HOST% -p %DB_PORT% -U postgres -c "GRANT ALL PRIVILEGES ON DATABASE %DB_NAME% TO %DB_USER%;" 2>nul
if %errorlevel% equ 0 (
    echo ✅ Privileges granted successfully
) else (
    echo ❌ Failed to grant privileges
    pause
    exit /b 1
)

REM Test connection
echo Testing connection to database...
psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -d %DB_NAME% -c "SELECT version();" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Database connection successful
) else (
    echo ❌ Database connection failed
    echo Please check your PostgreSQL configuration
    pause
    exit /b 1
)

echo.
echo === Database Setup Complete ===
echo You can now start the Kart application:
echo   .\gradlew.bat bootRun
echo.
echo Expected startup logs:
echo   INFO --- o.f.core.internal.command.DbMigrate : Migrating schema "public" to version "1"
echo   INFO --- o.f.core.internal.command.DbMigrate : Successfully applied 1 migration to schema "public"
echo.
pause
