# Order Fulfillment System - ER Diagram

```mermaid
erDiagram
    AppUser ||--o{ Role : has
    Customer ||--o{ Orders : places
    Category ||--o{ Product : contains
    Product ||--o{ Inventory : stored_in
    Warehouse ||--o{ Inventory : holds
    Orders ||--o{ OrderItem : includes
    Product ||--o{ OrderItem : ordered_as
    Orders ||--o| Shipment : shipped_via

    AppUser {
        Long id PK
        String username UK
        String email UK
        String passwordHash
        boolean enabled
        Role role
    }

    Customer {
        Long id PK
        String name
        String email UK
        String phone
        String address
        LocalDateTime createdAt
    }

    Category {
        Long id PK
        String name
        String description
    }

    Product {
        Long id PK
        String sku UK
        String name
        String description
        BigDecimal price
        Long category_id FK
        boolean active
    }

    Warehouse {
        Long id PK
        String name
        String location
    }

    Inventory {
        Long id PK
        Long product_id FK
        Long warehouse_id FK
        int quantityAvailable
        int reservedQuantity
    }

    Orders {
        Long id PK
        String orderNumber UK
        Long customer_id FK
        OrderStatus status
        BigDecimal totalAmount
        LocalDateTime createdAt
        LocalDateTime updatedAt
    }

    OrderItem {
        Long id PK
        Long order_id FK
        Long product_id FK
        int quantity
        BigDecimal priceAtOrderTime
    }

    Shipment {
        Long id PK
        Long order_id FK
        String carrier
        String trackingNumber
        LocalDateTime shippedDate
        LocalDateTime deliveryDate
        String shipmentStatus
    }
```
