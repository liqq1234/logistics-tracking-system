package com.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.entity.Courier;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CourierMapper extends BaseMapper<Courier> {

    @Select("SELECT * FROM courier WHERE username = #{username} LIMIT 1")
    Courier selectByUsername(String username);
}
