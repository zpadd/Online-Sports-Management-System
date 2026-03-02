package com.example.controller;

import cn.hutool.core.stream.StreamUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.server.HttpServerBase;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.example.common.Result;
import com.example.entity.Admin;
import com.example.service.AdminService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;


@RestController
@RequestMapping("/admin")
public class AdminController {
    @Resource
    AdminService adminService;

    @PostMapping("/add")
    public Result add(@RequestBody Admin admin){
        //@RequestBody 接受前端传来的json参数
        adminService.add(admin);
        return  Result.success();
    }
    @PutMapping ("/update")
    public Result update(@RequestBody Admin admin){
        //@RequestBody 接受前端传来的json参数
        adminService.update(admin);
        return  Result.success();
    }
    @PostMapping("/updatePassword")
    public Result updatepassword(@RequestBody Admin admin){
        //@RequestBody 接受前端传来的json参数
        adminService.updatepassword(admin);
        return  Result.success();
    }
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable String id){
        //@PathVariable 接受前端传来的路径参数
        adminService.deleteById(id);
        return  Result.success();
    }
    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Admin> list){   //@RequestBody 接收前端传来的json数组
        adminService.deleteBatch(list);
        return  Result.success();
    }

    @GetMapping("/selectAll")     //完整的请求路径：http：//ip:port/admin/selectAll
    public Result selectAll(Admin admin){
        List<Admin> adminList=adminService.selectAll(admin);
        return Result.success(adminList);
    }
    /*分页查询 pageNum:当前的页码 pageSize：每页展示数据的个数*/
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             Admin admin){
        PageInfo<Admin> pageInfo=adminService.selectPage(pageNum,pageSize,admin);
        return  Result.success(pageInfo);
    }
    /*根据id查询*/
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable String id){
        //@PathVariable 接受前端传来的路径参数
        adminService.selectById(id);
        return  Result.success(adminService.selectById(id));
    }
    /*数据导入*/
    @PostMapping("/import")
    public Result importDat(MultipartFile file) throws IOException {
        /*1.拿到输入流，构建reader对象*/
        InputStream inputStream= file.getInputStream();
        ExcelReader reader= ExcelUtil.getReader(inputStream);
        /*2.通过Reader 读取 excel 里面的数据*/
        reader.addHeaderAlias("账号","adminId");
        reader.addHeaderAlias("名称","adminName");
        reader.addHeaderAlias("电话","adminTel");
        reader.addHeaderAlias("邮箱","adminEmail");
        List<Admin> list= reader.readAll(Admin.class);
        //3.将数据写到数据库
        for(Admin admin:list){
            adminService.add(admin);
        }
        return  Result.success();
    }
    /*数据导出*/
    @GetMapping("/export")
    public void exportData(Admin admin, HttpServletResponse response) throws Exception {
        //1.拿到所有数据
        String ids=admin.getIds();
        if(StrUtil.isNotBlank(ids)){
            String[] idsArr=ids.split(",");
            admin.setIdsArr(idsArr);
        }
        List<Admin> list=adminService.selectAll(admin);
        //2.构建Writer对象
       ExcelWriter writer= ExcelUtil.getWriter(true);
       //3.设置中文表头
        writer.addHeaderAlias("adminId","账号");
        writer.addHeaderAlias("adminName","名称");
        writer.addHeaderAlias("adminTel","电话");
        writer.addHeaderAlias("adminEmail","邮箱");
        writer.setOnlyAlias(true);
        //4.写出数据到writer
        writer.write(list);
        //5.设置输出文件的名称以及输出流的头信息
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String filelName= URLEncoder.encode("管理员信息", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition","attachment;filename="+filelName+".xlsx");
        //6.写出到输出流并关闭writer
        ServletOutputStream os =response.getOutputStream();
        writer.flush(os);
        writer.close();
        os.close();
    }

}
