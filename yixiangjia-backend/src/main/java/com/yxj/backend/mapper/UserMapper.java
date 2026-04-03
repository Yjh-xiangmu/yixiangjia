package com.yxj.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yxj.backend.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}