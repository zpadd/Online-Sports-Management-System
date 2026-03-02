package com.example.controller;

import com.example.common.Result;
import com.example.entity.Instrument;
import com.example.entity.Sports;
import com.example.service.InstrumentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/instrument")
public class InstrumentController {

    @Resource
    InstrumentService instrumentService;

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             Instrument instrument){
        PageInfo<Instrument> pageInfo=instrumentService.selectPage(pageNum,pageSize,instrument);
        return  Result.success(pageInfo);
    }
    @PostMapping("/add")
    public Result add(@RequestBody Instrument instrument){
        instrumentService.add(instrument);
        return Result.success();
    }
    @PutMapping("/update")
    public Result update(@RequestBody Instrument instrument){
        instrumentService.update(instrument);
        return Result.success();
    }
    @GetMapping("/selectAll")
    public Result selectAll(Instrument instrument) {
        // 获取比赛列表
        List<Instrument> instrumentList = instrumentService.selectAll(instrument);
        return Result.success(instrumentList);
    }

    @PostMapping("/insert")
    public Result insert(@RequestBody Instrument instrument) {
        // 插入比赛
        instrumentService.insert(instrument);
        return Result.success();
    }

    @PostMapping("/updateById")
    public Result updateById(@RequestBody Instrument instrument) {
        // 更新比赛
        instrumentService.updateById(instrument);
        return Result.success();
    }

    @DeleteMapping("/deleteById")
    public Result deleteById(@RequestParam String id) {
        // 删除比赛
        instrumentService.deleteById(id);
        return Result.success();
    }
    @PostMapping("/audit/{id}")
    public Result auditComment(@PathVariable int id) {
        instrumentService.auditInstrument(id);
        return Result.success();
    }
    @GetMapping("/selectById/{id}")
    public Instrument selectById(@PathVariable String id) {
        return instrumentService.selectById(id);
    }
    //统计仪器数量
    @GetMapping("/Count")
    public int Count(Instrument instrument) {
        return instrumentService.Count(instrument);
    }
}