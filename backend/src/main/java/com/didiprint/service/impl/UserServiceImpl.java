package com.didiprint.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.didiprint.entity.Dormitory;
import com.didiprint.entity.User;
import com.didiprint.mapper.UserMapper;
import com.didiprint.service.UserService;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User create(User user) {
        LocalDateTime now = LocalDateTime.now();
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(now);
        }
        user.setUpdatedAt(now);
        userMapper.insert(user);
        return user;
    }

    @Override
    public User findById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User updateContactAndDormitory(Long id, String nickname, String phone, Dormitory dormitory) {
        if (id == null) {
            return null;
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            return null;
        }
        if (nickname != null && !nickname.isBlank()) {
            user.setNickname(nickname.trim());
        }
        if (phone != null && !phone.isBlank()) {
            user.setPhone(phone.trim());
        }
        if (dormitory != null) {
            user.setDormitoryId(dormitory.getId());
            user.setDormitoryRoom(dormitory.getRoomNumber());
        }
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return user;
    }

    @Override
    public User findByPhone(String phone) {
        if (phone == null) {
            return null;
        }
        String trimmed = phone.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("phone", trimmed).last("LIMIT 1");
        return userMapper.selectOne(wrapper);
    }
}
