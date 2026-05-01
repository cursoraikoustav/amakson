#!/bin/bash

# Kart Application API Test Script
# This script tests all the API endpoints of the Kart application

BASE_URL="http://localhost:8080"

echo "=== Kart Application API Test Script ==="
echo "Base URL: $BASE_URL"
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ $2${NC}"
    else
        echo -e "${RED}✗ $2${NC}"
    fi
}

# Function to make HTTP request and check response
test_endpoint() {
    local method=$1
    local url=$2
    local data=$3
    local description=$4

    echo -n "Testing $description... "

    if [ "$method" = "GET" ]; then
        response=$(curl -s -o /dev/null -w "%{http_code}" "$url")
    elif [ "$method" = "POST" ]; then
        response=$(curl -s -o /dev/null -w "%{http_code}" -X POST -H "Content-Type: application/json" -d "$data" "$url")
    elif [ "$method" = "PUT" ]; then
        response=$(curl -s -o /dev/null -w "%{http_code}" -X PUT -H "Content-Type: application/json" -d "$data" "$url")
    elif [ "$method" = "DELETE" ]; then
        response=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$url")
    fi

    if [ $response -ge 200 ] && [ $response -lt 300 ]; then
        print_status 0 "SUCCESS ($response)"
        return 0
    else
        print_status 1 "FAILED ($response)"
        return 1
    fi
}

echo "1. Testing Items API"
echo "==================="

# Generate sample items
test_endpoint "GET" "$BASE_URL/items/generate" "" "Generate Sample Items"

# Get all items
test_endpoint "GET" "$BASE_URL/items/get" "" "Get All Items"

# Create a new item
CREATE_ITEM_DATA='{
  "title": "Test Item",
  "description": "Test Description",
  "price": "19.99"
}'
test_endpoint "POST" "$BASE_URL/items/create" "$CREATE_ITEM_DATA" "Create Item"

# Get all items again to get the created item ID
echo "Getting item list to extract ID for further tests..."
ITEM_RESPONSE=$(curl -s "$BASE_URL/items/get")
ITEM_ID=$(echo $ITEM_RESPONSE | grep -o '"id":"[^"]*"' | head -1 | cut -d'"' -f4)

if [ -n "$ITEM_ID" ]; then
    echo "Found item ID: $ITEM_ID"

    # Update the item
    UPDATE_ITEM_DATA='{
      "title": "Updated Test Item",
      "description": "Updated Description",
      "price": "29.99"
    }'
    test_endpoint "PUT" "$BASE_URL/items/update/$ITEM_ID" "$UPDATE_ITEM_DATA" "Update Item"
else
    echo -e "${YELLOW}Warning: Could not extract item ID for update/delete tests${NC}"
fi

echo ""
echo "2. Testing Orders API"
echo "====================="

# Create sample order
test_endpoint "POST" "$BASE_URL/order/create-sample" "" "Create Sample Order"

# Get all orders
test_endpoint "GET" "$BASE_URL/order/all" "" "Get All Orders"

# Get order list to extract ID
echo "Getting order list to extract ID for further tests..."
ORDER_RESPONSE=$(curl -s "$BASE_URL/order/all")
ORDER_ID=$(echo $ORDER_RESPONSE | grep -o '"id":"[^"]*"' | head -1 | cut -d'"' -f4)

if [ -n "$ORDER_ID" ]; then
    echo "Found order ID: $ORDER_ID"

    # Get order by ID
    test_endpoint "GET" "$BASE_URL/order/$ORDER_ID" "Get Order by ID"

    # Update order
    UPDATE_ORDER_DATA='{
      "checkout": false,
      "orderItemDtos": [
        {
          "itemId": "'$ITEM_ID'",
          "quantity": 3
        }
      ]
    }'
    test_endpoint "PUT" "$BASE_URL/order/$ORDER_ID" "$UPDATE_ORDER_DATA" "Update Order"

    # Delete order
    test_endpoint "DELETE" "$BASE_URL/order/$ORDER_ID" "Delete Order"
else
    echo -e "${YELLOW}Warning: Could not extract order ID for update/delete tests${NC}"
fi

# Create order with JSON payload
if [ -n "$ITEM_ID" ]; then
    CREATE_ORDER_DATA='{
      "checkout": true,
      "orderItemDtos": [
        {
          "itemId": "'$ITEM_ID'",
          "quantity": 1
        }
      ]
    }'
    test_endpoint "POST" "$BASE_URL/order/create" "$CREATE_ORDER_DATA" "Create Order with JSON"
fi

echo ""
echo "=== Test Summary ==="
echo "All API endpoints have been tested."
echo "Check the output above for success/failure status."
echo ""
echo "To run individual tests manually, use the curl commands from API_DOCUMENTATION.md"
