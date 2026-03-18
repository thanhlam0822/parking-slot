package com.example.vnpay_service.rest;

import com.example.vnpay_service.dto.request.CreatePaymentRequestDto;
import com.example.vnpay_service.dto.response.CreatePaymentUrlResponseDto;
import com.example.vnpay_service.entity.BookingPaymentTransactionEntity;
import com.example.vnpay_service.entity.PaymentTransactionEntity;
import com.example.vnpay_service.service.VnpayService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/vnpay")
@RequiredArgsConstructor
public class VnpayController {

    private final VnpayService vnpayService;

    @GetMapping("/IPN")
    public ResponseEntity<Map<String, String>> handleIpn(@RequestParam Map<String, String> params) {
        Map<String, String> response = vnpayService.handleIpn(params);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/create-payment-url")
    public CreatePaymentUrlResponseDto createUrl(@RequestBody CreatePaymentRequestDto dto) {
        return vnpayService.createPaymentUrl(dto);
    }

    @GetMapping("/payment-result")
    public void handlePaymentResult(
            @RequestParam Map<String, String> params,
            HttpServletResponse response
    ) throws IOException {

        String txnRef = params.get("vnp_TxnRef");

        String intentUrl = "intent://payment-result?txnRef=" + txnRef
                + "#Intent;scheme=parkinglot;package=com.example.parkinglot;end;";

        String html = "<html>"
                + "<head><meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"></head>"
                + "<body style='display:flex; flex-direction:column; align-items:center; justify-content:center; height:100vh; font-family:sans-serif; text-align:center; background-color:#f8f9fa;'>"
                + "<h2 style='color:#28a745;'>Thanh toán hoàn tất!</h2>"
                + "<p style='color:#6c757d;'>Đang đưa bạn trở lại ứng dụng...</p>"
                + "<a href='" + intentUrl + "' style='margin-top:20px; padding:12px 24px; background:#007bff; color:white; text-decoration:none; border-radius:8px; font-weight:bold;'>Bấm vào đây nếu ứng dụng không tự mở</a>"
                + "<script>setTimeout(function() { window.location.href = '" + intentUrl + "'; }, 1000);</script>"
                + "</body></html>";

        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(html);
    }

    @GetMapping("/get-payment-result")
    public ResponseEntity<PaymentTransactionEntity> getPaymentResult(@RequestParam String txnRef) {
        return ResponseEntity.ok(vnpayService.getPaymentResult(txnRef));
    }

    @GetMapping("/test-send-notification")
    public void testSendNotification() {
        vnpayService.testSendNotification();
    }
}
