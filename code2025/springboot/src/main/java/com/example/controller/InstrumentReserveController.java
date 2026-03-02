package com.example.controller;

import com.example.common.Result;
import com.example.entity.Instrument;
import com.example.entity.InstrumentReserve;
import com.example.service.InstrumentReserveService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/instrumentReserve")
public class InstrumentReserveController {

    @Resource
    InstrumentReserveService instrumentReserveService;

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             InstrumentReserve instrumentReserve) {
        PageInfo<InstrumentReserve> pageInfo = instrumentReserveService.selectPage(pageNum, pageSize, instrumentReserve);
        return Result.success(pageInfo);
    }

    @GetMapping("/selectAll")
    public Result selectAll(InstrumentReserve instrumentReserve) {
        List<InstrumentReserve> instrumentReserveList = instrumentReserveService.selectAll(instrumentReserve);
        return Result.success(instrumentReserveList);
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable String id) {
        InstrumentReserve instrumentReserve = instrumentReserveService.selectById(id);
        if (instrumentReserve != null) {
            return Result.success(instrumentReserve);
        } else {
            return Result.error("未找到对应的记录");
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable String id) {
        int result = instrumentReserveService.deleteById(id);
        if (result > 0) {
            return Result.success();
        } else {
            return Result.error("删除失败");
        }
    }

    @PostMapping("/updateById")
    public Result updateById(@RequestBody InstrumentReserve instrumentReserve) {
        instrumentReserveService.updateById(instrumentReserve);
        return Result.success();
    }

    // 实现 countById 接口
    @GetMapping("/countById/{id}")
    public Result countById(@PathVariable String id) {
        long count = instrumentReserveService.countById(id);
        return Result.success(count);
    }

    @GetMapping("/compare")
    public Result checkUserParticipation(
            @RequestParam(value = "userId", required = false, defaultValue = "") String userId,
            @RequestParam String instrumentId) {
        if (userId.isEmpty()) {
            // 处理 userId 为空的情况，比如返回错误信息
            return Result.error("用户ID不能为空");
        }
        int participated = instrumentReserveService.checkUserParticipation(userId, instrumentId);
        return Result.success(participated);
    }

    @PostMapping("/insert")
    public Result insert(@RequestBody InstrumentReserve instrumentReserve) {
        try {
            instrumentReserveService.insert(instrumentReserve);
            return Result.success("插入成功");
        } catch (Exception e) {
            return Result.error("插入失败");
        }
    }

    @PostMapping("/audit1/{id}")
    public Result auditComment1(@PathVariable String id) {
        instrumentReserveService.auditInstrumentReserve1(id);
        return Result.success();
    }

    @PostMapping("/audit2/{id}")
    public Result auditComment2(@PathVariable String id) {
        instrumentReserveService.auditInstrumentReserve2(id);
        return Result.success();
    }

    @GetMapping("/Count")
    public int Count(InstrumentReserve instrumentReserve) {
        return  instrumentReserveService.Count(instrumentReserve);
    }
}