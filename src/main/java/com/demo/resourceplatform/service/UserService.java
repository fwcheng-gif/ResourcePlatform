package com.demo.resourceplatform.service;

import com.demo.resourceplatform.entity.BanLog;
import com.demo.resourceplatform.entity.User;
import com.demo.resourceplatform.mapper.BanLogMapper;
import com.demo.resourceplatform.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final BanLogMapper banLogMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, BanLogMapper banLogMapper) {
        this.userMapper = userMapper;
        this.banLogMapper = banLogMapper;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // ==================== 原有方法 ====================
    public void register(String username, String password) {
        if (userMapper.findByUsername(username) != null) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        userMapper.insert(user);
    }

    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        if (!user.getEnabled()) {
            throw new RuntimeException("账号已被封禁");
        }
        return user;
    }

    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    public List<String> getUserRoles(User user) {
        if (user.getId() == 1) {
            return List.of("ROLE_ADMIN", "ROLE_USER");
        }
        return List.of("ROLE_USER");
    }

    // ==================== 新增封禁功能 ====================
    /**
     * 封禁用户
     * @param userId   被封禁用户ID
     * @param adminId  操作管理员ID
     * @param reason   封禁原因
     */
    public void banUser(Integer userId, Integer adminId, String reason) {
        // 1. 检查用户是否存在
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getEnabled()) {
            throw new RuntimeException("用户已被封禁");
        }

        // 2. 更新用户状态为禁用
        userMapper.updateEnabled(userId, false);

        // 3. 记录封禁日志
        BanLog log = new BanLog();
        log.setUserId(userId);
        log.setAdminId(adminId);      // 注意字段名变化
        log.setReason(reason);
        banLogMapper.insert(log);
    }
}