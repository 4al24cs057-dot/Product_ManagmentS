# Product Management System (Spring Boot + H2)
## Cloud Deployment

The project is deployed on Railway and is live at:

🔗 [https://productmanagments-production.up.railway.app/](https://productmanagments-production.up.railway.app/)
## Requirements
- JDK 17+
- No database install needed (uses embedded H2)
- Eclipse (Eclipse IDE for Enterprise Java includes Maven/m2e)

## Run in Eclipse
1. Unzip the project.
2. File > Import > Maven > Existing Maven Projects > select the unzipped folder > Finish.
3. Nothing to configure. The H2 database and the `Products` table are created automatically
   (data file: ./data/productdb.mv.db). View it at http://localhost:8080/h2-console
   (JDBC URL: jdbc:h2:file:./data/productdb , user: sa , empty password).
4. Right-click ProductManagementApplication.java > Run As > Java Application.
5. Open http://localhost:8080 in the browser.

## Endpoints
| Operation | Method | Path |
|---|---|---|
| Add | POST | /api/v1/products |
| List | GET | /api/v1/products (optional ?sortByQuantity=true) |
| Get by id | GET | /api/v1/products/{productId} |
| Update | PUT | /api/v1/products/{productId} |
| Delete | DELETE | /api/v1/products/{productId} |
| Price report | GET | /api/v1/products/reports/price?minPrice=100 |
| Category report | GET | /api/v1/products/reports/category?category=Laptop |
| Top stock | GET | /api/v1/products/reports/top-stock?limit=5 |

Low-stock threshold: `app.low-stock-threshold` in application.properties (default 10).

Sample JSON:
{ "productName": "Laptop", "category": "Electronics", "price": 55000.00, "quantity": 5 }
