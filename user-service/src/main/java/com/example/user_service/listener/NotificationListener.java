package com.example.user_service.listener;

import com.example.user_service.dto.request.PaymentSuccessEventDto;
import com.example.user_service.dto.response.CheckoutSuccessDto;
import com.example.user_service.service.NotificationService;
import com.example.user_service.service.UserDeviceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationListener {
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;
    private final UserDeviceService userDeviceService;

    @KafkaListener(topics = "deposit-succeeded-topic", groupId = "user-service")
    public void handleDepositSucceeded(ConsumerRecord<String, PaymentSuccessEventDto> request) {
        try {
            PaymentSuccessEventDto eventDto =
                    objectMapper.convertValue(request.value(), PaymentSuccessEventDto.class);
            userDeviceService.findByUserId(eventDto.getUserId()).ifPresent(device -> {
                String txnRef = eventDto.getTxnRef();
                notificationService.sendPushNotification(device.getDeviceToken(), "Thanh toán thành công", "Giao dịch #" + txnRef + " đã hoàn tất!");
            });
        } catch (Exception e) {
            log.error("Lỗi Exception không xác định khi xử lý Kafka message cho Deposit", e);
        }
    }

    @KafkaListener(topics = "checkout-succeeded-topic", groupId = "user-service")
    public void handleCheckoutSucceeded(ConsumerRecord<String, CheckoutSuccessDto> request) {
        try {
            CheckoutSuccessDto eventDto =
                    objectMapper.convertValue(request.value(), CheckoutSuccessDto.class);

            userDeviceService.findByUserId(eventDto.getUserId()).ifPresent(device -> {
                String title = "Checkout thành công";
                String message = String.format(
                        "Xe %s đã rời bãi lúc %s, phí %,.0f VND. Cảm ơn quý khách!",
                        eventDto.getLicensePlate(),
                        eventDto.getNow().format(DateTimeFormatter.ofPattern("HH:mm")),
                        eventDto.getFinalFee()
                );

                notificationService.sendPushNotification(
                        device.getDeviceToken(),
                        title,
                        message
                );
            });
        } catch (Exception e) {
            log.error("Lỗi Exception không xác định khi xử lý Kafka message cho Checkout", e);
        }
    }
}