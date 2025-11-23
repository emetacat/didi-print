package com.didiprint.service;

import com.didiprint.entity.User;

public interface UserService {
    User create(User user);
    User findById(Long id);
    User updateContactAndAddress(Long id, String nickname, String phone, String addressLine);
    User findByPhone(String phone);
}
