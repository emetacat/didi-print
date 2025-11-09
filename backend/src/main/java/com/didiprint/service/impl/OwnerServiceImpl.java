package com.didiprint.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.didiprint.entity.Dormitory;
import com.didiprint.entity.Owner;
import com.didiprint.mapper.OwnerMapper;
import com.didiprint.model.DormitorySelection;
import com.didiprint.service.DormitoryService;
import com.didiprint.service.OwnerService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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

    @Autowired
    private DormitoryService dormitoryService;

    @Override
    public Owner create(Owner owner) {
        LocalDateTime now = LocalDateTime.now();
        normalize(owner);
        applyDormitory(owner);
        owner.setCreatedAt(now);
        owner.setUpdatedAt(now);
        owner.setStatus(resolveStatus(owner.getStatus(), STATUS_APPROVED));
        ownerMapper.insert(owner);
        return decorateOwner(owner);
    }

    @Override
    public Owner update(Long id, Owner owner) {
        Owner existing = ownerMapper.selectById(id);
        if (existing == null) {
            return null;
        }
        owner.setId(id);
        normalize(owner);
        applyDormitory(owner);
        owner.setStatus(resolveStatus(owner.getStatus(), existing.getStatus()));
        owner.setCreatedAt(existing.getCreatedAt());
        owner.setUpdatedAt(LocalDateTime.now());
        ownerMapper.updateById(owner);
        Owner updated = ownerMapper.selectById(id);
        return decorateOwner(updated);
    }

    @Override
    public Owner findById(Long id) {
        Owner owner = ownerMapper.selectById(id);
        return decorateOwner(owner);
    }

    @Override
    public Owner findByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        QueryWrapper<Owner> wrapper = new QueryWrapper<>();
        wrapper.eq("phone", phone.trim());
        Owner owner = ownerMapper.selectOne(wrapper);
        return decorateOwner(owner);
    }

    @Override
    public Page<Owner> page(int page, int size, String keyword, String status) {
        Page<Owner> p = new Page<>(page, size);
        QueryWrapper<Owner> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.like("name", keyword)
                    .or()
                    .like("phone", keyword)
                    .or()
                    .like("dormitory_room", keyword);
        }
        String normalizedStatus = resolveStatus(status, null);
        if (normalizedStatus != null) {
            qw.eq("status", normalizedStatus);
        }
        Page<Owner> result = ownerMapper.selectPage(p, qw);
        List<Owner> records = result.getRecords();
        if (records != null) {
            records.replaceAll(this::decorateOwner);
        }
        return result;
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
        return decorateOwner(ownerMapper.selectById(id));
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
        if (owner.getContact() != null) {
            owner.setContact(owner.getContact().trim().toUpperCase());
        }
    }

    private void applyDormitory(Owner owner) {
        if (owner == null) {
            return;
        }
        DormitorySelection selection = owner.getDormitorySelection();
        if (selection != null) {
            DormitorySelection normalized = selection.normalized();
            Dormitory dormitory = dormitoryService.findOrCreate(
                    normalized.getArea(),
                    normalized.getSection(),
                    normalized.getBuilding(),
                    normalized.getRoomNumber());
            if (dormitory != null) {
                owner.setDormitoryId(dormitory.getId());
                owner.setDormitoryRoom(dormitory.getRoomNumber());
                owner.setDormitorySelection(new DormitorySelection(
                        dormitory.getArea(),
                        dormitory.getSection(),
                        dormitory.getBuilding(),
                        dormitory.getRoomNumber()));
                return;
            }
        }

        if (owner.getDormitoryId() != null) {
            Dormitory dormitory = dormitoryService.findById(owner.getDormitoryId());
            if (dormitory != null) {
                owner.setDormitoryRoom(dormitory.getRoomNumber());
                owner.setDormitorySelection(new DormitorySelection(
                        dormitory.getArea(),
                        dormitory.getSection(),
                        dormitory.getBuilding(),
                        dormitory.getRoomNumber()));
            }
        }
    }

    private Owner decorateOwner(Owner owner) {
        if (owner == null) {
            return null;
        }
        if (owner.getDormitorySelection() != null) {
            return owner;
        }
        if (owner.getDormitoryId() != null) {
            Dormitory dormitory = dormitoryService.findById(owner.getDormitoryId());
            if (dormitory != null) {
                owner.setDormitorySelection(new DormitorySelection(
                        dormitory.getArea(),
                        dormitory.getSection(),
                        dormitory.getBuilding(),
                        dormitory.getRoomNumber()));
                owner.setDormitoryRoom(dormitory.getRoomNumber());
            }
        }
        return owner;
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
