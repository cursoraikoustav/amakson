@echo off
REM Kart Application API Test Script (Windows)
REM This script tests all the API endpoints of the Kart application

setlocal enabledelayedexpansion

set "BASE_URL=http://localhost:8080"

echo === Kart Application API Test Script ===
echo Base URL: %BASE_URL%
echo.

REM Colors for Windows (limited support)
REM We'll use simple text indicators

echo 1. Testing Items API
echo ===================

echo Testing Generate Sample Items...
curl -s -o nul -w "Response Code: %%{http_code}\n" "%BASE_URL%/items/generate"
echo.

echo Testing Get All Items...
curl -s -o nul -w "Response Code: %%{http_code}\n" "%BASE_URL%/items/get"
echo.

echo Testing Create Item...
curl -s -o nul -w "Response Code: %%{http_code}\n" -X POST -H "Content-Type: application/json" -d "{\"title\":\"Test Item\",\"description\":\"Test Description\",\"price\":\"19.99\"}" "%BASE_URL%/items/create"
echo.

echo Getting item list to extract ID for further tests...
for /f "tokens=*" %%i in ('curl -s "%BASE_URL%/items/get" ^| findstr /r /c:"\"id\":\"[^\"]*\""') do (
    set "ITEM_LINE=%%i"
    goto :found_item
)

:found_item
REM Extract UUID from the line (this is a simplified extraction)
for /f "tokens=3 delims=\":\"" %%a in ("%ITEM_LINE%") do set "ITEM_ID=%%a"
echo Found item ID: %ITEM_ID%

if defined ITEM_ID (
    echo Testing Update Item...
    curl -s -o nul -w "Response Code: %%{http_code}\n" -X PUT -H "Content-Type: application/json" -d "{\"title\":\"Updated Test Item\",\"description\":\"Updated Description\",\"price\":\"29.99\"}" "%BASE_URL%/items/update/%ITEM_ID%"
    echo.

    echo Testing Delete Item...
    curl -s -o nul -w "Response Code: %%{http_code}\n" -X DELETE "%BASE_URL%/items/delete/%ITEM_ID%"
    echo.
) else (
    echo Warning: Could not extract item ID for update/delete tests
)

echo.
echo 2. Testing Orders API
echo ====================

echo Testing Create Sample Order...
curl -s -o nul -w "Response Code: %%{http_code}\n" -X POST "%BASE_URL%/order/create-sample"
echo.

echo Testing Get All Orders...
curl -s -o nul -w "Response Code: %%{http_code}\n" "%BASE_URL%/order/all"
echo.

echo Getting order list to extract ID for further tests...
for /f "tokens=*" %%i in ('curl -s "%BASE_URL%/order/all" ^| findstr /r /c:"\"id\":\"[^\"]*\""') do (
    set "ORDER_LINE=%%i"
    goto :found_order
)

:found_order
REM Extract UUID from the line (this is a simplified extraction)
for /f "tokens=3 delims=\":\"" %%a in ("%ORDER_LINE%") do set "ORDER_ID=%%a"
echo Found order ID: %ORDER_ID%

if defined ORDER_ID (
    echo Testing Get Order by ID...
    curl -s -o nul -w "Response Code: %%{http_code}\n" "%BASE_URL%/order/%ORDER_ID%"
    echo.

    echo Testing Update Order...
    curl -s -o nul -w "Response Code: %%{http_code}\n" -X PUT -H "Content-Type: application/json" -d "{\"checkout\":false,\"orderItemDtos\":[{\"itemId\":\"%ITEM_ID%\",\"quantity\":3}]}" "%BASE_URL%/order/%ORDER_ID%"
    echo.

    echo Testing Delete Order...
    curl -s -o nul -w "Response Code: %%{http_code}\n" -X DELETE "%BASE_URL%/order/%ORDER_ID%"
    echo.
) else (
    echo Warning: Could not extract order ID for update/delete tests
)

if defined ITEM_ID (
    echo Testing Create Order with JSON...
    curl -s -o nul -w "Response Code: %%{http_code}\n" -X POST -H "Content-Type: application/json" -d "{\"checkout\":true,\"orderItemDtos\":[{\"itemId\":\"%ITEM_ID%\",\"quantity\":1}]}" "%BASE_URL%/order/create"
    echo.
)

echo.
echo === Test Summary ===
echo All API endpoints have been tested.
echo Check the response codes above (200-299 = success).
echo.
echo To run individual tests manually, use the curl commands from API_DOCUMENTATION.md
echo.
pause
