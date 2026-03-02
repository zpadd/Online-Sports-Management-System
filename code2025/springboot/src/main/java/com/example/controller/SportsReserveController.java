package com.example.controller;

import com.example.common.Result;
import com.example.entity.InstrumentReserve;
import com.example.entity.SportsReserve;
import com.example.service.SportsReserveService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/sportsReserve")
public class SportsReserveController {

    @Resource
    SportsReserveService sportsReserveService;

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             SportsReserve sportsReserve) {
         PageInfo<SportsReserve> pageInfo = sportsReserveService.selectPage(pageNum, pageSize, sportsReserve);
         return Result.success(pageInfo);
    }


    @GetMapping("/selectAll")
    public Result selectAll(SportsReserve sportsReserve) {
        List<SportsReserve> sportsReserveList = sportsReserveService.selectAll(sportsReserve);
        return Result.success(sportsReserveList);
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable String id) {
        SportsReserve sportsReserve = sportsReserveService.selectById(id);
        if (sportsReserve!= null) {
            return Result.success(sportsReserve);
        } else {
            return Result.error("未找到对应的记录");
        }
    }

    @DeleteMapping("/delete/{goalsId}")
    public Result delete(@PathVariable String goalsId) {
        int result = sportsReserveService.deleteById(goalsId);
        if (result > 0) {
            return Result.success();
        } else {
            return Result.error("删除失败");
        }
    }

    @PostMapping("/updateById")
    public Result updateById(@RequestBody SportsReserve sportsReserve) {
        sportsReserveService.updateById(sportsReserve);
        return Result.success();
    }

    // 实现 countById 接口
    @GetMapping("/countById/{id}")
    public Result countById(@PathVariable String id) {
        long count = sportsReserveService.countById(id);
        return Result.success(count);
    }

    @GetMapping("/compare")
    public Result checkUserParticipation(
            @RequestParam(value = "userId", required = false, defaultValue = "") String userId,
            @RequestParam String sportsId) {
        if (userId.isEmpty()) {
            // 处理 userId 为空的情况，比如返回错误信息
            return Result.error("用户ID不能为空");
        }
        int participated = sportsReserveService.checkUserParticipation(userId, sportsId);
        return Result.success(participated);
    }

    @PostMapping("/insert")
    public Result insert(@RequestBody SportsReserve sportsReserve) {
        try {
            sportsReserveService.insert(sportsReserve);
            return Result.success("插入成功");
        } catch (Exception e) {
            return Result.error("插入失败");
        }
    }

    @PostMapping("/audit1/{id}")
    public Result auditComment1(@PathVariable int id) {
        sportsReserveService.auditsportsReserve1(id);
        return Result.success();
    }

    @PostMapping("/audit2/{id}")
    public Result auditComment2(@PathVariable int id) {
        sportsReserveService.auditsportsReserve2(id);
        return Result.success();
    }

    @GetMapping("/Count")
    public int Count(SportsReserve sportsReserve) {
        return  sportsReserveService.Count(sportsReserve);
    }
}