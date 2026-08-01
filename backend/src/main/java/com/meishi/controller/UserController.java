package com.meishi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.meishi.common.Result;
import com.meishi.entity.User;
import com.meishi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /** 管理员分页查询用户列表 */
    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword) {
        Page<User> result = userService.getUserPage(page, size, keyword);
        return Result.success(result);
    }
}
