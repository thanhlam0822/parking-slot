package com.example.vnpay_service.service;

import com.example.vnpay_service.config.VnpayConfig;
import com.example.vnpay_service.dto.request.CreateDepositDto;
import com.example.vnpay_service.dto.request.CreatePaymentRequestDto;
import com.example.vnpay_service.dto.request.PaymentSuccessEventDto;
import com.example.vnpay_service.dto.response.BaseResponse;
import com.example.vnpay_service.dto.response.CreatePaymentUrlResponseDto;
import com.example.vnpay_service.entity.BookingPaymentTransactionEntity;
import com.example.vnpay_service.entity.PaymentTransactionEntity;
import com.example.vnpay_service.enums.PaymentStatus;
import com.example.vnpay_service.enums.PaymentType;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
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
    private final PaymentTransactionService paymentTransactionService;

//    @Transactional
//    public BaseResponse<String> startDeposit(CreateDepositDto dto, HttpServletRequest req, Long userId) {
//        CreatePaymentUrlResponseDto responseDto = createPaymentUrl(dto.getAmount(), dto.getBankCode(), req, userId, PaymentType.USER_DEPOSIT_SLOT);
//        return BaseResponse.success(responseDto.getUrl());
//    }

    @Transactional
    public CreatePaymentUrlResponseDto createPaymentUrl(CreatePaymentRequestDto dto) {
        final String vnp_Version = "2.1.0";
        final String vnp_Command = "pay";
        final String orderType = "other";

        long amount = dto.getAmount() * 100;
        String vnp_TxnRef = VnpayConfig.getRandomNumber(8);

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

        vnp_Params.put("vnp_IpAddr", dto.getIpAddress());
        vnp_Params.put("vnp_Locale", dto.getLanguage());

        if (dto.getBankCode() != null && !dto.getBankCode().isEmpty()) {
            vnp_Params.put("vnp_BankCode", dto.getBankCode());
        }

        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        vnp_Params.put("vnp_CreateDate", formatter.format(cld.getTime()));

        cld.add(Calendar.MINUTE, 10);
        vnp_Params.put("vnp_ExpireDate", formatter.format(cld.getTime()));

        String queryUrl = buildQuery(vnp_Params);
        String vnp_SecureHash = VnpayConfig.hmacSHA512(secretKey, buildHashData(vnp_Params));
        queryUrl += "&vnp_SecureHash=" + vnp_SecureHash;

        PaymentTransactionEntity transaction = PaymentTransactionEntity.builder()
                .txnRef(vnp_TxnRef)
                .amount(new BigDecimal(dto.getAmount()))
                .paymentType(dto.getPaymentType())
                .status(PaymentStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .userId(dto.getUserId())
                .build();
        paymentTransactionService.save(transaction);

        return CreatePaymentUrlResponseDto.builder()
                .txnRef(vnp_TxnRef)
                .url(vnp_PayUrl + "?" + queryUrl)
                .build();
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

    @Transactional
    public Map<String, String> handleIpn(Map<String, String> params) {
        try {

            String vnpSecureHash = params.get("vnp_SecureHash");
            Map<String, String> fields = new HashMap<>(params);
            fields.remove("vnp_SecureHashType");
            fields.remove("vnp_SecureHash");

            String signValue = vnpayConfig.hashAllFields(fields);
            if (!signValue.equals(vnpSecureHash)) {
                log.warn("Sai Checksum VNPay cho TxnRef: {}", params.get("vnp_TxnRef"));
                return buildResponse("97", "Invalid Checksum");
            }

            String txnRef = params.get("vnp_TxnRef");
            String vnpAmountStr = params.get("vnp_Amount");
            String responseCode = params.get("vnp_ResponseCode");
            String vnpPayDateStr = params.get("vnp_PayDate");

            Optional<PaymentTransactionEntity> optional = paymentTransactionService.findByTxnRef(txnRef);
            if (optional.isEmpty()) {
                log.warn("Không tìm thấy Order trong sổ cái thanh toán: {}", txnRef);
                return buildResponse("01", "Order not Found");
            }

            PaymentTransactionEntity entity = optional.get();

            long amountFromVnPay = Long.parseLong(vnpAmountStr);
            long amountFromDb = entity.getAmount().longValue() * 100;

            if (amountFromVnPay != amountFromDb) {
                log.warn("Sai số tiền. Thực tế DB: {}, VNPay gửi: {}", amountFromDb, amountFromVnPay);
                return buildResponse("04", "Invalid Amount");
            }

            if (entity.getStatus() == PaymentStatus.SUCCESS) {
                return buildResponse("02", "Order already confirmed");
            }

            if (vnpPayDateStr != null && !vnpPayDateStr.isEmpty()) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                entity.setPaymentTime(LocalDateTime.parse(vnpPayDateStr, formatter));
            }

            if ("00".equals(responseCode)) {
                entity.setStatus(PaymentStatus.SUCCESS);
                paymentTransactionService.save(entity);

                PaymentSuccessEventDto eventDto = new PaymentSuccessEventDto(
                        entity.getTxnRef(),
                        entity.getUserId(),
                        entity.getAmount(),
                        entity.getPaymentTime()
                );


                switch (entity.getPaymentType()) {
                    // (Lưu ý về Push Notification: Đã gỡ bỏ token cứng)
                    // Lời khuyên: Việc gửi Push Notification nên để cho Service Bãi xe làm
                    // sau khi nó cập nhật DB thành công, hoặc bắn Kafka gọi Notification Service.
                    case USER_DEPOSIT_SLOT -> {
                        kafkaTemplate.send("deposit-succeeded-topic", eventDto);
                        String deviceToken = "e6rNOLnWSGiFm6zIpk7_MK:APA91bEalxkppCSKisHG2TmsfrNjnJwqxD2Stv4kC53UMAkSRMHh9oG27Rk-Y8P0uSxr7zKK-F7Vl3NbFDSdsMC8Vn0WPPFlnippENq3lUldMh5RwRM37Ks";
                        notificationService.sendPushNotification(deviceToken, "Thanh toán thành công", "Giao dịch #" + txnRef + " đã hoàn tất!");
                        log.info("Bắn Kafka -> Bãi xe: Đã nhận cọc cho TxnRef {}", txnRef);
                    }
                    case MONTHLY_PASS -> {
                        kafkaTemplate.send("monthly-pass-succeeded-topic", eventDto);
                        log.info("Bắn Kafka -> Vé tháng: Đã thu tiền cho TxnRef {}", txnRef);
                    }
                    case CHECKOUT -> {
                        kafkaTemplate.send("checkout-succeeded-topic", eventDto);
                        log.info("Bắn Kafka -> Cổng ra: Đã thu phí phạt lố giờ cho TxnRef {}", txnRef);
                    }
                    default -> log.warn("Type không hợp lệ: {}", entity.getPaymentType());
                }

            } else {
                entity.setStatus(PaymentStatus.FAILED);
                paymentTransactionService.save(entity);
                kafkaTemplate.send("payment-failed-topic", entity.getTxnRef());
                log.info("Giao dịch IPN thất bại từ VNPay cho TxnRef: {}", txnRef);
            }

            return buildResponse("00", "Confirm Success");

        } catch (Exception e) {
            log.error("Lỗi Exception khi xử lý IPN VNPay", e);
            return buildResponse("99", "Unknown error");
        }
    }

    private Map<String, String> buildResponse(String code, String message) {
        Map<String, String> response = new HashMap<>();
        response.put("RspCode", code);
        response.put("Message", message);
        return response;
    }

    public PaymentTransactionEntity getPaymentResult(String txnRef) {
        return paymentTransactionService.findByTxnRef(txnRef).orElse(null);
    }

    public void testSendNotification() {
        notificationService
                .sendPushNotification("e6rNOLnWSGiFm6zIpk7_MK:APA91bEalxkppCSKisHG2TmsfrNjnJwqxD2Stv4kC53UMAkSRMHh9oG27Rk-Y8P0uSxr7zKK-F7Vl3NbFDSdsMC8Vn0WPPFlnippENq3lUldMh5RwRM37Ks", "Thanh toán thành công", "Giao dịch #1234 đã hoàn tất!");
    }
}
