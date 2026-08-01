package com.meishi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meishi.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
