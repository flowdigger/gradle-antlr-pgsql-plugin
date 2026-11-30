INSERT INTO customers (id, name) VALUES (1, 'Ada');
CREATE VIEW customer_names AS SELECT id, name FROM customers;
SELECT id, name FROM customers WHERE id = 1;
