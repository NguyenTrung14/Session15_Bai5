# Báo cáo thiết kế module Flash Sale Voucher

## 1. Thiết kế CSDL

Hệ thống cần ít nhất 3 bảng:

### users

Lưu thông tin người dùng.

| Cột | Ý nghĩa |
|---|---|
| id | Khóa chính |
| username | Tên người dùng |

### vouchers

Lưu thông tin mã giảm giá.

| Cột | Ý nghĩa |
|---|---|
| id | Khóa chính |
| code | Mã voucher |
| discount_amount | Số tiền giảm |
| total_quantity | Tổng lượt sử dụng |
| used_quantity | Số lượt đã dùng |
| status | ACTIVE / INACTIVE |
| start_time | Thời gian bắt đầu |
| end_time | Thời gian kết thúc |

### user_vouchers

Lưu lịch sử người dùng đã dùng voucher.

| Cột | Ý nghĩa |
|---|---|
| id | Khóa chính |
| user_id | Người dùng |
| voucher_id | Voucher |
| used_at | Thời gian sử dụng |

Bảng user_vouchers cần unique theo user_id và voucher_id để chặn một user dùng cùng một mã nhiều lần.

---

## 2. Vì sao xảy ra lỗi vượt quá số lượng?

Lỗi Race Condition xảy ra khi nhiều request cùng đọc dữ liệu voucher tại cùng một thời điểm.

Ví dụ voucher còn 1 lượt:

- User A đọc usedQuantity = 9, totalQuantity = 10
- User B cũng đọc usedQuantity = 9, totalQuantity = 10
- Cả hai đều thấy còn lượt
- Cả hai cùng update thành công
- Kết quả hệ thống cho dùng vượt quá giới hạn

---

## 3. Chiến lược Concurrency

Có 2 hướng:

### Optimistic Locking

Dùng `@Version`.

Ưu điểm:

- Không khóa database lâu.
- Phù hợp hệ thống ít tranh chấp.

Nhược điểm:

- Khi nhiều người cùng áp dụng voucher, dễ sinh conflict.
- Phải retry hoặc bắt lỗi `OptimisticLockException`.

### Pessimistic Locking

Dùng:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
```
Ưu điểm:

Khóa trực tiếp dòng voucher khi đang xử lý.
Đảm bảo tại một thời điểm chỉ có một transaction được cập nhật voucher đó.
Phù hợp với flash sale số lượng ít, cạnh tranh cao.

Nhược điểm:

Có thể làm request phải chờ nhau.
Nếu xử lý quá lâu có thể gây nghẽn.
4. Lựa chọn

Chọn Pessimistic Locking vì voucher chỉ có 10 lượt nhưng có hàng nghìn người bấm cùng lúc. Mục tiêu quan trọng nhất là không được vượt số lượng.