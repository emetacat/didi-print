package com.didiprint.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.didiprint.entity.PaymentRecord;
import com.didiprint.mapper.PaymentRecordMapper;
import com.didiprint.service.PaymentRecordService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentRecordServiceImpl implements PaymentRecordService {

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Override
    public PaymentRecord createRecord(Long orderId, String provider, BigDecimal amount, String providerRef) {
        PaymentRecord record = new PaymentRecord();
        record.setOrderId(orderId);
        record.setProvider(provider);
        record.setProviderRef(providerRef);
        record.setAmount(amount);
        record.setStatus("CREATED");
        LocalDateTime now = LocalDateTime.now();
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        paymentRecordMapper.insert(record);
        return record;
    }

    @Override
    public PaymentRecord markStatus(Long recordId, String status, String payload) {
        PaymentRecord record = paymentRecordMapper.selectById(recordId);
        if (record == null) {
            return null;
        }
        record.setStatus(status);
        record.setPayload(payload);
        record.setUpdatedAt(LocalDateTime.now());
        paymentRecordMapper.updateById(record);
        return record;
    }

    @Override
    public List<PaymentRecord> findByOrderId(Long orderId) {
        QueryWrapper<PaymentRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("order_id", orderId).orderByDesc("created_at");
        return paymentRecordMapper.selectList(wrapper);
    }
}
