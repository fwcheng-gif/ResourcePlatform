package com.demo.resourceplatform.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Resource {
    private Integer id;
    private String title;
    private String description;
    private String filePath;
    private Integer uploaderId;
    private Integer downloadCount;
    private String status;
    private LocalDateTime createTime;
}