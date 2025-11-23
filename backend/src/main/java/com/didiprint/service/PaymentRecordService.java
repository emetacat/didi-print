package com.didiprint.service;

import com.didiprint.entity.PaymentRecord;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentRecordService {

    PaymentRecord createRecord(Long orderId, String provider, BigDecimal amount, String providerRef);

    PaymentRecord markStatus(Long recordId, String status, String payload);

    List<PaymentRecord> findByOrderId(Long orderId);
}
