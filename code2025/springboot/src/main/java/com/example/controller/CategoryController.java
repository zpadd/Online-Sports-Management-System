package com.example.controller;

import com.example.common.Result;
import com.example.entity.Category;
import com.example.service.CategoryService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Resource
    CategoryService categoryService;

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             Category category){
        PageInfo<Category> pageInfo=categoryService.selectPage(pageNum,pageSize,category);
        return  Result.success(pageInfo);
    }
    @PostMapping("/add")
    public Result add(@RequestBody Category category){
        categoryService.add(category);
        return Result.success();
    }
    @PutMapping("/update")
    public Result update(@RequestBody Category category){
        categoryService.update(category);
        return Result.success();
    }
    @GetMapping("/selectAll")
    public Result selectAll(Category category) {
        // 获取比赛分类列表
        List<Category> categoryList = categoryService.selectAll(category);
        return Result.success(categoryList);
    }

    @PostMapping("/insert")
    public Result insert(@RequestBody Category category) {
        // 插入比赛分类
        categoryService.insert(category);
        return Result.success();
    }

    @PostMapping("/updateById")
    public Result updateById(@RequestBody Category category) {
        // 更新比赛分类
        categoryService.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/deleteById")
    public Result deleteById(@RequestParam String id) {
        // 删除比赛分类
        categoryService.deleteById(id);
        return Result.success();
    }
    @GetMapping("/getDetails")
    public List<Map<String, Object>> getSportsKindsDetails() {
        return categoryService.queryDetails();
    }

}