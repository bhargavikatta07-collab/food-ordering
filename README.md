# Dynamic Online Food Ordering & Delivery Management System

Full-stack mini project: HTML5 / CSS3 / JavaScript (DOM) front end, Java Servlets on Apache Tomcat,
JDBC data access and a MySQL database. It matches the architecture, endpoints and tables described in the
internship report.

## Requirements
- JDK 17 or newer
- Apache Maven 3.8+
- MySQL 8
- Apache Tomcat **10.1** (Jakarta Servlet 6). Tomcat 9 will not work because it uses `javax.servlet`.

## Setup
1. Create the database and tables:
   `mysql -u root -p < database/schema.sql`
2. Edit `src/main/resources/db.properties` (database user and password), or set the environment
   variables `DB_URL`, `DB_USER`, `DB_PASS`.
3. Build: `mvn clean package`  (creates `target/food.war`)
4. Copy `target/food.war` to Tomcat's `webapps` folder and start Tomcat.
5. Open http://localhost:8080/food/

On first start the administrator account is created automatically:
`admin@food.com` / `admin123` (change it in `db.properties` before the first run).

## How to use
- Customer: Register, Login, browse the Menu (search and category filter), add dishes to the Cart,
  change quantities, Checkout with a delivery address, then follow the status in My Orders.
- Administrator: Login with the admin account, open Admin, and change an order's status
  (Placed, Preparing, Out for Delivery, Delivered). The customer sees it in My Orders.

## Server endpoints
| Method | Endpoint | Purpose | Access |
|---|---|---|---|
| POST | /register | Create account (BCrypt hash) | Public |
| POST | /login | Verify credentials, start session | Public |
| GET | /menu | List dishes (`category`, `q` filters) | Public |
| POST | /cart/add | Add a dish to the cart | Logged in |
| POST | /cart/update | Change quantity (`itemId`, `qty`) | Logged in |
| POST | /cart/remove | Remove a cart item | Logged in |
| POST | /order/place | Place order from cart (`address`) | Logged in |
| GET | /orders | My orders and status | Logged in |
| GET | /admin/orders | All orders | Admin |
| POST | /admin/order/status | Update delivery status (`id`, `status`) | Admin |

Helper endpoints: `GET /cart` (list cart) and `POST /logout`.

## Project layout
```
database/schema.sql                 tables + sample menu
src/main/java/com/foodapp/
  model/    User, MenuItem, CartItem, Order
  dao/      UserDAO, MenuDAO, CartDAO, OrderDAO   (JDBC, PreparedStatement)
  servlet/  Register, Login, Logout, Menu, Cart, Order, Admin
  filter/   AuthFilter                            (login + role checks)
  util/     DBUtil, Http, AppInit                 (connections, JSON, admin seeding)
src/main/webapp/                    login, register, menu, cart, checkout, orders, admin pages
```

## Security notes
Passwords are hashed with BCrypt, every SQL statement uses PreparedStatement, the session id is
renewed at login, admin URLs are role-checked on the server, and the pages build content with
`textContent` so user text is never run as HTML. For a public deployment also enable HTTPS.

## Team Roles and Responsibilities

| Name | Role | Responsibility |
|---|---|---|
| Tejaswini Jetti | Frontend Developer | Builds the customer and admin pages using HTML, CSS and JavaScript, adds input checks and error messages, and makes the pages work on mobile and desktop |
| Vijaya Undru | Backend Developer | Develops the Java Servlets and DAO classes, manages the MySQL database, and handles login, security, cart, orders and reviews |
| Bhargavi Katta | Testing and Deployment | Sets up the application, writes and runs test cases, reports bugs and verifies fixes, deploys the application and maintains the setup instructions |
