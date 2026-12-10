DROP DATABASE IF EXISTS food_db;
CREATE DATABASE food_db;
USE food_db;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  phone VARCHAR(15),
  password_hash VARCHAR(100) NOT NULL,
  role ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER'
);

CREATE TABLE menu_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  category VARCHAR(40) NOT NULL,
  price DECIMAL(8,2) NOT NULL,
  description VARCHAR(255),
  image VARCHAR(255),
  available TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE cart_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  menu_item_id INT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  UNIQUE KEY uq_cart (user_id, menu_item_id),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE CASCADE
);

CREATE TABLE orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  address VARCHAR(255) NOT NULL,
  subtotal DECIMAL(10,2) NOT NULL DEFAULT 0,
  delivery_fee DECIMAL(10,2) NOT NULL DEFAULT 0,
  total DECIMAL(10,2) NOT NULL,
  payment_method VARCHAR(30) NOT NULL DEFAULT 'COD',
  payment_status VARCHAR(20) NOT NULL DEFAULT 'Pending',
  status VARCHAR(30) NOT NULL DEFAULT 'Placed',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE order_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  menu_item_id INT NOT NULL,
  quantity INT NOT NULL,
  price DECIMAL(8,2) NOT NULL,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)
);

INSERT INTO menu_items (name, category, price, description, image) VALUES
('Veg Biryani','Biryani',180,'Fragrant basmati rice with vegetables and spices','images/veg-biryani.jpg'),
('Chicken Biryani','Biryani',240,'Hyderabadi style dum biryani','images/chicken-biryani.jpg'),
('Paneer Butter Masala','Curries',210,'Paneer in a rich tomato butter gravy','images/paneer-butter-masala.jpg'),
('Dal Tadka','Curries',140,'Yellow lentils tempered with garlic and ghee','images/dal-tadka.jpg'),
('Butter Naan','Breads',40,'Soft tandoor naan brushed with butter','images/butter-naan.jpg'),
('Veg Wrap','Snacks',120,'Grilled vegetables rolled in a soft wrap','images/veg-wrap.jpg'),
('Masala Dosa','Tiffins',90,'Crisp dosa with potato masala','images/masala-dosa.jpg'),
('Gulab Jamun','Desserts',70,'Two pieces, served warm','images/gulab-jamun.jpg'),
('Masala Chai','Beverages',25,'Hot spiced tea','images/masala-chai.jpg'),
('Fresh Lime Soda','Beverages',50,'Sweet or salted','images/fresh-lime-soda.jpg');

-- The admin account is created automatically on first start (see AppInit.java).

SELECT name, image FROM menu_items;