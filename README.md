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

<img width="1847" height="988" alt="AddProduct" src="https://github.com/user-attachments/assets/f2573524-5b74-443d-9c5d-eb56d382abed" />
<img width="1902" height="942" alt="ShowallPrroduct" src="https://github.com/user-attachments/assets/1429a360-c591-4aa8-8c33-fc8e967779a6" />
<img width="1902" height="963" alt="Screenshot 2026-12-01 101328" src="https://github.com/user-attachments/assets/e71218b7-0e51-44fc-a2ed-2e99dc4249ec" />
<img width="1917" height="966" alt="Screenshot 2026-12-01 100148" src="https://github.com/user-attachments/assets/d1482139-5378-4143-b8fb-2db99c7d06b3" />
<img width="1902" height="942" alt="Screenshot 2026-12-01 095909" src="https://github.com/user-attachments/assets/5518efbb-d610-4a5c-b246-08817ba46817" />
<img width="1902" height="963" alt="ProductDelete" src="https://github.com/user-attachments/assets/6448d106-7fd3-48a4-965f-2b4bd827b2c7" />
<img width="1870" height="986" alt="Product_FilterBy_Price" src="https://github.com/user-attachments/assets/c2e7b91b-98d2-44e7-a3fb-39c009be06ea" />
<img width="1907" height="956" alt="Product_Catagory" src="https://github.com/user-attachments/assets/b1b0f3b7-ace1-419a-9959-a84b6ecb8f3c" />
<img width="1882" height="965" alt="UpdatedProduct" src="https://github.com/user-attachments/assets/084c437c-08c9-4681-ac29-e1a90aee94fc" />

