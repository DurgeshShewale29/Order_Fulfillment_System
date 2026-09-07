# Task.md — Order Fulfillment System (Spring Boot + Angular + MySQL)

> Use this file as the master task list. Work top-to-bottom, phase by phase.
> Each task has an ID, description, and Definition of Done (DoD) so an AI
> coding agent (or you) can verify completion before moving to the next task.

---

## 0. Project Overview

**Project Name:** Order Fulfillment System (OFS)

**Goal:** A fullstack web app to manage customers, products, inventory, orders,
and shipments, with role-based access (ADMIN, STAFF, CUSTOMER).

**Tech Stack:**
- Backend: Java 17+, Spring Boot 3.x, Spring Data JPA, Spring Security (JWT), MySQL 8
- Frontend: Angular 17+, TypeScript, Angular Material, RxJS
- Build tools: Maven (backend), npm/Angular CLI (frontend)
- Optional: Docker & docker-compose for local orchestration

**Repository layout (monorepo):**
```
order-fulfillment/
├── backend/                 # Spring Boot project
├── frontend/                # Angular project
├── docker-compose.yml
├── Task.md
└── README.md
```

---

## PHASE 1 — Project Setup

### [x] T1.1 — Initialize backend project
- Create Spring Boot project via Spring Initializr with dependencies:
  Spring Web, Spring Data JPA, MySQL Driver, Validation, Spring Security,
  Lombok, Spring Boot DevTools.
- Group: `com.orderfulfillment`, Artifact: `backend`, Java 17, Maven.
- **DoD:** `mvn spring-boot:run` starts app on port 8080 with no errors.

### [x] T1.2 — Initialize frontend project
- `ng new frontend --routing --style=scss`
- Add Angular Material: `ng add @angular/material`
- Add HttpClientModule to app config.
- **DoD:** `ng serve` runs app on port 4200, default page loads.

### [x] T1.3 — Set up MySQL database
- Create database `order_fulfillment_db`.
- Create a dedicated DB user with privileges (not root) for the app.
- **DoD:** Can connect via CLI/MySQL Workbench; empty schema exists.

### [x] T1.4 — Configure backend application.yml
- Configure datasource URL, username, password.
- Set `spring.jpa.hibernate.ddl-auto=update` (dev only).
- Enable SQL logging for dev.
- **DoD:** Backend starts and connects to MySQL without errors (check logs).

### [x] T1.5 — Set up CORS config
- Create `WebConfig` allowing `http://localhost:4200` for all `/api/**` routes.
- **DoD:** Angular can call a test backend endpoint without CORS errors.

### [x] T1.6 — Set up project folder structure (backend)
- Create packages: `controller`, `service`, `service.impl`, `repository`,
  `entity`, `dto`, `mapper`, `exception`, `config`, `security`, `util`, `enums`.
- **DoD:** Folder structure exists and compiles with a placeholder class in each package.

### [x] T1.7 — Set up project folder structure (frontend)
- Create folders: `core/`, `shared/`, `features/orders`, `features/products`,
  `features/inventory`, `features/shipments`, `features/auth`, `features/dashboard`.
- **DoD:** `ng build` succeeds with empty modules scaffolded.

### [x] T1.8 — Set up Git
- Initialize repo, add `.gitignore` for Java + Node + IDE files.
- Initial commit.
- **DoD:** `git log` shows initial commit; `target/`, `node_modules/`, `dist/` are ignored.

---

## PHASE 2 — Database Schema & Entities

### [x] T2.1 — Design ER diagram
- Entities: Customer, Product, Category, Warehouse, Inventory, Orders,
  OrderItem, Shipment, AppUser, Role.
- **DoD:** ER diagram (can be a markdown/mermaid diagram) committed to `/docs`.

### [x] T2.2 — Create `Customer` entity
- Fields: id, name, email (unique), phone, address, createdAt.
- **DoD:** Table `customer` auto-created in MySQL on backend start.

### [x] T2.3 — Create `Category` entity
- Fields: id, name, description.
- **DoD:** Table `category` created; relation ready for Product.

### [x] T2.4 — Create `Product` entity
- Fields: id, sku (unique), name, description, price (BigDecimal), categoryId (FK), active (boolean).
- **DoD:** Table `product` created with FK to `category`.

### [x] T2.5 — Create `Warehouse` entity
- Fields: id, name, location.
- **DoD:** Table `warehouse` created.

