package com.demo.resourceplatform.controller;

import com.demo.resourceplatform.entity.User;
import com.demo.resourceplatform.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/{userId}/ban")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> banUser(
            @PathVariable Integer userId,
            @RequestParam(required = false, defaultValue = "违规操作") String reason,
            Authentication authentication) {

        try {
            // 获取当前操作管理员信息
            String operatorName = authentication.getName();
            User operator = userService.findByUsername(operatorName);
            Integer adminId = operator.getId().intValue();   // 管理员ID

            userService.banUser(userId, adminId, reason);
            return ResponseEntity.ok("用户 " + userId + " 已被封禁");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}