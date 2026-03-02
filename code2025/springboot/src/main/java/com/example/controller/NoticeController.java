package com.example.controller;

import com.example.common.Result;
import com.example.entity.Notice;
import com.example.entity.User;
import com.example.service.NoticeService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource
    NoticeService noticeService;

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             Notice notice){
        PageInfo<Notice> pageInfo=noticeService.selectPage(pageNum,pageSize,notice);
        return  Result.success(pageInfo);
    }
    @PostMapping("/add")
    public Result add(@RequestBody Notice notice){
        noticeService.add(notice);
        return Result.success();
    }
    @PutMapping("/update")
    public Result update(@RequestBody Notice notice){
        noticeService.update(notice);
        return Result.success();
    }
    @GetMapping("/selectAll")
    public Result selectAll(Notice notice) {
        // 获取公告列表
        List<Notice> noticeList = noticeService.selectAll(notice);
        return Result.success(noticeList);
    }
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id){
        //@PathVariable 接受前端传来的路径参数
        noticeService.deleteById(id);
        return  Result.success();
    }
    @PostMapping("/insert")
    public Result insert(@RequestBody Notice notice) {
        // 插入公告
        noticeService.insert(notice);
        return Result.success();
    }

    @PostMapping("/updateById")
    public Result updateById(@RequestBody Notice notice) {
        // 更新公告
        noticeService.updateById(notice);
        return Result.success();
    }

    @PostMapping("/deleteById")
    public Result deleteById(@RequestParam Integer id) {
        // 删除公告
        noticeService.deleteById(id);
        return Result.success();
    }
}