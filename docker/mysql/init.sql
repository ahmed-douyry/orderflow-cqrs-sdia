CREATE DATABASE IF NOT EXISTS customer_query;
CREATE DATABASE IF NOT EXISTS inventory_query;
CREATE DATABASE IF NOT EXISTS order_query;
GRANT ALL ON customer_query.* TO 'orderflow'@'%';
GRANT ALL ON inventory_query.* TO 'orderflow'@'%';
GRANT ALL ON order_query.* TO 'orderflow'@'%';