### [x] T2.6 — Create `Inventory` entity
- Fields: id, productId (FK), warehouseId (FK), quantityAvailable, reservedQuantity.
- Unique constraint on (productId, warehouseId).
- **DoD:** Table `inventory` created with correct FKs and unique constraint.

### [x] T2.7 — Create `Orders` entity + `OrderStatus` enum
- Fields: id, orderNumber (unique), customerId (FK), status (enum), totalAmount, createdAt, updatedAt.
- Enum values: `PENDING, CONFIRMED, PACKED, SHIPPED, DELIVERED, CANCELLED, RETURNED`.
- **DoD:** Table `orders` created; enum stored as STRING not ordinal.

### [x] T2.8 — Create `OrderItem` entity
- Fields: id, orderId (FK), productId (FK), quantity, priceAtOrderTime.
- **DoD:** Table `order_item` created with FKs to `orders` and `product`.

### [x] T2.9 — Create `Shipment` entity
- Fields: id, orderId (FK, unique), carrier, trackingNumber, shippedDate, deliveryDate, shipmentStatus.
- **DoD:** Table `shipment` created, 1:1 relationship with `orders` enforced.

### [x] T2.10 — Create `AppUser` and `Role` entities (auth)
- Fields: id, username (unique), email, passwordHash, enabled.
- Role enum or table: `ADMIN, STAFF, CUSTOMER`.
- Many-to-many or single-role-per-user (pick single role for simplicity: `role` column).
- **DoD:** Table `app_user` created; a manually inserted test user can be queried.

### [x] T2.11 — Add JPA relationships & cascade rules
- Order → OrderItem: `@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)`
- Order → Shipment: `@OneToOne`
- Product → Inventory: `@OneToMany`
- **DoD:** Saving an Order with nested OrderItems in one transaction persists all rows correctly.

### [x] T2.12 — Seed data script
- Create `data.sql` or a `CommandLineRunner` to seed: 2 warehouses, 5 categories,
  15 products, 3 customers, 1 admin user, initial inventory rows.
- **DoD:** On fresh DB, restarting backend populates seed data exactly once (idempotent).

---

## PHASE 3 — Backend: Auth & Security

### [x] T3.1 — Add JWT dependency & utility class
- Add `jjwt` (or `nimbus-jose-jwt`) dependency.
- Create `JwtUtil` class: generate token, extract username, validate token, expiration handling.
- **DoD:** Unit test generates and validates a token successfully.

### [x] T3.2 — Implement password hashing
- Use `BCryptPasswordEncoder` bean.
- **DoD:** Seeded users have bcrypt-hashed passwords, not plaintext.

### [x] T3.3 — Implement `UserDetailsService`
- Load `AppUser` by username, map role to `GrantedAuthority`.
- **DoD:** Spring Security can authenticate a seeded user via this service.

### [x] T3.4 — Implement JWT filter
- Create `JwtAuthenticationFilter` (OncePerRequestFilter): extract token from
  `Authorization: Bearer <token>` header, validate, set `SecurityContext`.
- **DoD:** Authenticated request with valid token reaches controller; invalid/missing token returns 401.

### [x] T3.5 — Configure `SecurityFilterChain`
- Public endpoints: `/api/auth/**`, Swagger UI.
- Role-protected endpoints:
  - `/api/products/**` (POST/PUT/DELETE) → ADMIN only
  - `/api/orders/**` (status update) → ADMIN, STAFF
  - `/api/orders` (create/view own) → CUSTOMER, ADMIN, STAFF
- Disable CSRF (stateless JWT), set session policy to STATELESS.
- **DoD:** Hitting a protected endpoint without a token returns 401; with wrong role returns 403.

### [x] T3.6 — Build `/api/auth/register` endpoint
- Request DTO: username, email, password, role (default CUSTOMER).
- Validate uniqueness of username/email.
- **DoD:** Registering a new user creates a row with hashed password; duplicate returns 409.

### [x] T3.7 — Build `/api/auth/login` endpoint
- Request DTO: username, password.
- Response DTO: token, username, role, expiresAt.
- **DoD:** Valid login returns JWT; invalid credentials return 401 with clear error message.

