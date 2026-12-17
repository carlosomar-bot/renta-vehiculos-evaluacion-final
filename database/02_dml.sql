INSERT INTO vehicle_categories (name, description, daily_rate)
VALUES
    ('ECONOMICO', 'Vehiculos compactos de bajo consumo', 650.00),
    ('SEDAN', 'Vehiculos sedan para ciudad y carretera', 900.00),
    ('SUV', 'Camionetas familiares y de carga ligera', 1350.00)
ON CONFLICT (name) DO NOTHING;

INSERT INTO employees (employee_number, full_name, birth_date, phone_number, password_hash, role)
VALUES
    ('EMP-001', 'Carlos Omar Gonzalez', DATE '1991-04-12', '5512345678', '$2a$10$ejemploHashEmpleado001', 'EMPLOYEE'),
    ('EMP-002', 'Laura Mendez Ruiz', DATE '1994-08-25', '5598765432', '$2a$10$ejemploHashEmpleado002', 'EMPLOYEE')
ON CONFLICT (employee_number) DO NOTHING;
INSERT INTO customers (full_name, address, birth_date, phone_number)
SELECT 'Andres Soto Luna', 'Av. Eduardo Molina 410, CDMX', DATE '1992-05-14', '5522334455'
WHERE NOT EXISTS (SELECT 1 FROM customers WHERE full_name = 'Andres Soto Luna' AND phone_number = '5522334455');

INSERT INTO customers (full_name, address, birth_date, phone_number)
SELECT 'Mariana Rios Vega', 'Calz. de Guadalupe 120, CDMX', DATE '1995-09-22', '5566778899'
WHERE NOT EXISTS (SELECT 1 FROM customers WHERE full_name = 'Mariana Rios Vega' AND phone_number = '5566778899');

INSERT INTO vehicles (license_plate, brand, model, model_year, characteristics, category_id, daily_rate, status, has_mechanical_fault, fault_notes)
SELECT 'ABC-123-A', 'Nissan', 'Versa', 2023, '4 puertas, automatico, aire acondicionado', vc.id, 880.00, 'AVAILABLE', FALSE, NULL
FROM vehicle_categories vc
WHERE vc.name = 'SEDAN'
ON CONFLICT (license_plate) DO NOTHING;

INSERT INTO vehicles (license_plate, brand, model, model_year, characteristics, category_id, daily_rate, status, has_mechanical_fault, fault_notes)
SELECT 'DEF-456-B', 'Kia', 'Soul', 2022, '5 puertas, automatico, camara de reversa', vc.id, 950.00, 'MAINTENANCE', TRUE, 'Revision de suspension delantera'
FROM vehicle_categories vc
WHERE vc.name = 'ECONOMICO'
ON CONFLICT (license_plate) DO NOTHING;




