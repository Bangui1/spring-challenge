# Product API - Spring Challenge

A REST API for product management built with Spring Boot featuring CRUD operations, filtering, sorting, and pagination.

## 📋 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/products` | Create a new product |
| `GET` | `/api/products/{id}` | Get product by ID |
| `GET` | `/api/products/by-name/{name}` | Get product by exact name |
| `PUT` | `/api/products/{id}` | Update existing product |
| `DELETE` | `/api/products/{id}` | Delete product |
| `GET` | `/api/products` | List products with filters |

### Query Parameters for GET /api/products

- `name` - Filter by product name (partial match, case-insensitive)
- `sortBy` - Sort field: `name`, `price`, `quantity`, `description`
- `sortDirection` - Sort direction: `asc` or `desc` (default: `asc`)
- `page` - Page number, 0-based (default: `0`)
- `size` - Page size (default: `10`)

## 🐳 Docker Commands

```bash
docker build -t product-api .

docker run -p 8080:8080 product-api
```

## 📬 Testing

1. Import `postman_collection.json` into Postman
2. Set `baseUrl` to `http://localhost:8080`
3. Start with "Create Product" to populate test data
