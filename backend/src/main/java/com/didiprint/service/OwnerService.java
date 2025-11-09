package com.didiprint.service;

import com.didiprint.entity.Owner;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface OwnerService {
    Owner create(Owner owner);
    Owner update(Long id, Owner owner);
    Owner findById(Long id);
    Owner findByPhone(String phone);
    Page<Owner> page(int page, int size, String keyword, String status);
    boolean deleteById(Long id);
    Owner updateStatus(Long id, String status);
}
