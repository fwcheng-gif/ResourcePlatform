package com.demo.resourceplatform.service;

import com.demo.resourceplatform.entity.Resource;
import com.demo.resourceplatform.mapper.ResourceMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ResourceService {

    private final ResourceMapper resourceMapper;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public ResourceService(ResourceMapper resourceMapper) {
        this.resourceMapper = resourceMapper;
    }

    // ==================== 上传功能（已实现） ====================
    public Resource uploadResource(MultipartFile file, String title, String description, Integer uploaderId) throws IOException {
        // 1. 生成唯一存储文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String storedFileName = UUID.randomUUID() + extension;

        // 2. 确保上传目录存在
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 3. 保存文件到磁盘
        Path filePath = uploadPath.resolve(storedFileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // 4. 插入数据库记录
        Resource resource = new Resource();
        resource.setTitle(title);
        resource.setDescription(description);
        resource.setFilePath(filePath.toString());
        resource.setUploaderId(uploaderId);
        resource.setDownloadCount(0);
        resource.setStatus("ACTIVE");

        resourceMapper.insert(resource);
        return resource;
    }

    // ==================== 以下是新增的搜索功能 ====================
    /**
     * 搜索资源（分页、模糊查询）
     * @param keyword 搜索关键词（匹配标题或描述）
     * @param page    页码（从1开始）
     * @param size    每页条数
     * @return 包含分页数据和总记录数的 Map
     */
    public Map<String, Object> searchResources(String keyword, int page, int size) {
        // 计算偏移量
        int offset = (page - 1) * size;

        // 查询当前页数据
        List<Resource> list = resourceMapper.searchByKeyword(keyword, offset, size);

        // 查询总记录数
        int total = resourceMapper.countByKeyword(keyword);

        // 封装返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("totalPages", (int) Math.ceil((double) total / size));
        return result;
    }
}