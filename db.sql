-- MailServer Database Dump & Vietnamese Seed Data
-- Database: `test_mailserver`

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Làm sạch dữ liệu cũ (Xóa bảng theo thứ tự ràng buộc khóa ngoại)
--
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `attachments`;
DROP TABLE IF EXISTS `starred_emails`;
DROP TABLE IF EXISTS `emails`;
DROP TABLE IF EXISTS `users`;
SET FOREIGN_KEY_CHECKS = 1;

-- --------------------------------------------------------

--
-- Cấu trúc bảng `users`
--
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `email` varchar(255) NOT NULL,
  `avatar_path` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dữ liệu mẫu (Seed) bảng `users` (Thông tin người Việt - Mật khẩu mặc định: 123)
--
INSERT INTO `users` (`id`, `username`, `password`, `email`, `avatar_path`) VALUES
(1, 'van_an', '123', 'van_an@mail.local', NULL),
(2, 'thi_mai', '123', 'thi_mai@mail.local', NULL),
(3, 'hoang_nam', '123', 'hoang_nam@mail.local', NULL),
(4, 'thu_trang', '123', 'thu_trang@mail.local', NULL),
(5, 'minh_duc', '123', 'minh_duc@mail.local', NULL);

-- --------------------------------------------------------

--
-- Cấu trúc bảng `emails`
--
CREATE TABLE `emails` (
  `id` int NOT NULL AUTO_INCREMENT,
  `sender` varchar(255) NOT NULL,
  `receiver` varchar(255) NOT NULL,
  `subject` varchar(500) NOT NULL DEFAULT '',
  `content` longtext,
  `is_read` tinyint(1) NOT NULL DEFAULT '0',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0',
  `sent_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `thread_id` int NOT NULL DEFAULT '0',
  `in_reply_to` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_emails_receiver_date` (`receiver`,`sent_at`),
  KEY `idx_emails_sender_date` (`sender`,`sent_at`),
  KEY `idx_emails_thread` (`thread_id`),
  KEY `idx_emails_sent_at` (`sent_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dữ liệu mẫu (Seed) bảng `emails`
--
INSERT INTO `emails` (`id`, `sender`, `receiver`, `subject`, `content`, `is_read`, `is_deleted`, `sent_at`, `thread_id`, `in_reply_to`) VALUES
-- Luồng trao đổi dự án (Thread 1001)
(1001, 'van_an@mail.local', 'thi_mai@mail.local', '[Kế hoạch] Triển khai dự án Mail Server quý 4/2026', 'Chào chị Mai và anh Nam,\r\n\r\nEm gửi kế hoạch tổng thể triển khai dự án Mail Server cho công ty trong quý 4.\r\nMục tiêu chính bao gồm:\r\n1. Hoàn thiện giao diện hòm thư theo phong cách Gmail hiện đại.\r\n2. Tối ưu bộ đệm kết nối giao thức SMTP và POP3.\r\n3. Nâng cấp tính năng tìm kiếm nâng cao và lọc theo nhãn.\r\n\r\nNhờ anh chị xem qua file đính kèm và cho em xin ý kiến trước buổi họp thứ Hai tuần tới ạ.\r\n\r\nTrân trọng,\r\nNguyễn Văn An', 1, 0, '2026-10-15 08:30:00', 1001, NULL),
(1002, 'thi_mai@mail.local', 'van_an@mail.local', 'Re: [Kế hoạch] Triển khai dự án Mail Server quý 4/2026', 'Chào An,\r\n\r\nChị đã xem qua tài liệu kế hoạch. Về cơ bản các mốc thời gian (milestones) rất hợp lý.\r\nChị có một số góp ý nhỏ:\r\n- Bổ sung thêm phần kiểm thử tải (load testing) khi có trên 1000 người dùng đồng thời.\r\n- Tích hợp thêm xác thực mật khẩu qua mã bảo mật.\r\n\r\nThứ Hai 9h sáng nhóm mình sẽ họp trực tuyến để thống nhất nhé.\r\n\r\nTrần Thị Mai', 1, 0, '2026-10-15 10:15:00', 1001, 1001),
(1003, 'hoang_nam@mail.local', 'van_an@mail.local', 'Re: [Kế hoạch] Triển khai dự án Mail Server quý 4/2026', 'Chào cả nhóm,\r\n\r\nNam hoàn toàn nhất trí với kế hoạch của An và đề xuất của chị Mai.\r\nPhần kiểm thử tải Nam sẽ chuẩn bị kịch bản đo kiểm vào cuối tuần này.\r\n\r\nHẹn gặp mọi người vào sáng thứ Hai!\r\n\r\nLê Hoàng Nam', 0, 0, '2026-10-15 14:20:00', 1001, 1002),

-- Thông báo từ Phòng Nhân sự
(1004, 'thu_trang@mail.local', 'van_an@mail.local', '[Thông báo] Lịch nghỉ mát & Hoạt động Team Building tháng 11', 'Thân gửi toàn thể cán bộ nhân viên,\r\n\r\nPhòng Nhân sự xin trân trọng thông báo kế hoạch hoạt động Team Building năm 2026:\r\n- Thời gian: Ngày 05/11 đến 07/11/2026.\r\n- Địa điểm: Flamingo Đại Lải Resort, Vĩnh Phúc.\r\n- Chủ đề: "Gắn kết yêu thương - Vươn tầm bứt phá".\r\n\r\nCác trưởng bộ phận vui lòng tổng hợp danh sách thành viên tham gia trước 17h00 ngày 25/10 để Ban tổ chức sắp xếp phương tiện chu đáo.\r\n\r\nChúc mọi người có một chuyến đi vui vẻ và nhiều trải nghiệm ý nghĩa!\r\n\r\nPhạm Thu Trang - Phòng Nhân sự', 0, 0, '2026-10-16 09:00:00', 1004, NULL),

-- Báo cáo kỹ thuật hạ tầng (có tệp đính kèm)
(1005, 'minh_duc@mail.local', 'van_an@mail.local', 'Gửi anh An: Báo cáo kỹ thuật hạ tầng mạng & backup database', 'Anh An thân mến,\r\n\r\nEm gửi anh bản báo cáo kiểm toán bảo mật và tài liệu cấu hình sao lưu cơ sở dữ liệu MySQL định kỳ.\r\nEm đã đính kèm tệp chi tiết cấu hình hệ thống.\r\n\r\nAnh xem giúp em phần thông số port SMTP (2525) và POP3 (1110) đã chuẩn theo cấu hình máy chủ chưa nhé.\r\n\r\nCảm ơn anh,\r\nĐỗ Minh Đức', 1, 0, '2026-10-16 16:45:00', 1005, NULL),

-- Thư mời Tech Talk
(1006, 'thi_mai@mail.local', 'van_an@mail.local', 'Thư mời tham gia buổi chia sẻ công nghệ (Tech Talk) tuần này', 'Chào bạn An,\r\n\r\nTuần này phòng R&D tổ chức buổi Tech Talk với chủ đề:\r\n"Tối ưu hiệu năng ứng dụng Java Swing & Xử lý luồng Socket đồng thời"\r\n- Diễn giả: Anh Lê Hoàng Nam (Senior Backend Engineer)\r\n- Thời gian: 15h00 Thứ Sáu, ngày 23/10/2026\r\n- Địa điểm: Phòng họp tầng 5 (Hội trường Đào tạo)\r\n\r\nBuổi chia sẻ mở cửa tự do cho tất cả các lập trình viên quan tâm. Rất mong bạn bớt chút thời gian tham dự!\r\n\r\nBan tổ chức Tech Talk', 1, 0, '2026-10-17 11:10:00', 1006, NULL),

-- Thư gửi đi (Sent) từ van_an
(1007, 'van_an@mail.local', 'thu_trang@mail.local', 'Chào mừng Trang gia nhập đội ngũ phát triển Mail Server', 'Chào Trang,\r\n\r\nThay mặt nhóm kỹ thuật, anh rất vui mừng chào đón em chính thức gia nhập team.\r\nAnh đã gửi yêu cầu cấp quyền truy cập Git repository và tài khoản Mail nội bộ cho em.\r\nNếu cần hỗ trợ cài đặt môi trường Java 17 và Maven, em cứ nhắn anh bất kỳ lúc nào nhé.\r\n\r\nChúc em khởi đầu thật thuận lợi và nhiều niềm vui tại công ty!\r\n\r\nNguyễn Văn An', 1, 0, '2026-10-14 09:30:00', 1007, NULL),

-- Thư trong Thùng rác (Trash - is_deleted = 1)
(1008, 'thu_trang@mail.local', 'van_an@mail.local', '[Bản tin cũ] Khuyến mãi thiết bị văn phòng phẩm tháng 9', 'Bản tin văn phòng phẩm định kỳ tháng 9. Thư đã xử lý và chuyển vào thùng rác.', 1, 1, '2026-09-30 14:00:00', 1008, NULL),

-- Trao đổi nội bộ giữa Mai và Nam
(1009, 'thi_mai@mail.local', 'hoang_nam@mail.local', 'Đánh giá sơ bộ thiết kế cơ sở dữ liệu Mail Server', 'Chào Nam,\r\n\r\nChị thấy các bảng emails, users và attachments đã được tối ưu chỉ mục (indexes) rất tốt.\r\nNam nhớ kiểm tra thêm trường hợp xoá cascade khi người dùng xoá tài khoản nhé.\r\n\r\nCảm ơn em!\r\nTrần Thị Mai', 1, 0, '2026-10-17 14:00:00', 1009, NULL);

-- --------------------------------------------------------

--
-- Cấu trúc bảng `starred_emails`
--
CREATE TABLE `starred_emails` (
  `id` int NOT NULL AUTO_INCREMENT,
  `email_id` int NOT NULL,
  `username` varchar(255) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_starred_email_user` (`email_id`,`username`),
  KEY `idx_starred_user` (`username`),
  CONSTRAINT `fk_starred_email` FOREIGN KEY (`email_id`) REFERENCES `emails` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dữ liệu mẫu (Seed) bảng `starred_emails` (Thư được gắn dấu sao)
--
INSERT INTO `starred_emails` (`id`, `email_id`, `username`, `created_at`) VALUES
(1, 1001, 'van_an@mail.local', '2026-10-15 08:35:00'),
(2, 1005, 'van_an@mail.local', '2026-10-16 17:00:00');

-- --------------------------------------------------------

--
-- Cấu trúc bảng `attachments`
--
CREATE TABLE `attachments` (
  `id` int NOT NULL AUTO_INCREMENT,
  `email_id` int DEFAULT NULL,
  `filename` varchar(255) NOT NULL,
  `file_size` int NOT NULL,
  `content_type` varchar(255) NOT NULL,
  `file_data` longblob NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_attachments_email` (`email_id`),
  CONSTRAINT `fk_attachments_email` FOREIGN KEY (`email_id`) REFERENCES `emails` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dữ liệu mẫu (Seed) bảng `attachments` (Tệp đính kèm)
--
INSERT INTO `attachments` (`id`, `email_id`, `filename`, `file_size`, `content_type`, `file_data`, `created_at`) VALUES
(1, 1001, 'ke-hoach-trien-khai.txt', 115, 'text/plain', 0x4b6520686f61636820747269656e206b68616920647520616e204d61696c205365727665722051757920342f323032362e204d756320746965753a20534d54502c20504f50332c205377696e672055492e, '2026-10-15 08:30:00'),
(2, 1005, 'bao-cao-ha-tang.txt', 123, 'text/plain', 0x4361752068696e682068612074616e673a20534d545020506f72743d323532352c20504f503320506f72743d313131302e204261636b7570204d7953514c2030303a30302068616e67206e6761792e, '2026-10-16 16:45:00');

--
-- Đặt lại giá trị khởi tạo AUTO_INCREMENT cho các bảng
--
ALTER TABLE `users` AUTO_INCREMENT = 10;
ALTER TABLE `emails` AUTO_INCREMENT = 1020;
ALTER TABLE `starred_emails` AUTO_INCREMENT = 10;
ALTER TABLE `attachments` AUTO_INCREMENT = 10;

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
