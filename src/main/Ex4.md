## http://localhost:8080/discount

# BÁO CÁO TỐI ƯU HÓA CẬP NHẬT GIÁ HÀNG LOẠT

## Phần A: Phân tích & Đề xuất

### 1. Phân tích Đầu vào / Đầu ra (I/O)
* **Dữ liệu đầu vào (Input):**
    * `categoryName` (String): Tên danh mục sản phẩm cần áp dụng giảm giá.
    * `discountPercentage` (Double): Phần trăm giảm giá (Giá trị hợp lệ từ 0 đến 100).
* **Kết quả đầu ra (Output):**
    * **Thành công:** Trả về chuỗi thông báo số lượng sản phẩm thực tế đã được cập nhật giá trong cơ sở dữ liệu.
    * **Thất bại:** Ném ra ngoại lệ (Exception) kèm thông báo lỗi cụ thể (ví dụ: phần trăm không hợp lệ hoặc không có sản phẩm nào thỏa mãn điều kiện).

### 2. Đề xuất 2 giải pháp Spring Data JPA
* **Giải pháp 1 (Xử lý tại tầng Application):** Sử dụng phương thức `findByCategoryAndStatus` để truy vấn và đưa toàn bộ 50.000 thực thể `Product` từ Database vào bộ nhớ RAM. Sau đó, sử dụng vòng lặp (For/Stream) để tính toán lại giá (`setPrice`) cho từng đối tượng. Cuối cùng, gọi `saveAll()` hoặc để cơ chế Dirty Checking của Hibernate tự động đồng bộ hóa dữ liệu.
* **Giải pháp 2 (Xử lý tại tầng Database):** Định nghĩa một phương thức tùy chỉnh trong Repository bằng cách sử dụng Annotation `@Modifying` kết hợp `@Query`. Giải pháp này sử dụng câu lệnh JPQL `UPDATE` để thực hiện phép tính toán và cập nhật giá trị trực tiếp ngay tại hệ quản trị cơ sở dữ liệu.

---

## Phần B: So sánh và Lựa chọn

| Tiêu chí | Giải pháp 1 (Lấy lên RAM và lặp) | Giải pháp 2 (Dùng @Modifying @Query) |
| :--- | :--- | :--- |
| **Tiêu tốn RAM** | **Rất cao.** Phải khởi tạo 50.000 đối tượng Product trong bộ nhớ Heap, dễ gây lỗi `OutOfMemoryError`. | **Cực thấp.** Không khởi tạo entity trong bộ nhớ ứng dụng. Database tự quản lý việc tính toán. |
| **Tốc độ thực thi** | **Rất chậm.** Phải gửi 1 lệnh SELECT và 50.000 lệnh UPDATE nhỏ lẻ, tốn băng thông mạng và thời gian kết nối. | **Cực nhanh.** Chỉ gửi duy nhất 1 câu lệnh UPDATE xuống Database. |
| **Đồng bộ Cache** | **An toàn tuyệt đối.** Persistence Context của Hibernate luôn cập nhật trạng thái mới nhất của entity. | **Cần lưu ý.** Database thay đổi nhưng Cache của Hibernate không biết. Cần dùng `clearAutomatically = true`. |

**Chốt lựa chọn:** Với quy mô 50.000 bản ghi, **Giải pháp 2** là lựa chọn tối ưu và bắt buộc để đảm bảo hiệu năng hệ thống và tránh quá tải tài nguyên server.

---

## Phần C: Thiết kế Luồng Logic

Luồng xử lý tại tầng **ProductService** được thực hiện tuần tự như sau:

1.  **Tiếp nhận dữ liệu:** Nhận tham số `categoryName` và `discountPercentage` từ Controller truyền xuống.
2.  **Chặn Bẫy 1 (Kiểm tra tính hợp lệ dữ liệu):** Sử dụng khối lệnh `if` để kiểm tra giá trị của `discountPercentage`.
    * Nếu giá trị `< 0` hoặc `> 100`, lập tức ném ra `IllegalArgumentException` và dừng xử lý.
3.  **Thực thi cập nhật:** Nếu dữ liệu hợp lệ, gọi phương thức `applyBulkDiscount` từ Repository để thực hiện câu lệnh UPDATE trực tiếp dưới Database.
4.  **Nhận kết quả:** Repository trả về một số nguyên (`int`) đại diện cho số dòng dữ liệu đã được cập nhật thành công.
5.  **Chặn Bẫy 2 (Kiểm tra sự tồn tại):** Sử dụng khối lệnh `if` kiểm tra kết quả trả về.
    * Nếu kết quả bằng `0`, ném ra `RuntimeException` với thông báo: "Không tìm thấy sản phẩm nào để cập nhật cho danh mục này".
6.  **Hoàn tất:** Nếu kết quả `> 0`, trả về chuỗi thông báo thành công kèm theo số lượng sản phẩm cụ thể đã được giảm giá.