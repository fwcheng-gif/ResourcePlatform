package com.demo.resourceplatform.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private Boolean enabled;
    private List<String> roles;      // 暂时用不上，但为将来留好
    private LocalDateTime createTime;
}