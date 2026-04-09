package com.demo.resourceplatform.mapper;

import com.demo.resourceplatform.entity.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    @Insert("INSERT INTO user(username, password, enabled, create_time) VALUES(#{username}, #{password}, #{enabled}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);
    @Select("SELECT id, username, password, enabled, create_time FROM user WHERE id = #{id}")
    User findById(Integer id);

    @Update("UPDATE user SET enabled = #{enabled} WHERE id = #{id}")
    int updateEnabled(@Param("id") Integer id, @Param("enabled") Boolean enabled);
}