### [x] T3.8 — Global exception handling
- Create `@ControllerAdvice` `GlobalExceptionHandler`.
- Handle: `MethodArgumentNotValidException` (400), `ResourceNotFoundException` (404),
  `DuplicateResourceException` (409), `InsufficientStockException` (409), generic `Exception` (500).
- Standard error response shape: `{ timestamp, status, error, message, path }`.
- **DoD:** Each exception type returns correct HTTP status and consistent JSON body.

---

## PHASE 4 — Backend: Core Modules

### [x] T4.1 — Category CRUD
- Endpoints: `GET /api/categories`, `POST`, `PUT/{id}`, `DELETE/{id}` (ADMIN only for write).
- **DoD:** Full CRUD verified via Postman/curl; validation errors return 400.

### [x] T4.2 — Product CRUD
- Endpoints: `GET /api/products` (pageable, filter by category/name/active),
  `GET /api/products/{id}`, `POST`, `PUT/{id}`, `DELETE/{id}` (soft delete → `active=false`).
- DTOs: `ProductRequestDto`, `ProductResponseDto`.
- **DoD:** Pagination works (`?page=0&size=10`), filters return correct subset, soft delete keeps row but hides from active list.

### [x] T4.3 — Warehouse CRUD
- Endpoints: `GET/POST/PUT/DELETE /api/warehouses` (ADMIN only for write).
- **DoD:** Full CRUD verified.

### [x] T4.4 — Inventory management
- Endpoints:
  - `GET /api/inventory?productId=&warehouseId=`
  - `PUT /api/inventory/{id}/adjust` (body: `{ delta: int, reason: string }`) — for restock/correction
  - `GET /api/inventory/low-stock?threshold=10`
- **DoD:** Adjusting inventory correctly increases/decreases `quantityAvailable`; negative result blocked with 400.

### [x] T4.5 — Customer CRUD
- Endpoints: `GET/POST/PUT/DELETE /api/customers` (ADMIN/STAFF).
- `GET /api/customers/{id}/orders` — order history.
- **DoD:** Full CRUD verified; order history returns correct nested list.

### [x] T4.6 — Inventory reservation service (core business logic)
- `InventoryService.reserveStock(productId, warehouseId, quantity)`:
  - Check `quantityAvailable - reservedQuantity >= quantity`
  - Increment `reservedQuantity`
  - Throw `InsufficientStockException` if not enough stock
- `InventoryService.releaseStock(...)` — for cancellations
- `InventoryService.commitStock(...)` — reduces `quantityAvailable` and `reservedQuantity` on shipment
- Use `@Transactional` + pessimistic locking (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) on the inventory row to prevent overselling under concurrent orders.
- **DoD:** Concurrency test (fire 20 parallel order requests for last 10 units) never oversells.

### [x] T4.7 — Order status state machine
- Create `OrderStatusValidator` enforcing allowed transitions only:
  ```
  PENDING → CONFIRMED, CANCELLED
  CONFIRMED → PACKED, CANCELLED
  PACKED → SHIPPED
  SHIPPED → DELIVERED, RETURNED
  DELIVERED → RETURNED
  CANCELLED → (terminal)
  RETURNED → (terminal)
  ```
- Invalid transition throws `InvalidOrderStateException` → 409.
- **DoD:** Unit tests cover every valid and at least 3 invalid transitions.

### [x] T4.8 — Order creation endpoint
- `POST /api/orders`
- Request: customerId, list of `{ productId, quantity }`, shipping address.
- Logic: validate customer exists → for each item, reserve stock → calculate total → generate unique order number (e.g. `ORD-{yyyyMMdd}-{sequence}`) → save Order + OrderItems atomically → set status `PENDING`.
- If any item fails stock check, roll back the entire transaction (nothing partially reserved).
- **DoD:** Creating an order with mixed valid/invalid stock items rolls back fully; successful order returns full order details with items and total.

### [x] T4.9 — Order retrieval endpoints
- `GET /api/orders` (pageable, filter by status, customerId, date range)
- `GET /api/orders/{id}` (full detail with items + shipment if exists)
- **DoD:** Filters combine correctly (e.g., status=PENDING&customerId=3); response includes nested items.

### [x] T4.10 — Order status update endpoint
- `PUT /api/orders/{id}/status?status=CONFIRMED`
- Uses `OrderStatusValidator` from T4.7.
- On transition to `CANCELLED` from PENDING/CONFIRMED → release reserved stock (T4.6).
- On transition to `PACKED` → no stock change (already reserved).
- **DoD:** Cancelling a PENDING order releases reserved inventory back to available.

