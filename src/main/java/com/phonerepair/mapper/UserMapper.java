package com.phonerepair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.phonerepair.pojo.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 继承BaseMapper就拥有了基本的CRUD方法
    // 如需自定义方法可以在这里添加
}