package com.example.controller;

import com.example.common.Result;
import com.example.entity.Instrument;
import com.example.entity.Sports;
import com.example.service.SportsService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sports")
public class SportsController {

    @Resource
    SportsService sportsService;

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             Sports sports){
        PageInfo<Sports> pageInfo=sportsService.selectPage(pageNum,pageSize,sports);
        return  Result.success(pageInfo);
    }
    @PostMapping("/add")
    public Result add(@RequestBody Sports sports){
        sportsService.add(sports);
        return Result.success();
    }
    @PutMapping("/update")
    public Result update(@RequestBody Sports sports){
        sportsService.update(sports);
        return Result.success();
    }
    @GetMapping("/selectAll")
    public Result selectAll(Sports sports) {
        // 获取比赛列表
        List<Sports> sportsList = sportsService.selectAll(sports);
        return Result.success(sportsList);
    }
    @GetMapping("/selectById/{id}")
    public Sports selectById(@PathVariable String id) {
        return sportsService.selectById(id);
    }
    @PostMapping("/insert")
    public Result insert(@RequestBody Sports sports) {
        // 插入比赛
        sportsService.insert(sports);
        return Result.success();
    }

    @PostMapping("/updateById")
    public Result updateById(@RequestBody Sports sports) {
        // 更新比赛
        sportsService.updateById(sports);
        return Result.success();
    }

    @DeleteMapping("/deleteById")
    public Result deleteById(@RequestParam String id) {
        // 删除比赛
        sportsService.deleteById(id);
        return Result.success();
    }
    @GetMapping("/Count")
    public int Count(Sports sports) {
        return sportsService.Count(sports);
    }
}