package com.example.TTCS_WebDatBan.service;

import com.example.TTCS_WebDatBan.entity.Booking;
import com.example.TTCS_WebDatBan.entity.BookingItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import com.example.TTCS_WebDatBan.entity.ManagerRequest;
import com.example.TTCS_WebDatBan.entity.Restaurant;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.MimeMessageHelper;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendNewBookingToRestaurantOwner(Booking booking, List<BookingItem> items) {
        String ownerEmail = booking.getRestaurant().getOwnerEmail();

        if (ownerEmail == null || ownerEmail.isBlank()) {
            return;
        }

        StringBuilder foodContent = new StringBuilder();

        if (items == null || items.isEmpty()) {
            foodContent.append("<tr>")
                    .append("<td colspan='3' style='padding:12px;border-top:1px solid #eee;color:#666;'>")
                    .append("Không chọn món trước")
                    .append("</td>")
                    .append("</tr>");
        } else {
            for (BookingItem item : items) {
                foodContent.append("<tr>")
                        .append("<td style='padding:12px;border-top:1px solid #eee;'>")
                        .append(item.getFood().getName())
                        .append("</td>")
                        .append("<td style='padding:12px;border-top:1px solid #eee;text-align:center;'>")
                        .append(item.getQuantity())
                        .append("</td>")
                        .append("<td style='padding:12px;border-top:1px solid #eee;text-align:right;'>")
                        .append(item.getPrice())
                        .append("đ</td>")
                        .append("</tr>");
            }
        }

        String confirmUrl = "http://localhost:8081/booking/confirm/" + booking.getId();
        String rejectUrl = "http://localhost:8081/booking/reject/" + booking.getId();

        String html =
                "<div style='background:#f6f1eb;padding:30px;font-family:Arial,sans-serif;color:#2b1d12;'>" +

                        "<div style='max-width:760px;margin:0 auto;background:#ffffff;border-radius:18px;overflow:hidden;" +
                        "box-shadow:0 12px 35px rgba(0,0,0,0.12);'>" +

                        "<div style='background:#2b1d12;color:#ffffff;padding:24px 28px;'>" +
                        "<h1 style='margin:0;font-size:26px;'>WebDatBan</h1>" +
                        "<p style='margin:8px 0 0;color:#f5d7aa;'>Có đơn đặt bàn mới cần xử lý</p>" +
                        "</div>" +

                        "<div style='padding:28px;'>" +
                        "<h2 style='margin-top:0;color:#b7791f;'>Đơn đặt bàn mới #" + booking.getId() + "</h2>" +
                        "<p style='font-size:15px;color:#5f4a36;'>Bạn có một đơn đặt bàn mới. Vui lòng kiểm tra thông tin và chọn xác nhận hoặc từ chối.</p>" +

                        "<div style='display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-top:22px;'>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#fffaf4;'>" +
                        "<h3 style='margin-top:0;color:#2b1d12;'>Thông tin khách hàng</h3>" +
                        "<p><b>Khách hàng:</b> " + booking.getCustomerName() + "</p>" +
                        "<p><b>Số điện thoại:</b> " + booking.getCustomerPhone() + "</p>" +
                        "<p><b>Email:</b> " + booking.getCustomerEmail() + "</p>" +
                        "</div>" +

                        "</div>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#ffffff;margin-top:18px;'>" +
                        "<h3 style='margin-top:0;color:#2b1d12;'>Chi tiết đặt bàn</h3>" +
                        "<p><b>Ngày đến:</b> " + booking.getBookingDate() + "</p>" +
                        "<p><b>Giờ đến:</b> " + booking.getBookingTime() + "</p>" +
                        "<p><b>Số lượng người:</b> " + booking.getNumberOfPeople() + "</p>" +
                        "<p><b>Tổng tiền:</b> " + booking.getTotalAmount() + "đ</p>" +
                        "<p><b>Trạng thái:</b> " + booking.getStatus() + "</p>" +
                        "</div>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;margin-top:18px;overflow:hidden;'>" +
                        "<h3 style='margin:0;padding:16px 18px;background:#fff8f0;color:#2b1d12;'>Món ăn đã chọn</h3>" +
                        "<table style='width:100%;border-collapse:collapse;font-size:14px;'>" +
                        "<thead>" +
                        "<tr style='background:#f6f1eb;'>" +
                        "<th style='padding:12px;text-align:left;'>Món ăn</th>" +
                        "<th style='padding:12px;text-align:center;'>Số lượng</th>" +
                        "<th style='padding:12px;text-align:right;'>Giá</th>" +
                        "</tr>" +
                        "</thead>" +
                        "<tbody>" + foodContent + "</tbody>" +
                        "</table>" +
                        "</div>" +

                        "<div style='margin-top:26px;text-align:center;'>" +
                        "<a href='" + confirmUrl + "' " +
                        "style='display:inline-block;background:#22a447;color:white;text-decoration:none;" +
                        "padding:14px 28px;border-radius:12px;font-weight:bold;margin-right:12px;'>" +
                        "✓ Xác nhận đơn</a>" +

                        "<a href='" + rejectUrl + "' " +
                        "style='display:inline-block;background:#d93025;color:white;text-decoration:none;" +
                        "padding:14px 28px;border-radius:12px;font-weight:bold;'>" +
                        "✕ Từ chối đơn</a>" +
                        "</div>" +

                        "<p style='margin-top:28px;padding:14px;background:#fff8e1;border-radius:12px;color:#7a4b00;font-size:14px;'>" +
                        "Lưu ý: Đây là email tự động từ hệ thống WebDatBan. Vui lòng không trả lời email này." +
                        "</p>" +

                        "</div>" +

                        "<div style='text-align:center;padding:18px;color:#8a7764;font-size:13px;background:#faf7f3;'>" +
                        "© 2026 WebDatBan" +
                        "</div>" +

                        "</div>" +
                        "</div>";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(ownerEmail);
            helper.setSubject("Có đơn đặt bàn mới #" + booking.getId());
            helper.setText(html, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Không thể gửi email đặt bàn", e);
        }
    }
    public void sendBookingConfirmedToCustomer(Booking booking) {
        if (booking.getCustomerEmail() == null || booking.getCustomerEmail().isBlank()) {
            return;
        }

        String html =
                "<div style='background:#f6f1eb;padding:30px;font-family:Arial,sans-serif;color:#2b1d12;'>" +
                        "<div style='max-width:720px;margin:auto;background:#fff;border-radius:18px;overflow:hidden;box-shadow:0 12px 35px rgba(0,0,0,0.12);'>" +

                        "<div style='background:#1f3c88;color:#fff;padding:24px 28px;'>" +
                        "<h1 style='margin:0;font-size:26px;'>WebDatBan</h1>" +
                        "<p style='margin:8px 0 0;color:#dbe7ff;'>Đơn đặt bàn đã được xác nhận</p>" +
                        "</div>" +

                        "<div style='padding:28px;'>" +
                        "<h2 style='margin-top:0;color:#22a447;'>✓ Đặt bàn thành công</h2>" +
                        "<p>Xin chào <b>" + booking.getCustomerName() + "</b>, nhà hàng đã xác nhận đơn đặt bàn của bạn.</p>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#fffaf4;margin-top:20px;'>" +
                        "<h3 style='margin-top:0;'>Thông tin đặt bàn</h3>" +
                        "<p><b>Mã booking:</b> #" + booking.getId() + "</p>" +
                        "<p><b>Nhà hàng:</b> " + booking.getRestaurant().getName() + "</p>" +
                        "<p><b>Tên khách hàng:</b> " + booking.getCustomerName() + "</p>" +
                        "<p><b>Số điện thoại:</b> " + booking.getCustomerPhone() + "</p>" +
                        "<p><b>Email:</b> " + booking.getCustomerEmail() + "</p>" +
                        "<p><b>Ngày đến:</b> " + booking.getBookingDate() + "</p>" +
                        "<p><b>Giờ đến:</b> " + booking.getBookingTime() + "</p>" +
                        "<p><b>Số lượng người:</b> " + booking.getNumberOfPeople() + "</p>" +
                        "<p><b>Tổng tiền:</b> " + booking.getTotalAmount() + "đ</p>" +
                        "<div style='display:inline-block;background:#22a447;color:white;padding:10px 18px;border-radius:10px;font-weight:bold;margin-top:10px;'>ĐÃ XÁC NHẬN</div>" +
                        "</div>" +

                        "<p style='margin-top:24px;color:#7a6a58;'>Vui lòng đến đúng giờ để nhà hàng phục vụ tốt nhất.</p>" +
                        "</div>" +

                        "<div style='text-align:center;padding:18px;background:#faf7f3;color:#8a7764;font-size:13px;'>© 2026 WebDatBan</div>" +
                        "</div></div>";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(booking.getCustomerEmail());
            helper.setSubject("Đơn đặt bàn đã được xác nhận");
            helper.setText(html, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Không thể gửi email xác nhận booking", e);
        }
    }

    public void sendBookingRejectedToCustomer(Booking booking) {
        if (booking.getCustomerEmail() == null || booking.getCustomerEmail().isBlank()) {
            return;
        }

        String html =
                "<div style='background:#f6f1eb;padding:30px;font-family:Arial,sans-serif;color:#2b1d12;'>" +
                        "<div style='max-width:720px;margin:auto;background:#fff;border-radius:18px;overflow:hidden;box-shadow:0 12px 35px rgba(0,0,0,0.12);'>" +

                        "<div style='background:#5a1f1f;color:#fff;padding:24px 28px;'>" +
                        "<h1 style='margin:0;font-size:26px;'>WebDatBan</h1>" +
                        "<p style='margin:8px 0 0;color:#ffd7d7;'>Đơn đặt bàn đã bị từ chối</p>" +
                        "</div>" +

                        "<div style='padding:28px;'>" +
                        "<h2 style='margin-top:0;color:#d93025;'>✕ Đơn đặt bàn chưa được xác nhận</h2>" +
                        "<p>Xin chào <b>" + booking.getCustomerName() + "</b>, rất tiếc nhà hàng hiện không thể xác nhận đơn đặt bàn của bạn.</p>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#fffaf4;margin-top:20px;'>" +
                        "<h3 style='margin-top:0;'>Thông tin đặt bàn</h3>" +
                        "<p><b>Mã booking:</b> #" + booking.getId() + "</p>" +
                        "<p><b>Nhà hàng:</b> " + booking.getRestaurant().getName() + "</p>" +
                        "<p><b>Tên khách hàng:</b> " + booking.getCustomerName() + "</p>" +
                        "<p><b>Số điện thoại:</b> " + booking.getCustomerPhone() + "</p>" +
                        "<p><b>Email:</b> " + booking.getCustomerEmail() + "</p>" +
                        "<p><b>Ngày đến:</b> " + booking.getBookingDate() + "</p>" +
                        "<p><b>Giờ đến:</b> " + booking.getBookingTime() + "</p>" +
                        "<p><b>Số lượng người:</b> " + booking.getNumberOfPeople() + "</p>" +
                        "<p><b>Tổng tiền:</b> " + booking.getTotalAmount() + "đ</p>" +
                        "<div style='display:inline-block;background:#d93025;color:white;padding:10px 18px;border-radius:10px;font-weight:bold;margin-top:10px;'>ĐÃ TỪ CHỐI</div>" +
                        "</div>" +

                        "<p style='margin-top:24px;color:#7a6a58;'>Vui lòng liên hệ nhà hàng để biết thêm thông tin.</p>" +
                        "</div>" +

                        "<div style='text-align:center;padding:18px;background:#faf7f3;color:#8a7764;font-size:13px;'>© 2026 WebDatBan</div>" +
                        "</div></div>";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(booking.getCustomerEmail());
            helper.setSubject("Đơn đặt bàn đã bị từ chối");
            helper.setText(html, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Không thể gửi email từ chối booking", e);
        }
    }

    public void sendManagerRequestToAdmin(ManagerRequest request) {
        String approveUrl = "http://localhost:8081/admin/manager-requests/" + request.getId() + "/approve";
        String rejectUrl = "http://localhost:8081/admin/manager-requests/" + request.getId() + "/reject";

        String html =
                "<div style='background:#f6f1eb;padding:30px;font-family:Arial,sans-serif;color:#2b1d12;'>" +
                        "<div style='max-width:720px;margin:auto;background:#fff;border-radius:18px;overflow:hidden;box-shadow:0 12px 35px rgba(0,0,0,0.12);'>" +

                        "<div style='background:#2b1d12;color:#fff;padding:24px 28px;'>" +
                        "<h1 style='margin:0;font-size:26px;'>WebDatBan</h1>" +
                        "<p style='margin:8px 0 0;color:#f5d7aa;'>Yêu cầu đăng ký Manager mới</p>" +
                        "</div>" +

                        "<div style='padding:28px;'>" +
                        "<h2 style='margin-top:0;color:#b7791f;'>Có yêu cầu Manager chờ duyệt</h2>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#fffaf4;margin-top:20px;'>" +
                        "<h3 style='margin-top:0;'>Thông tin người đăng ký</h3>" +
                        "<p><b>Họ tên:</b> " + request.getFullName() + "</p>" +
                        "<p><b>Số điện thoại:</b> " + request.getPhone() + "</p>" +
                        "<p><b>CCCD:</b> " + request.getCitizenId() + "</p>" +
                        "<p><b>Email:</b> " + request.getEmail() + "</p>" +
                        "<p><b>Lý do:</b> " + request.getReason() + "</p>" +
                        "<p><b>Trạng thái:</b> " + request.getStatus() + "</p>" +
                        "</div>" +

                        "<div style='margin-top:26px;text-align:center;'>" +
                        "<a href='" + approveUrl + "' style='display:inline-block;background:#22a447;color:white;text-decoration:none;padding:14px 28px;border-radius:12px;font-weight:bold;margin-right:12px;'>✓ Duyệt Manager</a>" +
                        "<a href='" + rejectUrl + "' style='display:inline-block;background:#d93025;color:white;text-decoration:none;padding:14px 28px;border-radius:12px;font-weight:bold;'>✕ Từ chối</a>" +
                        "</div>" +

                        "<p style='margin-top:28px;padding:14px;background:#fff8e1;border-radius:12px;color:#7a4b00;font-size:14px;'>Email tự động từ hệ thống WebDatBan.</p>" +
                        "</div>" +

                        "<div style='text-align:center;padding:18px;background:#faf7f3;color:#8a7764;font-size:13px;'>© 2026 WebDatBan</div>" +
                        "</div></div>";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo("ntcmailprivate@gmail.com");
            helper.setSubject("Có yêu cầu đăng ký Manager mới");
            helper.setText(html, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Không thể gửi email đăng ký Manager", e);
        }
    }

    public void sendRestaurantRegisterToAdmin(Restaurant restaurant) {
        String approveUrl = "http://localhost:8081/admin/restaurant-requests/" + restaurant.getId() + "/approve";
        String rejectUrl = "http://localhost:8081/admin/restaurant-requests/" + restaurant.getId() + "/reject";

        String html =
                "<div style='background:#f6f1eb;padding:30px;font-family:Arial,sans-serif;color:#2b1d12;'>" +
                        "<div style='max-width:760px;margin:auto;background:#fff;border-radius:18px;overflow:hidden;box-shadow:0 12px 35px rgba(0,0,0,0.12);'>" +

                        "<div style='background:#2b1d12;color:#fff;padding:24px 28px;'>" +
                        "<h1 style='margin:0;font-size:26px;'>WebDatBan</h1>" +
                        "<p style='margin:8px 0 0;color:#f5d7aa;'>Nhà hàng mới chờ admin duyệt</p>" +
                        "</div>" +

                        "<div style='padding:28px;'>" +
                        "<h2 style='margin-top:0;color:#b7791f;'>Có nhà hàng mới được đăng ký</h2>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#fffaf4;margin-top:20px;'>" +
                        "<h3 style='margin-top:0;'>Thông tin nhà hàng</h3>" +
                        "<p><b>Tên nhà hàng:</b> " + restaurant.getName() + "</p>" +
                        "<p><b>Thành phố:</b> " + restaurant.getCity() + "</p>" +
                        "<p><b>Địa chỉ:</b> " + restaurant.getAddress() + "</p>" +
                        "<p><b>Loại ẩm thực:</b> " + restaurant.getCuisineType() + "</p>" +
                        "<p><b>Mô hình phục vụ:</b> " + restaurant.getServiceType() + "</p>" +
                        "<p><b>Khoảng giá:</b> " + restaurant.getPriceRange() + "</p>" +
                        "<p><b>Sức chứa:</b> " + restaurant.getCapacity() + "</p>" +
                        "<div style='display:inline-block;background:#f9ab00;color:#2b1d12;padding:10px 18px;border-radius:10px;font-weight:bold;margin-top:10px;'>CHỜ DUYỆT</div>" +
                        "</div>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#ffffff;margin-top:18px;'>" +
                        "<h3 style='margin-top:0;'>Thông tin chủ nhà hàng</h3>" +
                        "<p><b>Chủ nhà hàng:</b> " + restaurant.getOwnerName() + "</p>" +
                        "<p><b>SĐT chủ nhà hàng:</b> " + restaurant.getContactPhone() + "</p>" +
                        "<p><b>Email chủ nhà hàng:</b> " + restaurant.getOwnerEmail() + "</p>" +
                        "</div>" +

                        "<div style='margin-top:26px;text-align:center;'>" +
                        "<a href='" + approveUrl + "' style='display:inline-block;background:#22a447;color:white;text-decoration:none;padding:14px 28px;border-radius:12px;font-weight:bold;margin-right:12px;'>✓ Duyệt nhà hàng</a>" +
                        "<a href='" + rejectUrl + "' style='display:inline-block;background:#d93025;color:white;text-decoration:none;padding:14px 28px;border-radius:12px;font-weight:bold;'>✕ Từ chối</a>" +
                        "</div>" +

                        "<p style='margin-top:28px;padding:14px;background:#fff8e1;border-radius:12px;color:#7a4b00;font-size:14px;'>Email tự động từ hệ thống WebDatBan.</p>" +
                        "</div>" +

                        "<div style='text-align:center;padding:18px;background:#faf7f3;color:#8a7764;font-size:13px;'>© 2026 WebDatBan</div>" +
                        "</div></div>";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo("ntcmailprivate@gmail.com");
            helper.setSubject("Có nhà hàng mới chờ duyệt");
            helper.setText(html, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Không thể gửi email đăng ký nhà hàng", e);
        }
    }
    public void sendManagerApprovedEmail(ManagerRequest request) {

        String html =
                "<div style='padding:30px;background:#f6f1eb;font-family:Arial'>" +
                        "<div style='max-width:700px;margin:auto;background:white;border-radius:16px;overflow:hidden'>" +

                        "<div style='background:#1f3c88;color:white;padding:24px'>" +
                        "<h1>WebDatBan</h1>" +
                        "<p>Tài khoản Manager đã được duyệt</p>" +
                        "</div>" +

                        "<div style='padding:28px'>" +
                        "<h2 style='color:#22a447'>✓ Chúc mừng bạn!</h2>" +

                        "<p>Yêu cầu đăng ký Manager của bạn đã được admin phê duyệt.</p>" +

                        "<div style='background:#fffaf4;padding:18px;border-radius:12px;border:1px solid #ead8c0'>" +
                        "<p><b>Họ tên:</b> " + request.getFullName() + "</p>" +
                        "<p><b>Số điện thoại:</b> " + request.getPhone() + "</p>" +
                        "<p><b>Email:</b> " + request.getEmail() + "</p>" +
                        "<p><b>Trạng thái:</b> APPROVED</p>" +
                        "</div>" +

                        "<p style='margin-top:24px'>Bây giờ bạn đã có thể đăng ký và quản lý nhà hàng trên hệ thống WebDatBan.</p>" +

                        "</div></div></div>";

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(request.getEmail());
            helper.setSubject("Yêu cầu Manager đã được duyệt");
            helper.setText(html, true);

            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void sendManagerRejectedEmail(ManagerRequest request) {

        String html =
                "<div style='padding:30px;background:#f6f1eb;font-family:Arial'>" +
                        "<div style='max-width:700px;margin:auto;background:white;border-radius:16px;overflow:hidden'>" +

                        "<div style='background:#7a1f1f;color:white;padding:24px'>" +
                        "<h1>WebDatBan</h1>" +
                        "<p>Yêu cầu Manager bị từ chối</p>" +
                        "</div>" +

                        "<div style='padding:28px'>" +
                        "<h2 style='color:#d93025'>✕ Rất tiếc!</h2>" +

                        "<p>Yêu cầu đăng ký Manager của bạn chưa được admin chấp nhận.</p>" +
                        "<div style='background:#fffaf4;padding:18px;border-radius:12px;border:1px solid #ead8c0'>" +
                        "<p><b>Họ tên:</b> " + request.getFullName() + "</p>" +
                        "<p><b>Số điện thoại:</b> " + request.getPhone() + "</p>" +
                        "<p><b>Email:</b> " + request.getEmail() + "</p>" +
                        "<p><b>Trạng thái:</b> REJECTED</p>" +
                        "</div>" +
                        "<p style='margin-top:24px'>Bạn có thể gửi lại yêu cầu khác trong tương lai.</p>" +

                        "</div></div></div>";

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(request.getEmail());
            helper.setSubject("Yêu cầu Manager bị từ chối");
            helper.setText(html, true);

            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void sendRestaurantApprovedEmail(Restaurant restaurant) {

        if (restaurant.getOwnerEmail() == null || restaurant.getOwnerEmail().isBlank()) {
            return;
        }

        String html =
                "<div style='background:#f6f1eb;padding:30px;font-family:Arial,sans-serif;color:#2b1d12;'>" +
                        "<div style='max-width:760px;margin:auto;background:white;border-radius:18px;overflow:hidden;box-shadow:0 12px 35px rgba(0,0,0,0.12);'>" +

                        "<div style='background:#1f3c88;color:white;padding:24px 28px;'>" +
                        "<h1 style='margin:0;font-size:26px;'>WebDatBan</h1>" +
                        "<p style='margin:8px 0 0;color:#dbe7ff;'>Nhà hàng đã được admin phê duyệt</p>" +
                        "</div>" +

                        "<div style='padding:28px;'>" +
                        "<h2 style='margin-top:0;color:#22a447;'>✓ Nhà hàng đã được duyệt</h2>" +
                        "<p>Xin chào <b>" + restaurant.getOwnerName() + "</b>, nhà hàng của bạn đã được phê duyệt và hiển thị trên hệ thống.</p>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#fffaf4;margin-top:20px;'>" +
                        "<h3 style='margin-top:0;'>Thông tin nhà hàng</h3>" +
                        "<p><b>Tên nhà hàng:</b> " + restaurant.getName() + "</p>" +
                        "<p><b>Thành phố:</b> " + restaurant.getCity() + "</p>" +
                        "<p><b>Địa chỉ:</b> " + restaurant.getAddress() + "</p>" +
                        "<p><b>Loại ẩm thực:</b> " + restaurant.getCuisineType() + "</p>" +
                        "<p><b>Mô hình phục vụ:</b> " + restaurant.getServiceType() + "</p>" +
                        "<p><b>Giờ mở cửa:</b> " + restaurant.getOpeningHours() + "</p>" +
                        "<p><b>Khoảng giá:</b> " + restaurant.getPriceRange() + "</p>" +
                        "<p><b>Sức chứa:</b> " + restaurant.getCapacity() + " khách</p>" +
                        "<p><b>Mô tả:</b> " + restaurant.getDescription() + "</p>" +
                        "<div style='display:inline-block;background:#22a447;color:white;padding:10px 18px;border-radius:10px;font-weight:bold;margin-top:10px;'>APPROVED</div>" +
                        "</div>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#ffffff;margin-top:18px;'>" +
                        "<h3 style='margin-top:0;'>Thông tin chủ nhà hàng</h3>" +
                        "<p><b>Chủ nhà hàng:</b> " + restaurant.getOwnerName() + "</p>" +
                        "<p><b>SĐT:</b> " + restaurant.getContactPhone() + "</p>" +
                        "<p><b>Email nhận booking:</b> " + restaurant.getOwnerEmail() + "</p>" +
                        "</div>" +

                        "<p style='margin-top:24px;color:#7a6a58;'>Từ bây giờ khách hàng có thể xem và đặt bàn tại nhà hàng của bạn.</p>" +
                        "</div>" +

                        "<div style='text-align:center;padding:18px;background:#faf7f3;color:#8a7764;font-size:13px;'>© 2026 WebDatBan</div>" +
                        "</div></div>";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(restaurant.getOwnerEmail());
            helper.setSubject("Nhà hàng đã được duyệt");
            helper.setText(html, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void sendRestaurantRejectedEmail(Restaurant restaurant) {

        if (restaurant.getOwnerEmail() == null || restaurant.getOwnerEmail().isBlank()) {
            return;
        }

        String html =
                "<div style='background:#f6f1eb;padding:30px;font-family:Arial,sans-serif;color:#2b1d12;'>" +
                        "<div style='max-width:760px;margin:auto;background:white;border-radius:18px;overflow:hidden;box-shadow:0 12px 35px rgba(0,0,0,0.12);'>" +

                        "<div style='background:#7a1f1f;color:white;padding:24px 28px;'>" +
                        "<h1 style='margin:0;font-size:26px;'>WebDatBan</h1>" +
                        "<p style='margin:8px 0 0;color:#ffd7d7;'>Nhà hàng chưa được phê duyệt</p>" +
                        "</div>" +

                        "<div style='padding:28px;'>" +
                        "<h2 style='margin-top:0;color:#d93025;'>✕ Nhà hàng bị từ chối</h2>" +
                        "<p>Xin chào <b>" + restaurant.getOwnerName() + "</b>, rất tiếc nhà hàng của bạn chưa được admin chấp nhận.</p>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#fffaf4;margin-top:20px;'>" +
                        "<h3 style='margin-top:0;'>Thông tin nhà hàng</h3>" +
                        "<p><b>Tên nhà hàng:</b> " + restaurant.getName() + "</p>" +
                        "<p><b>Thành phố:</b> " + restaurant.getCity() + "</p>" +
                        "<p><b>Địa chỉ:</b> " + restaurant.getAddress() + "</p>" +
                        "<p><b>Loại ẩm thực:</b> " + restaurant.getCuisineType() + "</p>" +
                        "<p><b>Mô hình phục vụ:</b> " + restaurant.getServiceType() + "</p>" +
                        "<p><b>Giờ mở cửa:</b> " + restaurant.getOpeningHours() + "</p>" +
                        "<p><b>Khoảng giá:</b> " + restaurant.getPriceRange() + "</p>" +
                        "<p><b>Sức chứa:</b> " + restaurant.getCapacity() + " khách</p>" +
                        "<p><b>Mô tả:</b> " + restaurant.getDescription() + "</p>" +
                        "<div style='display:inline-block;background:#d93025;color:white;padding:10px 18px;border-radius:10px;font-weight:bold;margin-top:10px;'>REJECTED</div>" +
                        "</div>" +

                        "<div style='border:1px solid #ead8c0;border-radius:14px;padding:18px;background:#ffffff;margin-top:18px;'>" +
                        "<h3 style='margin-top:0;'>Thông tin chủ nhà hàng</h3>" +
                        "<p><b>Chủ nhà hàng:</b> " + restaurant.getOwnerName() + "</p>" +
                        "<p><b>SĐT:</b> " + restaurant.getContactPhone() + "</p>" +
                        "<p><b>Email:</b> " + restaurant.getOwnerEmail() + "</p>" +
                        "</div>" +

                        "<p style='margin-top:24px;color:#7a6a58;'>Bạn có thể kiểm tra lại thông tin và đăng ký lại nhà hàng sau.</p>" +
                        "</div>" +

                        "<div style='text-align:center;padding:18px;background:#faf7f3;color:#8a7764;font-size:13px;'>© 2026 WebDatBan</div>" +
                        "</div></div>";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(restaurant.getOwnerEmail());
            helper.setSubject("Nhà hàng bị từ chối");
            helper.setText(html, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}