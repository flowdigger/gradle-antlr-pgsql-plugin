SELECT id, name
FROM customers
WHERE status = 'ACTIVE'
ORDER BY created_at DESC
LIMIT 10;
