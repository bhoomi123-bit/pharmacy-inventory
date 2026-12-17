# Smart Pharmacy Inventory & Medicine Expiry Management System

Spring Boot 3.2 | Java 17 | Maven | Spring Data JPA | Spring Security (HTTP Basic) | H2 (MySQL optional)

## Run in IntelliJ IDEA
1. File > Open > select the `pharmacy-inventory` folder (the one containing `pom.xml`) > "Open as Project".
2. Wait for Maven to download dependencies. Set Project SDK to JDK 17 or newer (File > Project Structure).
3. Open `PharmacyInventoryApplication.java` and click the green Run button.
4. Open http://localhost:8080 and log in with **admin / admin123**.

Or from a terminal: `mvn spring-boot:run`

H2 console: http://localhost:8080/h2-console  (JDBC URL `jdbc:h2:file:./data/pharmacydb`, user `sa`, empty password)

## REST APIs (all need HTTP Basic auth: admin / admin123)
| Method | Endpoint | Purpose |
|---|---|---|
| GET  | /api/auth/login | Admin login check |
| POST | /api/medicines | Add medicine + first batch |
| GET  | /api/medicines | List medicines with batches and valid stock |
| GET  | /api/medicines/{id} | Single medicine |
| PUT  | /api/medicines/{id} | Update details / update or add a batch |
| POST | /api/medicines/{id}/batches | Restock with a new batch |
| POST | /api/sales | Record a sale (reduces stock, blocks expired) |
| GET  | /api/medicines/low-stock | Low-stock alerts |
| GET  | /api/medicines/expiring?days=30 | Batches expiring within N days |
| GET  | /api/medicines/expired | Expired batches still in stock |
| GET  | /api/reports/daily-sales?date=yyyy-MM-dd | Daily report (default: today) |

## Sample requests
```
curl -u admin:admin123 -X POST localhost:8080/api/medicines -H "Content-Type: application/json" -d "{\"name\":\"Ibuprofen 400mg\",\"manufacturer\":\"Abbott\",\"category\":\"Analgesic\",\"price\":4.5,\"lowStockThreshold\":20,\"batchNumber\":\"IBU-001\",\"quantity\":100,\"expiryDate\":\"2027-12-31\"}"

curl -u admin:admin123 -X POST localhost:8080/api/sales -H "Content-Type: application/json" -d "{\"customerName\":\"Ravi\",\"items\":[{\"medicineId\":1,\"quantity\":5}]}"

curl -u admin:admin123 localhost:8080/api/reports/daily-sales
```
(On Windows cmd use the escaped quotes above; in Postman use Basic Auth and a raw JSON body.)

## Business rules
- Each medicine has many batches (batch number, quantity, expiry date).
- A sale takes stock from the batch expiring first (FEFO) and reduces quantity automatically.
- Expired batches (expiry date before today) can never be sold. If valid stock is not enough, the whole sale is rejected with 400 and nothing is changed.
- Low stock = valid (non-expired) stock <= the medicine's `lowStockThreshold`.
- Seed data (3 normal medicines, 1 with an expired batch) is created on first run.

## Using MySQL
Uncomment the MySQL dependency in `pom.xml` and the MySQL lines in `application.properties`, then reload Maven.
