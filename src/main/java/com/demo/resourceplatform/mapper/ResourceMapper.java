package com.demo.resourceplatform.mapper;

import com.demo.resourceplatform.entity.Resource;
import org.apache.ibatis.annotations.*;

import java.util.List;   // ← 必须添加

@Mapper
public interface ResourceMapper {

    @Insert("INSERT INTO resource(title, description, file_path, uploader_id, download_count, status, create_time) " +
            "VALUES(#{title}, #{description}, #{filePath}, #{uploaderId}, #{downloadCount}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Resource resource);

    @Select("SELECT id, title, description, file_path, uploader_id, download_count, status, create_time " +
            "FROM resource WHERE id = #{id}")
    Resource findById(Integer id);

    @Select("SELECT id, title, description, file_path, uploader_id, download_count, status, create_time " +
            "FROM resource " +
            "WHERE (title LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%')) " +
            "AND status = 'ACTIVE' " +
            "ORDER BY create_time DESC " +
            "LIMIT #{offset}, #{size}")
    List<Resource> searchByKeyword(@Param("keyword") String keyword,
                                   @Param("offset") int offset,
                                   @Param("size") int size);

    @Select("SELECT COUNT(*) FROM resource " +
            "WHERE (title LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%')) " +
            "AND status = 'ACTIVE'")
    int countByKeyword(@Param("keyword") String keyword);
}