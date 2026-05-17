package com.example.TTCS_WebDatBan.controller.customer;

import com.example.TTCS_WebDatBan.config.VnPayConfig;
import com.example.TTCS_WebDatBan.entity.Booking;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import com.example.TTCS_WebDatBan.util.VnPayUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.TTCS_WebDatBan.entity.BookingItem;
import com.example.TTCS_WebDatBan.repository.BookingItemRepository;

import java.util.List;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import com.example.TTCS_WebDatBan.service.EmailService;

@Controller
public class PaymentController {

    private final BookingRepository bookingRepository;
    private final VnPayConfig vnPayConfig;
    private final BookingItemRepository bookingItemRepository;
    private final EmailService emailService;

    public PaymentController(BookingRepository bookingRepository,
                             BookingItemRepository bookingItemRepository,
                             VnPayConfig vnPayConfig,
                             EmailService emailService) {

        this.bookingRepository = bookingRepository;
        this.bookingItemRepository = bookingItemRepository;
        this.vnPayConfig = vnPayConfig;
        this.emailService = emailService;
    }
    @GetMapping("/payment/vnpay")
    public String createVnPayPayment(HttpSession session, HttpServletRequest request) {
        Booking booking = (Booking) session.getAttribute("pendingBooking");

        if (booking == null) {
            return "redirect:/";
        }

        long amount = booking.getTotalAmount() * 100L;

        String txnRef = String.valueOf(System.currentTimeMillis());

        session.setAttribute("pendingTxnRef", txnRef);

        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");

        String createDate = formatter.format(calendar.getTime());

        calendar.add(Calendar.MINUTE, 15);
        String expireDate = formatter.format(calendar.getTime());

        Map<String, String> params = new HashMap<>();
        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", vnPayConfig.tmnCode);
        params.put("vnp_Amount", String.valueOf(amount));
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", txnRef);
        params.put("vnp_OrderInfo", "Thanh toan dat ban nha hang");
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", vnPayConfig.returnUrl);
        params.put("vnp_IpAddr", getIpAddress(request));
        params.put("vnp_CreateDate", createDate);
        params.put("vnp_ExpireDate", expireDate);

        String hashData = VnPayUtil.buildHashData(params);
        String secureHash = VnPayUtil.hmacSHA512(vnPayConfig.hashSecret, hashData);

        String queryUrl = VnPayUtil.buildQueryUrl(params);
        String paymentUrl = vnPayConfig.payUrl + "?" + queryUrl + "&vnp_SecureHash=" + secureHash;

        return "redirect:" + paymentUrl;
    }

    @GetMapping("/payment/vnpay-return")
    public String vnPayReturn(HttpServletRequest request, HttpSession session) {
        Map<String, String> fields = new HashMap<>();

        for (Enumeration<String> params = request.getParameterNames(); params.hasMoreElements();) {
            String fieldName = params.nextElement();
            String fieldValue = request.getParameter(fieldName);

            if (fieldValue != null && !fieldValue.isEmpty()) {
                fields.put(fieldName, fieldValue);
            }
        }

        String receivedSecureHash = fields.remove("vnp_SecureHash");
        fields.remove("vnp_SecureHashType");

        String hashData = VnPayUtil.buildHashData(fields);
        String calculatedSecureHash = VnPayUtil.hmacSHA512(vnPayConfig.hashSecret, hashData);

        String responseCode = request.getParameter("vnp_ResponseCode");
        String transactionStatus = request.getParameter("vnp_TransactionStatus");
        String txnRef = request.getParameter("vnp_TxnRef");

        String pendingTxnRef = (String) session.getAttribute("pendingTxnRef");
        Booking pendingBooking = (Booking) session.getAttribute("pendingBooking");

        boolean validSignature = calculatedSecureHash.equalsIgnoreCase(receivedSecureHash);
        boolean paidSuccess = "00".equals(responseCode) && "00".equals(transactionStatus);
        boolean sameTransaction = pendingTxnRef != null && pendingTxnRef.equals(txnRef);

        if (validSignature && paidSuccess && sameTransaction && pendingBooking != null) {
            Booking savedBooking = bookingRepository.save(pendingBooking);

            List<BookingItem> pendingItems =
                    (List<BookingItem>) session.getAttribute("pendingBookingItems");

            if (pendingItems != null) {
                for (BookingItem item : pendingItems) {
                    item.setBooking(savedBooking);
                    bookingItemRepository.save(item);
                }
            }
            emailService.sendNewBookingToRestaurantOwner(savedBooking, pendingItems);
            session.removeAttribute("pendingBooking");
            session.removeAttribute("pendingBookingItems");
            session.removeAttribute("pendingTxnRef");

            return "redirect:/payment-success/" + savedBooking.getId();
        }

        return "redirect:/payment-failed";
    }

    private String getIpAddress(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-FORWARDED-FOR");

        if (ipAddress == null || ipAddress.isEmpty()) {
            ipAddress = request.getRemoteAddr();
        }

        return ipAddress;
    }
}