package com.delicious.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.delicious.dto.LoginDTO;
import com.delicious.dto.RegisterDTO;
import com.delicious.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {

    /** 注册, 返回用户信息 */
    User register(RegisterDTO dto);

    /** 登录, 返回 {token, user} */
    Map<String, Object> login(LoginDTO dto);

    /** 分页查询用户列表(管理员) */
    Page<User> getUserPage(Integer page, Integer size, String keyword);

    /** 根据用户名查询 */
    User getByUsername(String username);
}
