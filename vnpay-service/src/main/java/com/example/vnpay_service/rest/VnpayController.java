package com.example.vnpay_service.rest;

import com.example.vnpay_service.dto.request.CreateDepositDto;
import com.example.vnpay_service.dto.request.CreatePaymentRequestDto;
import com.example.vnpay_service.dto.response.BaseResponse;
import com.example.vnpay_service.dto.response.CreatePaymentUrlResponseDto;
import com.example.vnpay_service.dto.response.PaymentUrlResponse;
import com.example.vnpay_service.entity.BookingPaymentTransactionEntity;
import com.example.vnpay_service.security.CustomUserDetails;
import com.example.vnpay_service.service.VnpayService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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


//    @PostMapping("/start-deposit")
//    public ResponseEntity<BaseResponse<String>> startDeposit(@RequestBody CreateDepositDto dto,
//                                                             @AuthenticationPrincipal CustomUserDetails currentUser,
//                                                             HttpServletRequest httpServletRequest) {
//        try {
//            return ResponseEntity.ok(vnpayService.startDeposit(dto, httpServletRequest, currentUser.getUserId()));
//        } catch (Exception exception) {
//            return ResponseEntity.ok(BaseResponse.error("01", exception.getMessage()));
//        }
//    }

    @PostMapping("/create-payment-url")
    public CreatePaymentUrlResponseDto createUrl(@RequestBody CreatePaymentRequestDto dto) {
        return vnpayService.createPaymentUrl(dto);
    }

    @GetMapping("/payment-result")
    public String handlePaymentResult(
            @RequestParam Map<String, String> params,
            HttpServletResponse response
    ) throws IOException {
        String txnRef = params.get("vnp_TxnRef");

        String deeplink = "parkinglot://payment-result"
                + "?txnRef=" + txnRef;

        String html = "<html><body>"
                + "<script>window.location.href='" + deeplink + "';</script>"
                + "<p>Redirecting to app...</p>"
                + "</body></html>";

        response.setContentType("text/html");
        response.getWriter().write(html);
        return null;
    }

    @GetMapping("/get-payment-result")
    public ResponseEntity<BookingPaymentTransactionEntity> getPaymentResult(@RequestParam String txnRef) {
        return ResponseEntity.ok(vnpayService.getPaymentResult(txnRef));
    }

    @GetMapping("/test-send-notification")
    public void testSendNotification() {
        vnpayService.testSendNotification();
    }
}