### [x] T4.11 — Order cancellation endpoint (explicit)
- `POST /api/orders/{id}/cancel` (convenience wrapper around T4.10 with reason field).
- **DoD:** Cancelled order stores a `cancellationReason`.

### [x] T4.12 — Shipment creation endpoint
- `POST /api/shipments` — body: orderId, carrier.
- Preconditions: order must be in `PACKED` status.
- Logic: generate tracking number, create Shipment row, commit stock (T4.6 `commitStock`), update order status to `SHIPPED`.
- **DoD:** Creating shipment for a non-PACKED order returns 409; success updates both Shipment and Order rows.

### [x] T4.13 — Shipment tracking endpoint
- `GET /api/shipments/{orderId}/track`
- Returns carrier, tracking number, status timeline (derive from order status history if T4.14 implemented, else just current status + dates).
- **DoD:** Returns correct data for a shipped order; 404 for order without shipment.

### [x] T4.14 — (Optional but recommended) Order status history / audit log
- New entity `OrderStatusHistory`: orderId, fromStatus, toStatus, changedAt, changedBy.
- Every status change in T4.10 writes a history row.
- Endpoint: `GET /api/orders/{id}/history`.
- **DoD:** Each status change is recorded; endpoint returns chronological list.

### [x] T4.15 — Dashboard/reporting endpoints
- `GET /api/dashboard/summary` → counts per order status, total revenue (sum of DELIVERED orders), low-stock product count.
- `GET /api/dashboard/recent-orders?limit=10`
- **DoD:** Numbers match manual DB query verification.

### [x] T4.16 — API documentation
- Add springdoc-openapi dependency.
- Ensure all controllers have proper `@Operation`/`@ApiResponse` annotations (or at least default generation works).
- **DoD:** Swagger UI at `/swagger-ui.html` lists all endpoints correctly grouped.

### [x] T4.17 — Backend unit & integration tests
- Unit tests: `OrderServiceTest`, `InventoryServiceTest`, `OrderStatusValidatorTest`.
- Integration tests (using `@SpringBootTest` + Testcontainers or H2): order creation flow end-to-end.
- **DoD:** `mvn test` passes with meaningful coverage (aim 70%+ on service layer).

---

## PHASE 5 — Frontend: Core Setup

### [x] T5.1 — Configure environment files
- `environment.ts` / `environment.prod.ts` with `apiUrl`.
- **DoD:** Switching build config changes API base URL correctly.

### [x] T5.2 — Create core models (TypeScript interfaces)
- `Customer`, `Product`, `Category`, `Warehouse`, `Inventory`, `Order`, `OrderItem`,
  `Shipment`, `OrderStatus` enum, `User`, auth request/response types.
- **DoD:** All models match backend DTO shapes exactly (field names/types).

### [x] T5.3 — Create core HTTP services
- `AuthService`, `ProductService`, `CategoryService`, `CustomerService`,
  `InventoryService`, `OrderService`, `ShipmentService`, `DashboardService`.
- Each wraps `HttpClient` calls to matching backend endpoints.
- **DoD:** Each service method returns correctly typed `Observable<T>`; verified via a temporary test call.

### [x] T5.4 — Auth: login page
- Reactive form: username, password.
- On submit → `AuthService.login()` → store JWT + role in a signal/service (or `localStorage`).
- Redirect to dashboard on success; show error banner on failure.
- **DoD:** Valid login redirects and persists session across page refresh; invalid login shows error, no crash.

### [x] T5.5 — Auth: register page (optional for CUSTOMER self-signup)
- Reactive form with validation (email format, password min length, confirm password match).
- **DoD:** Successful registration redirects to login with a success message.

### [x] T5.6 — JWT HTTP interceptor
- Attach `Authorization: Bearer <token>` to outgoing requests.
- On 401 response → clear session, redirect to login.
- **DoD:** Authenticated calls include header; expired/invalid token triggers auto-logout redirect.

### [x] T5.7 — Auth guard + role guard
- `authGuard` — blocks access to protected routes if not logged in.
- `roleGuard` — blocks routes based on required role(s) via route data.
- **DoD:** Unauthenticated user redirected to `/login`; CUSTOMER cannot access `/admin/**` routes (redirected or shown 403 page).

