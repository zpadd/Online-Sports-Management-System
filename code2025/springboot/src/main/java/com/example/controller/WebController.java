package com.example.controller;

import com.example.common.Result;
import com.example.entity.Admin;
import com.example.entity.User;
import com.example.service.AdminService;
import com.example.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebController {

    @Resource
    AdminService adminService;
    @Resource
    UserService userService;
    //表示这是一个get请求的接口
    @GetMapping("/")    //接口的路径
    public Result hello() {
        return Result.success("hello"); //接口返回值
    }
    @PostMapping("/loginAdmin")
    public  Result login(@RequestBody Admin admin){
        Admin dbAdmin= adminService.login(admin);
        return Result.success(dbAdmin);
    }
    @PostMapping("/loginUser")
    public  Result login(@RequestBody User user){
        User dbUser= userService.login(user);
        return Result.success(dbUser);
    }


}
