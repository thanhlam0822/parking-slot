package com.example.vnpay_service.service;

import com.example.vnpay_service.config.VnpayConfig;
import com.example.vnpay_service.dto.request.CreateDepositDto;
import com.example.vnpay_service.dto.request.booking_payment_transaction.CreateBookingPaymentRequestDto;
import com.example.vnpay_service.dto.request.booking_payment_transaction.CreateBookingRequestDto;
import com.example.vnpay_service.dto.response.BaseResponse;
import com.example.vnpay_service.entity.BookingPaymentTransactionEntity;
import com.example.vnpay_service.enums.PaymentStatus;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VnpayService {

    @Value("${vnpay_Config.vnp_TmnCode}")
    private String vnp_TmnCode;

    @Value("${vnpay_Config.vnp_ReturnUrl}")
    private String vnp_ReturnUrl;

    @Value("${vnpay_Config.vnp_HashSecret}")
    private String secretKey;

    @Value("${vnpay_Config.vnp_PayUrl}")
    private String vnp_PayUrl;

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final BookingPaymentTransactionService bookingPaymentTransactionService;
    private final VnpayConfig vnpayConfig;
    private final NotificationService notificationService;

    public BaseResponse<String> startDeposit(CreateDepositDto dto, HttpServletRequest req, Long userId) {
        final String vnp_Version = "2.1.0";
        final String vnp_Command = "pay";
        final String orderType = "other";

        long amount = dto.getAmount() * 100;
        String vnp_TxnRef = VnpayConfig.getRandomNumber(8);
        String vnp_IpAddr = VnpayConfig.getIpAddress(req);

        Map<String, String> vnp_Params = new HashMap<>();
        vnp_Params.put("vnp_Version", vnp_Version);
        vnp_Params.put("vnp_Command", vnp_Command);
        vnp_Params.put("vnp_TmnCode", vnp_TmnCode);
        vnp_Params.put("vnp_Amount", String.valueOf(amount));
        vnp_Params.put("vnp_CurrCode", "VND");
        vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
        vnp_Params.put("vnp_OrderInfo", "Thanh toan don hang:" + vnp_TxnRef);
        vnp_Params.put("vnp_OrderType", orderType);
        vnp_Params.put("vnp_ReturnUrl", vnp_ReturnUrl);
        vnp_Params.put("vnp_IpAddr", vnp_IpAddr);
        // Optional: BankCode
        if (dto.getBankCode() != null && !dto.getBankCode().isEmpty()) {
            vnp_Params.put("vnp_BankCode", dto.getBankCode());
        }

        // Locale
        String locate = req.getParameter("language");
        vnp_Params.put("vnp_Locale", (locate != null && !locate.isEmpty()) ? locate : "vn");

        // Create & Expire date
        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        vnp_Params.put("vnp_CreateDate", formatter.format(cld.getTime()));

        cld.add(Calendar.MINUTE, 15);
        vnp_Params.put("vnp_ExpireDate", formatter.format(cld.getTime()));

        // Build query & hash
        String queryUrl = buildQuery(vnp_Params);
        String vnp_SecureHash = VnpayConfig.hmacSHA512(secretKey, buildHashData(vnp_Params));

        queryUrl += "&vnp_SecureHash=" + vnp_SecureHash;

        String paymentUrl = vnp_PayUrl + "?" + queryUrl;
        CreateBookingPaymentRequestDto createBookingPaymentRequestDto = CreateBookingPaymentRequestDto
                .builder()
                .parkingLotId(dto.getParkingLotId())
                .timeStartOrder(dto.getTimeStartOrder())
                .duration(dto.getDuration())
                .price(new BigDecimal(dto.getAmount()))
                .txnRef(vnp_TxnRef)
                .licensePlate(dto.getLicensePlate())
                .build();
        bookingPaymentTransactionService.createBookingPaymentTransaction(createBookingPaymentRequestDto, userId);
        return BaseResponse.success(paymentUrl);
    }

    /**
     * Build hash data (fieldName=fieldValue&...)
     */
    private String buildHashData(Map<String, String> params) {
        return params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> e.getKey() + "=" + encode(e.getValue()))
                .collect(Collectors.joining("&"));
    }

    /**
     * Build query string with encoded params
     */
    private String buildQuery(Map<String, String> params) {
        return params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
                .collect(Collectors.joining("&"));
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.US_ASCII);
    }

    public Map<String, String> handleIpn(Map<String, String> params) {
        Map<String, String> response = new HashMap<>();
        try {
            // Lấy vnp_SecureHash từ request
            String vnpSecureHash = params.get("vnp_SecureHash");
            // Clone params để loại bỏ các field không cần thiết khi hash
            Map<String, String> fields = new HashMap<>(params);
            fields.remove("vnp_SecureHashType");
            fields.remove("vnp_SecureHash");

            // Tính checksum từ fields
            String signValue = vnpayConfig.hashAllFields(fields);
            if (!signValue.equals(vnpSecureHash)) {
                response.put("RspCode", "97");
                response.put("Message", "Invalid Checksum");
                return response;
            }

            // --- Business validate ---
            String txnRef = params.get("vnp_TxnRef");
            String amount = params.get("vnp_Amount");
            String responseCode = params.get("vnp_ResponseCode");

            boolean checkOrderId = true;     // TODO: check trong DB có txnRef này không
            boolean checkAmount = true;      // TODO: so sánh amount trong DB
            boolean checkOrderStatus = true; // TODO: check trạng thái hiện tại (pending)

            if (!checkOrderId) {
                response.put("RspCode", "01");
                response.put("Message", "Order not Found");
            } else if (!checkAmount) {
                response.put("RspCode", "04");
                response.put("Message", "Invalid Amount");
            } else if (!checkOrderStatus) {
                response.put("RspCode", "02");
                response.put("Message", "Order already confirmed");
            } else {
                Optional<BookingPaymentTransactionEntity>
                        optional = bookingPaymentTransactionService.findByTxnRef(txnRef);
                if ("00".equals(responseCode)) {
                    optional.ifPresent(entity -> {
                        CreateBookingRequestDto createBookingRequestDto =
                                CreateBookingRequestDto
                                        .builder()
                                        .parkingLotId(entity.getParkingLotId())
                                        .timeStartOrder(entity.getTimeStartOrder())
                                        .duration(entity.getDuration())
                                        .price(entity.getPrice())
                                        .userId(entity.getUserId())
                                        .licensePlate(entity.getLicensePlate())
                                        .build();
                        kafkaTemplate.send("deposit-succeeded-topic", createBookingRequestDto);
                        bookingPaymentTransactionService
                                .updateBookingPaymentTransactionStatus(entity, PaymentStatus.SUCCESS);
                        notificationService
                                .sendPushNotification("e6rNOLnWSGiFm6zIpk7_MK:APA91bEalxkppCSKisHG2TmsfrNjnJwqxD2Stv4kC53UMAkSRMHh9oG27Rk-Y8P0uSxr7zKK-F7Vl3NbFDSdsMC8Vn0WPPFlnippENq3lUldMh5RwRM37Ks", "Thanh toán thành công", "Giao dịch #" + txnRef + " đã hoàn tất!");
                    });
                } else {
                    optional.ifPresent(entity
                            -> bookingPaymentTransactionService
                            .updateBookingPaymentTransactionStatus(entity, PaymentStatus.FAILED));
                }
                response.put("RspCode", "00");
                response.put("Message", "Confirm Success");
            }

        } catch (Exception e) {
            response.put("RspCode", "99");
            response.put("Message", "Unknown error");
        }
        return response;
    }

    public BookingPaymentTransactionEntity getPaymentResult(String txnRef) {
        return bookingPaymentTransactionService.findByTxnRef(txnRef).orElse(null);
    }

    public void testSendNotification() {
        notificationService
                .sendPushNotification("e6rNOLnWSGiFm6zIpk7_MK:APA91bEalxkppCSKisHG2TmsfrNjnJwqxD2Stv4kC53UMAkSRMHh9oG27Rk-Y8P0uSxr7zKK-F7Vl3NbFDSdsMC8Vn0WPPFlnippENq3lUldMh5RwRM37Ks", "Thanh toán thành công", "Giao dịch #1234 đã hoàn tất!");
    }
}
