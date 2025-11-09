package com.didiprint.service;

import com.didiprint.entity.Dormitory;
import com.didiprint.entity.User;

public interface UserService {
    User create(User user);
    User findById(Long id);
    User updateContactAndDormitory(Long id, String nickname, String phone, Dormitory dormitory);
    User findByPhone(String phone);
}
