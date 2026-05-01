#!/bin/bash

# Kart Application Database Setup Script
# This script creates the required PostgreSQL database for the Kart application

echo "=== Kart Application Database Setup ==="
echo ""

# Database configuration
DB_NAME="micro"
DB_USER="root"
DB_PASSWORD="root"
DB_HOST="localhost"
DB_PORT="5432"

echo "Database Configuration:"
echo "  Name: $DB_NAME"
echo "  User: $DB_USER"
echo "  Host: $DB_HOST:$DB_PORT"
echo ""

# Check if PostgreSQL is running
echo "Checking PostgreSQL connection..."
if ! pg_isready -h $DB_HOST -p $DB_PORT >/dev/null 2>&1; then
    echo "❌ PostgreSQL is not running on $DB_HOST:$DB_PORT"
    echo "Please start PostgreSQL service first."
    exit 1
fi

echo "✅ PostgreSQL is running"

# Check if database already exists
echo "Checking if database '$DB_NAME' exists..."
if psql -h $DB_HOST -p $DB_PORT -U postgres -lqt | cut -d \| -f 1 | grep -qw $DB_NAME; then
    echo "✅ Database '$DB_NAME' already exists"
else
    echo "Creating database '$DB_NAME'..."
    if createdb -h $DB_HOST -p $DB_PORT -U postgres $DB_NAME; then
        echo "✅ Database '$DB_NAME' created successfully"
    else
        echo "❌ Failed to create database '$DB_NAME'"
        echo "Trying with psql..."
        if psql -h $DB_HOST -p $DB_PORT -U postgres -c "CREATE DATABASE $DB_NAME;"; then
            echo "✅ Database '$DB_NAME' created successfully with psql"
        else
            echo "❌ Failed to create database. Please create it manually:"
            echo "  psql -U postgres -c \"CREATE DATABASE $DB_NAME;\""
            exit 1
        fi
    fi
fi

# Check if user exists and create if needed
echo "Checking if user '$DB_USER' exists..."
if psql -h $DB_HOST -p $DB_PORT -U postgres -c "SELECT 1 FROM pg_roles WHERE rolname='$DB_USER';" | grep -q 1; then
    echo "✅ User '$DB_USER' already exists"
else
    echo "Creating user '$DB_USER'..."
    if psql -h $DB_HOST -p $DB_PORT -U postgres -c "CREATE USER $DB_USER WITH PASSWORD '$DB_PASSWORD';"; then
        echo "✅ User '$DB_USER' created successfully"
    else
        echo "❌ Failed to create user '$DB_USER'"
        exit 1
    fi
fi

# Grant privileges
echo "Granting privileges on database '$DB_NAME' to user '$DB_USER'..."
if psql -h $DB_HOST -p $DB_PORT -U postgres -c "GRANT ALL PRIVILEGES ON DATABASE $DB_NAME TO $DB_USER;"; then
    echo "✅ Privileges granted successfully"
else
    echo "❌ Failed to grant privileges"
    exit 1
fi

# Test connection
echo "Testing connection to database..."
if psql -h $DB_HOST -p $DB_PORT -U $DB_USER -d $DB_NAME -c "SELECT version();" >/dev/null 2>&1; then
    echo "✅ Database connection successful"
else
    echo "❌ Database connection failed"
    echo "Please check your PostgreSQL configuration"
    exit 1
fi

echo ""
echo "=== Database Setup Complete ==="
echo "You can now start the Kart application:"
echo "  ./gradlew bootRun"
echo ""
echo "Expected startup logs:"
echo "  INFO --- o.f.core.internal.command.DbMigrate : Migrating schema \"public\" to version \"1\""
echo "  INFO --- o.f.core.internal.command.DbMigrate : Successfully applied 1 migration to schema \"public\""
