package com.demo.resourceplatform.controller;

import com.demo.resourceplatform.entity.Resource;
import com.demo.resourceplatform.entity.User;
import com.demo.resourceplatform.service.ResourceService;
import com.demo.resourceplatform.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService resourceService;
    private final UserService userService;

    public ResourceController(ResourceService resourceService, UserService userService) {
        this.resourceService = resourceService;
        this.userService = userService;
    }

    // ==================== 上传接口（已实现） ====================
    @PostMapping("/upload")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> uploadResource(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            Authentication authentication) {

        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username);
            Integer uploaderId = user.getId().intValue();  // 假设 User.id 为 Long

            Resource resource = resourceService.uploadResource(file, title, description, uploaderId);

            Map<String, Object> response = new HashMap<>();
            response.put("id", resource.getId());
            response.put("title", resource.getTitle());
            response.put("filePath", resource.getFilePath());
            response.put("createTime", resource.getCreateTime());
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("文件保存失败: " + e.getMessage());
        }
    }

    // ==================== 以下是新增的搜索接口 ====================
    /**
     * 搜索资源
     * @param keyword 关键词（必填）
     * @param page    页码，默认1
     * @param size    每页条数，默认10，最大100
     * @return 分页结果
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> searchResources(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 参数校验
        if (page < 1) page = 1;
        if (size < 1 || size > 100) size = 10;

        Map<String, Object> result = resourceService.searchResources(keyword, page, size);
        return ResponseEntity.ok(result);
    }
}
