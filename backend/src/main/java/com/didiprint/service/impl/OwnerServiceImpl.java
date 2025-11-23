package com.didiprint.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.didiprint.entity.Owner;
import com.didiprint.mapper.OwnerMapper;
import com.didiprint.service.OwnerService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OwnerServiceImpl implements OwnerService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";

    @Autowired
    private OwnerMapper ownerMapper;

    @Override
    public Owner create(Owner owner) {
        LocalDateTime now = LocalDateTime.now();
        normalize(owner);
        owner.setCreatedAt(now);
        owner.setUpdatedAt(now);
        owner.setStatus(resolveStatus(owner.getStatus(), STATUS_APPROVED));
        ownerMapper.insert(owner);
        return ownerMapper.selectById(owner.getId());
    }

    @Override
    public Owner update(Long id, Owner owner) {
        Owner existing = ownerMapper.selectById(id);
        if (existing == null) {
            return null;
        }
        owner.setId(id);
        normalize(owner);
        owner.setStatus(resolveStatus(owner.getStatus(), existing.getStatus()));
        owner.setCreatedAt(existing.getCreatedAt());
        owner.setUpdatedAt(LocalDateTime.now());
        ownerMapper.updateById(owner);
        return ownerMapper.selectById(id);
    }

    @Override
    public Owner findById(Long id) {
        return ownerMapper.selectById(id);
    }

    @Override
    public Owner findByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        QueryWrapper<Owner> wrapper = new QueryWrapper<>();
        wrapper.eq("phone", phone.trim());
        return ownerMapper.selectOne(wrapper);
    }

    @Override
    public Page<Owner> page(int page, int size, String keyword, String status) {
        Page<Owner> p = new Page<>(page, size);
        QueryWrapper<Owner> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.trim();
            qw.and(w -> w.like("name", kw)
                    .or()
                    .like("phone", kw)
                    .or()
                    .like("address_line", kw));
        }
        String normalizedStatus = resolveStatus(status, null);
        if (normalizedStatus != null) {
            qw.eq("status", normalizedStatus);
        }
        return ownerMapper.selectPage(p, qw);
    }

    @Override
    public boolean deleteById(Long id) {
        return ownerMapper.deleteById(id) > 0;
    }

    @Override
    public Owner updateStatus(Long id, String status) {
        Owner owner = ownerMapper.selectById(id);
        if (owner == null) {
            return null;
        }
        String normalized = resolveStatus(status, owner.getStatus());
        owner.setStatus(normalized);
        owner.setUpdatedAt(LocalDateTime.now());
        ownerMapper.updateById(owner);
        return ownerMapper.selectById(id);
    }

    private void normalize(Owner owner) {
        if (owner == null) {
            return;
        }
        if (owner.getSupportDelivery() == null) {
            owner.setSupportDelivery(Boolean.FALSE);
        }
        if (owner.getDeliveryFee() == null) {
            owner.setDeliveryFee(BigDecimal.ZERO);
        }
        if (owner.getDeliveryThreshold() == null) {
            owner.setDeliveryThreshold(BigDecimal.ZERO);
        }
        if (owner.getServiceRadiusKm() == null) {
            owner.setServiceRadiusKm(BigDecimal.ZERO);
        }
        if (owner.getContact() != null) {
            owner.setContact(owner.getContact().trim().toUpperCase(Locale.ROOT));
        }
        if (owner.getAddressLine() != null) {
            owner.setAddressLine(owner.getAddressLine().trim());
        }
    }

    private String resolveStatus(String status, String fallback) {
        if (status == null || status.isBlank()) {
            return fallback;
        }
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case STATUS_PENDING, STATUS_APPROVED, STATUS_REJECTED -> normalized;
            default -> fallback;
        };
    }
}
