-- FleetWise Sample Data
-- Vehicle capacity is measured in kilograms (kg).

USE fleet_management;

INSERT INTO vehicles
(registration_number, model, status, manufacturer,
 vehicle_type, capacity, fuel_type)
VALUES
    ('UP70CD5678', 'Mahindra Bolero', 'AVAILABLE',
     'Mahindra', 'PICKUP', 1500, 'DIESEL'),

    ('UP70EF9012', 'Tata 407', 'AVAILABLE',
     'Tata', 'TRUCK', 2500, 'DIESEL'),

    ('UP70GH3456', 'Ashok Leyland', 'AVAILABLE',
     'Ashok Leyland', 'TRUCK', 5000, 'DIESEL'),

    ('UP70IJ7890', 'Eicher Pro', 'IN_MAINTENANCE',
     'Eicher', 'TRUCK', 7000, 'DIESEL'),

    ('UP70KL1234', 'Tata Intra', 'OUT_OF_SERVICE',
     'Tata', 'MINI_TRUCK', 1000, 'DIESEL');