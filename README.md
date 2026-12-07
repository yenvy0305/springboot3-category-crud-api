# Category CRUD API (Spring Boot 3)

Project độc lập cho bài mục 2, theo hướng dẫn `HƯỚNG DẪN CRUD API CATEGORY TRÊN SPRING BOOT 3`.

## Công nghệ

- Java 17, Spring Boot 3.1.5
- Spring Web, Spring Data JPA, Validation, MySQL
- Springdoc OpenAPI 2.0.2 (Swagger UI)
- Lombok, Commons IO 2.11.0

## Chuẩn bị

1. Cài Java 17+, Maven 3.8+ và MySQL.
2. Tạo database `category_crud` hoặc để MySQL tự tạo qua JDBC URL.
3. Nếu MySQL có mật khẩu, đặt biến môi trường `DB_PASSWORD` trước khi chạy.

PowerShell:

```powershell
$env:DB_PASSWORD = "mật-khẩu-mysql-của-bạn"
mvn spring-boot:run
```

Nếu MySQL không chạy ở `localhost:3306`, đặt thêm `DB_URL`. Có thể đặt `DB_USERNAME` để thay user mặc định `root`.

## Swagger UI

- http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Category API

| Method | Path | Input | Mô tả |
| --- | --- | --- | --- |
| GET | `/api/category` | — | Lấy tất cả Category |
| POST | `/api/category/getCategory?id=1` | query `id` | Lấy một Category |
| POST | `/api/category/addCategory` | multipart `categoryName`, tùy chọn `icon` | Thêm Category |
| PUT | `/api/category/updateCategory` | multipart `categoryId`, tùy chọn `categoryName`, `icon` | Cập nhật Category |
| DELETE | `/api/category/deleteCategory?categoryId=1` | query `categoryId` | Xóa Category |
| GET | `/api/category/icons/{filename}` | — | Xem icon đã tải lên |

Response giữ cấu trúc theo tài liệu: `{ "status": true, "message": "...", "body": ... }`.

## Ghi chú triển khai

Entity và route được đặt theo tài liệu. Với Swagger 3 trên Spring Boot 3, project dùng `springdoc-openapi` 2.0.2. Không thêm Springfox 3.0.0 vì phần cấu hình Springfox trong các ví dụ thường dành cho Spring Boot 2 và không tương thích Jakarta của Boot 3. Phần hướng dẫn Swagger 2 ở cuối PDF không áp dụng cho project này.
