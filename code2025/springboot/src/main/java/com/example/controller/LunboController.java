package com.example.controller;

import com.example.entity.Lunbo;
import com.example.service.LunboService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lunbo")
public class LunboController {

    @Resource
    LunboService lunboService;

    // 查询所有轮播图
    @GetMapping("/selectAll")
    public List<Lunbo> selectAll() {
        return lunboService.selectAll();
    }
    // 查询所有轮播图并且已被审核
    @GetMapping("/selectAll1")
    public List<Lunbo> selectAll1() {
        return lunboService.selectAll1();
    }
    // 插入轮播图
    @PostMapping("/insert")
    public void insert(@RequestBody Lunbo lunbo) {
        lunboService.insert(lunbo);
    }

    // 根据 ID 更新轮播图
    @PutMapping("/updateById")
    public void updateById(@RequestBody Lunbo lunbo) {
        lunboService.updateById(lunbo);
    }

    // 根据 ID 删除轮播图
    @DeleteMapping("/deleteById/{id}")
    public void deleteById(@PathVariable Integer id) {
        lunboService.deleteById(id);
    }

    // 分页查询轮播图
    @PostMapping("/selectPage")
    public PageInfo<Lunbo> selectPage(@RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10")  Integer pageSize, @RequestBody(required = false) Lunbo lunbo) {
        return lunboService.selectPage(pageNum, pageSize, lunbo);
    }

    // 添加轮播图
    @PostMapping("/add")
    public void add(@RequestBody Lunbo lunbo) {
        lunboService.add(lunbo);
    }

    // 更新轮播图
    @PutMapping("/update")
    public void update(@RequestBody Lunbo lunbo) {
        lunboService.update(lunbo);
    }

    // 审核轮播图
    @PutMapping("/auditLunbo/{id}")
    public void auditLunbo(@PathVariable int id) {
        lunboService.auditLunbo(id);
    }

    // 根据 ID 查询轮播图
    @GetMapping("/selectById/{id}")
    public Lunbo selectById(@PathVariable Integer id) {
        return lunboService.selectById(id);
    }

    // 更新轮播图的浏览量
    @PutMapping("/updateViewCount/{id}")
    public void updateViewCount(@PathVariable Integer id) {
        lunboService.updateViewCount(id);
    }

    // 更新轮播图的点赞数
    @PutMapping("/updateLikeCount/{id}")
    public void updateLikeCount(@PathVariable Integer id) {
        lunboService.updateLikeCount(id);
    }

    // 更新轮播图的点踩数
    @PutMapping("/updatenoLikeCount/{id}")
    public void updatenoLikeCount(@PathVariable Integer id) {
        lunboService.updatenoLikeCount(id);
    }
}