# Food Ordering & Delivery Application

**Task ID:** JV-HR-003  
**Internship:** Free Java Full Stack Internship Online  
**Company:** Data Alcott Systems  
**Domain:** Food Delivery & Restaurant Industry

## Overview

A complete food ordering and delivery platform similar to UberEats / DoorDash built with **Spring Boot**, **Hibernate/JPA**, **MySQL (or H2)**, **Spring Security**, and **Thymeleaf**.

### Core Features Implemented
- User Authentication with 4 roles: CUSTOMER, RESTAURANT, DELIVERY, ADMIN
- Restaurant listing, search & detail pages
- Menu management (categories + items)
- Order placement with cart-like quantity selection
- Order status workflow (PENDING → PREPARING → READY → OUT_FOR_DELIVERY → DELIVERED)
- Delivery partner management & assignment
- Real-time style order tracking page
- Customer reviews display
- Admin dashboard with stats
- Sample data auto-loaded on first run

### Bonus / Extra
- Promo code entity (seeded)
- Payment method selection
- Responsive Bootstrap 5 UI
- H2 console for easy inspection
- Clean MVC architecture

## Technology Stack
- Java 17+
- Spring Boot 3.2.x
- Spring Security + Thymeleaf
- Spring Data JPA / Hibernate
- H2 (demo) / MySQL (production)
- Maven
- Bootstrap 5

## Quick Start (H2 – recommended for first run)

```bash
# Prerequisites: Java 17+, Maven 3.8+
cd food-delivery-app
mvn spring-boot:run
```

Open: http://localhost:8080

### Demo Accounts
| Role       | Email                 | Password   |
|------------|-----------------------|------------|
| Admin      | admin@food.com        | admin123   |
| Customer   | john@example.com      | password   |
| Customer   | sarah@example.com     | password   |
| Restaurant | pizza@palace.com      | password   |
| Delivery   | mike@delivery.com     | password   |
| Delivery   | amy@delivery.com      | password   |

H2 Console: http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:mem:food_delivery_db` · User: `sa` · Password: (empty)

## MySQL Setup (for submission)

1. Create database:
   ```sql
   CREATE DATABASE food_delivery_db;
   ```
2. Edit `src/main/resources/application.properties`:
   - Comment the H2 section
   - Uncomment the MySQL section and set your password
   - Change dialect to `MySQL8Dialect`
3. Run again: `mvn spring-boot:run`

## Project Structure
```
src/main/java/com/fooddelivery/
├── FoodDeliveryApplication.java
├── config/          (Security, DataInitializer)
├── controller/      (Home, Auth, Restaurant, Order, Delivery, Admin)
├── model/           (User, Restaurant, MenuItem, Order, Delivery*, Review, ...)
├── repository/
├── service/
└── util/            (enums: Role, OrderStatus, DeliveryStatus)
src/main/resources/
├── templates/       (Thymeleaf pages)
├── static/css/
└── application.properties
```

## How to Test Key Flows
1. Login as **john@example.com**
2. Browse restaurants → open Pizza Palace → Place Order
3. Select quantities → submit
4. View order → Track
5. Login as **admin@food.com** → Admin Dashboard
6. Login as **pizza@palace.com** → open any order → update status to READY
7. Login as **mike@delivery.com** or Admin → Delivery Assignments → assign partner
8. Track order again to see status change

## Submission Checklist Coverage
- [x] Spring Boot project
- [x] Entities + relationships
- [x] Spring Security + 4 roles
- [x] Restaurant & Menu management
- [x] Order placement & status
- [x] Delivery partners & assignment
- [x] Order tracking UI
- [x] Reviews display
- [x] Dashboard
- [x] Sample data
- [x] README with setup

## Notes
- Live GPS / WebSocket push / real payment gateway are left as future enhancements (entities and structure prepared).
- For YouTube demo: record the flows above + short code walkthrough of OrderService + DeliveryService + SecurityConfig.

---
Built for Free Java Full Stack Internship Online – Data Alcott Systems
