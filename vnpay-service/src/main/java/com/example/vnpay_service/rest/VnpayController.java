package com.example.vnpay_service.rest;

import com.example.vnpay_service.dto.request.CreateDepositDto;
import com.example.vnpay_service.dto.response.BaseResponse;
import com.example.vnpay_service.security.CustomUserDetails;
import com.example.vnpay_service.service.VnpayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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


    @PostMapping("/start-deposit")
    public ResponseEntity<BaseResponse<String>> startDeposit(@RequestBody CreateDepositDto dto,
                                                             @AuthenticationPrincipal CustomUserDetails currentUser,
                                                             HttpServletRequest httpServletRequest) {
        try {
            return ResponseEntity.ok(vnpayService.startDeposit(dto, httpServletRequest, currentUser.getUserId()));
        } catch (Exception exception) {
            return ResponseEntity.ok(BaseResponse.error("01", exception.getMessage()));
        }
    }
}
