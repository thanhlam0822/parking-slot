package com.example.parking_lot_service.dto.response.parking_lot;

import java.math.BigDecimal;

public interface RevenueByMonthProjection {
    String getLabel();
    BigDecimal getRevenue();
}
