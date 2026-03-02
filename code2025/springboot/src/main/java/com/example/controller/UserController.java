package com.example.controller;

import cn.hutool.core.stream.StreamUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.server.HttpServerBase;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.example.common.Result;
import com.example.entity.Admin;
import com.example.entity.User;
import com.example.service.AdminService;
import com.example.service.UserService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.security.SecureRandom;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    UserService userService;

    @PostMapping("/register")
    public Result register(@RequestBody Map<String, Object> request) {
        String username = (String) request.get("username");
        String password = (String) request.get("userpassword");

        // 生成 6 - 10 位数的随机账号
        String randomAccount = generateRandomAccount();

        // 检查账号唯一性
        User existingUser = userService.selectID(randomAccount);
        Map<String, String> accountMap = new HashMap<>();
        while (existingUser != null && randomAccount.equals(existingUser.getUserId())) {
            randomAccount = generateRandomAccount();
            existingUser = userService.selectID(randomAccount);
        }
        char[] accountChars = randomAccount.toCharArray();
        for (int i = 0; i < accountChars.length; i++) {
            accountMap.put(String.valueOf(i), String.valueOf(accountChars[i]));
        }
        // 保存账号
        userService.putID(randomAccount,username,password);

        return Result.success(accountMap);
    }

    private String generateRandomAccount() {
        java.util.Random random = new java.util.Random();
        // 随机选择 6 到 10 之间的长度
        int length = random.nextInt(3) + 6;
        StringBuilder account = new StringBuilder();
        for (int i = 0; i < length; i++) {
            // 生成 0 - 9 之间的随机数字
            int digit = random.nextInt(10);
            account.append(digit);
        }
        return account.toString();
    }

    @PostMapping("/loginUpdate")
    public Result loginUpdate(@RequestBody User user) {
        int affectRows = userService.loginUpdate(user);
        if (affectRows > 0) {
            return Result.success("更新状态成功");
        } else {
            return Result.success();
        }
    }
    @PostMapping("/logoutUpdate")
    public Result logoutUpdate(@RequestBody User user) {
        int affectRows = userService.logoutUpdate(user);
        if (affectRows > 0) {
            return Result.success("更新状态成功");
        } else {
            return Result.success();
        }
    }
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             User user){
        PageInfo<User> pageInfo=userService.selectPage(pageNum,pageSize,user);
        return  Result.success(pageInfo);
    }
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable String id){
        //@PathVariable 接受前端传来的路径参数
        userService.deleteById(id);
        return  Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<User> list){   //@RequestBody 接收前端传来的json数组
        userService.deleteBatch(list);
        return  Result.success();
    }

    @PostMapping("/updateProfile")
    public Result updateProfile(@RequestBody User user){
        userService.updateProfile(user);
        return Result.success();
    }
    @PostMapping("/updateName")
    public Result updateName(@RequestBody User user){
        userService.updateName(user);
        return Result.success();
    }
    @PutMapping ("/update")
    public Result update(@RequestBody User user){
        //@RequestBody 接受前端传来的json参数
        userService.update(user);
        return  Result.success();
    }
    @PostMapping("/updatePassword")
    public Result updatepassword(@RequestBody User user){
        //@RequestBody 接受前端传来的json参数
        userService.updatepassword(user);
        return  Result.success();
    }
    /*数据导出*/
    @GetMapping("/export")
    public void exportData(User user, HttpServletResponse response) throws Exception {
        //1.拿到所有数据
        String ids=user.getIds();
        if(StrUtil.isNotBlank(ids)){
            String[] idsArr=ids.split(",");
           user.setIdsArr(idsArr);
        }
        List<User> list=userService.selectAll(user);
        //2.构建Writer对象
        ExcelWriter writer= ExcelUtil.getWriter(true);
        //3.设置中文表头
        writer.addHeaderAlias("userId","账号");
        writer.addHeaderAlias("userName","名称");
        writer.addHeaderAlias("userTel","电话");
        writer.addHeaderAlias("userEmail","邮箱");
        writer.addHeaderAlias("userState","状态");
        writer.addHeaderAlias("userProfile","头像");
        writer.setOnlyAlias(true);
        //4.写出数据到writer
        writer.write(list);
        //5.设置输出文件的名称以及输出流的头信息
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String filelName= URLEncoder.encode("普通用户信息", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition","attachment;filename="+filelName+".xlsx");
        //6.写出到输出流并关闭writer
        ServletOutputStream os =response.getOutputStream();
        writer.flush(os);
        writer.close();
        os.close();
    }

}