package com.demo.resourceplatform.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BanLog {
    private Integer id;
    private Integer userId;      // 被封禁用户ID，对应 user_id
    private Integer adminId;     // 操作管理员ID，对应 admin_id
    private String reason;
    private LocalDateTime createTime;
}