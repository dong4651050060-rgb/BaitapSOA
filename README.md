# Bài thực hành số 3, 4, 5 - Kiến trúc SOA

Bộ bài gồm 4 service chạy độc lập, mỗi service có cổng và cơ sở dữ liệu riêng.

## 1. Kiến trúc

| Service | Công nghệ | Cổng | Cơ sở dữ liệu | Vai trò |
|---|---|---|---|---|
| Đăng nhập (bài 2) | Node/Express | 5000 | - | Cấp token (`POST /login`) và kiểm tra token (`POST /auth`) |
| Sản phẩm (bài 3) | Spring Boot | 5001 | `data/bth-soa` (H2) | Quản lý sản phẩm: giá, tồn kho |
| Đơn hàng (bài 4) | Spring Boot | 5002 | `data/order-soa` (H2) | Quản lý đơn hàng và mặt hàng; kiểm tra tồn kho qua bài 3 |
| Báo cáo (bài 5) | Spring Boot | 5003 | `data/report-soa` (H2) | Báo cáo doanh thu, chi phí, lợi nhuận theo đơn hàng và sản phẩm |

Luồng gọi giữa các service:

- Mọi request vào bài 3, 4, 5 đều được `AuthInterceptor` chuyển header `Authorization` sang `POST http://localhost:5000/auth` để kiểm tra token.
- Bài 4 gọi `GET /products/{id}` của bài 3 để kiểm tra tồn kho.
- Bài 5 gọi bài 3 (sản phẩm) và bài 4 (đơn hàng, mặt hàng) để tổng hợp báo cáo.

### Cấu trúc mã nguồn chính

**Bài 2 (Node/Express):**

```
server.js              khởi động service
routes/auth.js         POST /login, POST /auth
routes/hello.js        GET /hello
middleware/authMiddleware.js
.env                   JWT_SECRET, PORT=5000
```

**Bài 3, 4, 5 (Spring Boot):**

```
src/main/java/com/example/bthsoa/
    model/                  entity, ánh xạ bảng trong CSDL
    repository/             truy vấn dữ liệu (JpaRepository)
    client/                 gọi service khác (bài 4, 5)
    dto/                    dữ liệu gửi lên, kiểm tra hợp lệ
    service/                nghiệp vụ dùng chung (bài 4, 5)
    controller/             các API
    exception/              ApiException, GlobalExceptionHandler (lỗi trả JSON {"message": ...})
    security/AuthInterceptor.java   xác thực qua service bài 2
    config/WebConfig.java           gắn AuthInterceptor vào các đường dẫn cần bảo vệ
src/main/resources/application.properties
```

## 2. Cài đặt và chạy

### Chuẩn bị

- Bài 2: chép file `.env` vào thư mục bài 2, với nội dung `JWT_SECRET=...` và `PORT=5000`.
- Bài 3, 4, 5: cần JDK đúng phiên bản đang dùng trên máy (ví dụ 21). Kiểm tra bằng `javac -version`.

### Thứ tự chạy

Phải chạy đủ các service theo đúng thứ tự, mỗi service một cửa sổ terminal:

| Terminal | Thư mục | Lệnh | Cổng |
|---|---|---|---|
| 1 | bthsoa-3 | `node server.js` | 5000 |
| 2 | bthsoa-3 | `mvnw.cmd spring-boot:run` (Windows) hoặc `./mvnw spring-boot:run` (Linux/Mac) | 5001 |
| 3 | bthsoa-4 | `mvnw.cmd spring-boot:run` (Windows) hoặc `./mvnw spring-boot:run` (Linux/Mac) | 5002 |
| 4 | bthsoa-5 | `mvnw.cmd spring-boot:run` (Windows) hoặc `./mvnw spring-boot:run` (Linux/Mac) | 5003 |

Nếu thiếu service bài 2 hoặc bài 3, các API của bài 4 và bài 5 sẽ trả 503.

## 3. Swagger

| Service | Đường dẫn |
|---|---|
| Bài 2 | http://localhost:5000/api-docs |
| Bài 3 | http://localhost:5001/swagger-ui/index.html |
| Bài 4 | http://localhost:5002/swagger-ui/index.html |
| Bài 5 | http://localhost:5003/swagger-ui/index.html |

Cách dùng: lấy token từ `POST /login` ở bài 2, bấm **Authorize** trên Swagger của từng service, dán token (không cần gõ `Bearer`), rồi bấm **Authorize**.

Nếu đường dẫn Swagger của bài 2 không mở được, kiểm tra trong `server.js` xem đã gắn `swagger-ui-express` hay chưa.

## 4. Thứ tự test gợi ý

1. Bài 2: `POST /login` để lấy token.
2. Bài 3: tạo sản phẩm, kiểm tra `GET /products`.
3. Bài 4: `POST /orders` với sản phẩm id 1 (số lượng 2) và id 3 (số lượng 5), kiểm tra tổng tiền 33475000.00.
4. Bài 5: `POST /reports/orders` với `orderId` = 1, kiểm tra doanh thu 33475000.00, giá vốn 23432500.00, lợi nhuận 10042500.00.