### [x] T5.8 — App shell / layout
- Toolbar (app name, user menu, logout), sidenav (menu items based on role), router-outlet content area.
- **DoD:** Layout renders responsively; menu items differ correctly per role (ADMIN sees Products/Inventory/Warehouses, CUSTOMER sees only My Orders).

### [x] T5.9 — Global error handling & loading indicator
- HTTP interceptor to show a loading spinner during requests.
- Global error interceptor to show toast/snackbar on API errors (using the standard error shape from T3.8).
- **DoD:** Every API error shows a user-friendly snackbar; loading spinner appears/disappears correctly, no flicker on fast requests.

---

## PHASE 6 — Frontend: Feature Modules

### [x] T6.1 — Product list page
- Table (Angular Material `mat-table`) with columns: SKU, name, category, price, active, actions.
- Pagination + search by name + filter by category.
- ADMIN-only "Add Product" button and edit/delete actions.
- **DoD:** List loads from API, pagination controls work, search filters results without full page reload.

### [x] T6.2 — Product create/edit form
- Reactive form with validation (required fields, price > 0).
- Category dropdown populated from `CategoryService`.
- **DoD:** Creating and editing both work and reflect immediately in the list.

### [x] T6.3 — Inventory view page
- Table: product, warehouse, quantity available, reserved, actions (adjust stock).
- "Adjust Stock" modal: enter delta + reason.
- Low-stock indicator (highlight rows below threshold).
- **DoD:** Adjustments reflect immediately; low-stock rows visually flagged.

### [x] T6.4 — Customer list & detail page
- List with search; detail page shows customer info + order history table.
- **DoD:** Clicking a customer shows their past orders with status badges.

### [x] T6.5 — Order creation page (most complex UI piece)
- Step 1: select customer (autocomplete/search).
- Step 2: add line items — product autocomplete/search + quantity input, dynamic rows (add/remove), live stock check per row, running total calculation.
- Step 3: shipping address + review + submit.
- On submit → `OrderService.createOrder()` → navigate to order detail on success; show inline error if stock insufficient.
- **DoD:** Can build a multi-item order, remove a row, see live total update, and successfully submit; insufficient-stock error shows without losing entered data.

### [x] T6.6 — Order list page
- Table: order number, customer, status (colored badge), total, date, actions.
- Filters: status dropdown, date range, customer search.
- Role-aware: CUSTOMER sees only their own orders; ADMIN/STAFF see all.
- **DoD:** Filters combine correctly; CUSTOMER cannot see others' orders even via direct URL (backend-enforced + frontend-guarded).

### [x] T6.7 — Order detail page
- Header: order number, status badge, customer info, total.
- Line items table.
- Status timeline/stepper showing progress (PENDING → ... → DELIVERED) using T4.14 history if available.
- Action buttons based on role + current status (e.g., ADMIN can "Confirm", "Pack", "Cancel"; shown/hidden per allowed transitions).
- **DoD:** Status buttons only show valid next transitions; clicking one updates the order and refreshes the view.

### [x] T6.8 — Shipment creation & tracking page
- From order detail (when status = PACKED): "Create Shipment" button → modal to select carrier → calls shipment API.
- Tracking page: shows carrier, tracking number, shipped/delivery dates, current status.
- **DoD:** Creating a shipment moves order to SHIPPED and shipment info appears immediately.

### [x] T6.9 — Dashboard page
- Cards: total orders, pending orders, revenue (delivered), low-stock alerts.
- Chart (e.g., orders by status — bar/pie chart using ngx-charts or Chart.js).
- Recent orders table (last 10).
- **DoD:** All numbers match backend dashboard endpoint; chart renders correctly with live data.

### [x] T6.10 — Warehouse & Category management pages (ADMIN)
- Simple CRUD tables + forms similar to T6.1/T6.2 pattern.
- **DoD:** Full CRUD verified for both.

### [x] T6.11 — Responsive design pass
- Verify all pages on mobile width (375px) and tablet width (768px).
- Fix table overflow (use horizontal scroll or card view on mobile).
- **DoD:** No horizontal page overflow; all forms usable on mobile viewport.

### [x] T6.12 — Frontend unit tests
- Component tests for: OrderCreate form validation, OrderList filtering logic, AuthService token handling.
- **DoD:** `ng test` passes for the above specs.

---

