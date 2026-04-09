package com.demo.resourceplatform.mapper;

import com.demo.resourceplatform.entity.BanLog;
import org.apache.ibatis.annotations.*;

@Mapper
public interface BanLogMapper {

    @Insert("INSERT INTO ban_log(user_id, admin_id, reason, create_time) " +
            "VALUES(#{userId}, #{adminId}, #{reason}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BanLog banLog);
}