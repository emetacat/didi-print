package com.didiprint.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.didiprint.entity.Admin;
import com.didiprint.mapper.AdminMapper;
import com.didiprint.service.AdminService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;

    public AdminServiceImpl(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    @Override
    public Admin findByUsername(String username) {
        if (!StringUtils.hasText(username)) {
            return null;
        }
        return adminMapper.selectOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, username.trim()));
    }

    @Override
    public Admin findById(Long id) {
        if (id == null) {
            return null;
        }
        return adminMapper.selectById(id);
    }

    @Override
    public boolean matchesPassword(Admin admin, String rawPassword) {
        if (admin == null) {
            return false;
        }
        String stored = admin.getPassword();
        if (stored == null) {
            return false;
        }
        return stored.equals(rawPassword);
    }
}