## PHASE 7 — Integration, QA & Polish

### [ ] T7.1 — End-to-end manual test pass
- Full flow: register/login → create product/category/warehouse/inventory (as ADMIN) →
  create order (as CUSTOMER or ADMIN on behalf) → confirm → pack → ship → deliver → verify inventory numbers throughout.
- **DoD:** Documented checklist in `/docs/qa-checklist.md`, all items pass.

### [ ] T7.2 — Edge case testing
- Order with zero items → rejected.
- Order exceeding available stock → rejected with clear message.
- Concurrent orders on last unit of stock → only one succeeds.
- Invalid status transition via API (e.g., PENDING → SHIPPED directly) → rejected.
- Expired JWT → forces re-login.
- **DoD:** Each case verified and behaves as specified.

### [ ] T7.3 — Input validation audit
- Every form has matching backend validation (never trust frontend-only validation).
- **DoD:** Bypassing frontend (e.g., via Postman) and sending bad data still gets rejected by backend with 400.

### [ ] T7.4 — Logging
- Add SLF4J logging at key points: order creation, status transitions, stock reservation failures, auth failures.
- **DoD:** Logs are readable and show a clear audit trail for a full order lifecycle.

### [ ] T7.5 — Performance pass
- Add DB indexes: `order.customer_id`, `order.status`, `order_item.order_id`, `inventory.product_id + warehouse_id`.
- Verify N+1 query issues resolved (`@EntityGraph` or `JOIN FETCH` where needed, e.g., Order list with items).
- **DoD:** Order list endpoint with 1000+ seeded orders responds in reasonable time (<500ms locally) without N+1 explosion (check via `spring.jpa.show-sql`).

### [ ] T7.6 — Security review
- Confirm all write endpoints are role-protected.
- Confirm passwords never appear in logs or API responses.
- Confirm CORS is locked to known origins (not `*`) before "production" config.
- **DoD:** Manual review checklist in `/docs/security-checklist.md` completed.

### [x] T7.7 — README & setup docs
- Root `README.md`: project description, tech stack, how to run backend, how to run frontend, default seeded credentials, API doc link.
- **DoD:** A new developer can follow README alone to get the app running locally.

---

## PHASE 8 — (Optional) Dockerization & Deployment Prep

### [x] T8.1 — Dockerfile for backend
- Multi-stage build (Maven build → slim JRE runtime image).
- **DoD:** `docker build` succeeds; container runs and connects to MySQL via env vars.

### [x] T8.2 — Dockerfile for frontend
- Multi-stage build (Node build → nginx serve).
- **DoD:** `docker build` succeeds; container serves the Angular app on port 80.

### [x] T8.3 — docker-compose.yml
- Services: `mysql`, `backend`, `frontend`.
- Backend depends on MySQL healthcheck; environment variables externalized.
- **DoD:** `docker-compose up` brings up all three services and the full app works end-to-end at `http://localhost`.

### [x] T8.4 — Environment-based configuration
- Externalize secrets (DB password, JWT secret) via environment variables, not hardcoded.
- **DoD:** No secrets committed to git; `.env.example` provided.

---

## Suggested Build Order (summary)

1. Phase 1 (setup) → Phase 2 (DB/entities) → Phase 3 (auth/security)
2. Phase 4 (backend modules), in this internal order:
   Category → Product → Warehouse → Inventory → Customer → Inventory reservation logic →
   Order status machine → Order create → Order retrieve/update → Shipment → Dashboard
3. Phase 5 (frontend core) → Phase 6 (frontend features), in this internal order:
   Auth pages → Layout → Product/Category/Warehouse/Customer CRUD pages →
   Inventory page → Order create → Order list/detail → Shipment → Dashboard
4. Phase 7 (QA/polish)
5. Phase 8 (Docker) — optional, do last

---

## Notes for the AI coding agent (Antigravity)

- Complete tasks **in order within a phase**; later tasks often depend on earlier entities/services existing.
- After each task, run the relevant DoD check before moving on.
- Do not skip Phase 3 (security) before building protected endpoints in Phase 4 — build them together per module if easier (e.g., finish Product CRUD + its role protection in the same pass).
- Keep DTOs separate from entities from the start (T1.6) to avoid painful refactors later.
- Commit after each completed task with a message referencing the task ID, e.g., `git commit -m "T4.8: implement order creation with stock reservation"`.
