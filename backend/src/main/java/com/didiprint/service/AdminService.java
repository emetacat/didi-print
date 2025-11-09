package com.didiprint.service;

import com.didiprint.entity.Admin;

public interface AdminService {
    Admin findByUsername(String username);

    Admin findById(Long id);

    boolean matchesPassword(Admin admin, String rawPassword);
}

