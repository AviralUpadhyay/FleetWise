-- =====================================================
-- Project: FleetWise
-- Description: Smart Fleet Management System
-- Database: MySQL
-- Author: Aviral Upadhyay
-- =====================================================

CREATE DATABASE IF NOT EXISTS fleet_management;

USE fleet_management;

-- =====================================================
-- 1. Vehicles Table
-- =====================================================

CREATE TABLE vehicles (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          registration_number VARCHAR(20) NOT NULL UNIQUE,
                          model VARCHAR(100) NOT NULL,
                          status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
                          manufacturer VARCHAR(100),
                          vehicle_type VARCHAR(50) NOT NULL,
                          capacity DECIMAL(10,2) NOT NULL,
                          fuel_type VARCHAR(30) NOT NULL,

                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,

                          CONSTRAINT chk_vehicle_capacity
                              CHECK (capacity > 0),

                          CONSTRAINT chk_vehicle_status
                              CHECK (status IN (
                                                'AVAILABLE',
                                                'ASSIGNED',
                                                'IN_MAINTENANCE',
                                                'OUT_OF_SERVICE'
                                  ))
);

-- =====================================================
-- 2. Users Table
-- =====================================================

CREATE TABLE users (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       email VARCHAR(100) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT chk_user_role
                           CHECK (role IN ('ADMIN', 'MANAGER', 'DRIVER'))
);

-- =====================================================
-- 3. Drivers Table
-- =====================================================

CREATE TABLE drivers (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         user_id BIGINT NOT NULL UNIQUE,
                         name VARCHAR(100) NOT NULL,
                         phone VARCHAR(15) UNIQUE,
                         license_number VARCHAR(50) NOT NULL UNIQUE,
                         availability VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',

                         FOREIGN KEY (user_id) REFERENCES users(id),

                         CHECK (availability IN (
                                                 'AVAILABLE',
                                                 'ASSIGNED',
                                                 'UNAVAILABLE'
                             ))
);

-- =====================================================
-- 4. Delivery Requests Table
-- =====================================================

CREATE TABLE delivery_requests (
                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                   pickup_location VARCHAR(255) NOT NULL,
                                   destination VARCHAR(255) NOT NULL,
                                   requested_date DATETIME NOT NULL,
                                   required_capacity DECIMAL(10,2) NOT NULL,
                                   status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                                   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                                   CHECK (required_capacity > 0),

                                   CHECK (status IN (
                                                     'PENDING',
                                                     'SCHEDULED',
                                                     'IN_PROGRESS',
                                                     'COMPLETED',
                                                     'CANCELLED'
                                       ))
);

-- =====================================================
-- 5. Trips Table
-- =====================================================

CREATE TABLE trips (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       vehicle_id BIGINT NOT NULL,
                       driver_id BIGINT NOT NULL,
                       request_id BIGINT NOT NULL UNIQUE,

                       start_time DATETIME NOT NULL,
                       expected_end_time DATETIME NOT NULL,
                       actual_end_time DATETIME,

                       status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                       FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
                       FOREIGN KEY (driver_id) REFERENCES drivers(id),
                       FOREIGN KEY (request_id) REFERENCES delivery_requests(id),

                       CHECK (expected_end_time > start_time),

                       CHECK (status IN (
                                         'SCHEDULED',
                                         'IN_PROGRESS',
                                         'COMPLETED',
                                         'CANCELLED'
                           ))
);

-- =====================================================
-- 6. Maintenance Records Table
-- =====================================================

CREATE TABLE maintenance_records (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     vehicle_id BIGINT NOT NULL,
                                     maintenance_date DATE NOT NULL,
                                     description VARCHAR(500),
                                     cost DECIMAL(10,2) NOT NULL DEFAULT 0,
                                     status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',

                                     FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),

                                     CHECK (cost >= 0),

                                     CHECK (status IN (
                                                       'SCHEDULED',
                                                       'IN_PROGRESS',
                                                       'COMPLETED'
                                         ))
);

-- =====================================================
-- 7. Trip Stops Table
-- =====================================================

CREATE TABLE trip_stops (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            trip_id BIGINT NOT NULL,
                            location VARCHAR(255) NOT NULL,
                            stop_order INT NOT NULL,
                            arrival_time DATETIME,
                            status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

                            FOREIGN KEY (trip_id) REFERENCES trips(id),

                            UNIQUE (trip_id, stop_order),

                            CHECK (stop_order > 0),

                            CHECK (status IN (
                                              'PENDING',
                                              'ARRIVED',
                                              'COMPLETED'
                                ))
);

-- =====================================================
-- 8. Database Indexes
-- =====================================================

CREATE INDEX idx_vehicle_status
    ON vehicles(status);

CREATE INDEX idx_driver_availability
    ON drivers(availability);

CREATE INDEX idx_trip_vehicle_time
    ON trips(vehicle_id, start_time, expected_end_time);

CREATE INDEX idx_trip_driver_time
    ON trips(driver_id, start_time, expected_end_time);

CREATE INDEX idx_trip_status
    ON trips(status);