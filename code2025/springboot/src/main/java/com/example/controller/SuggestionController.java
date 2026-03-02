package com.example.controller;

import com.example.common.Result;
import com.example.entity.Suggestion;
import com.example.service.SuggestionService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/suggestion")
public class SuggestionController {

    private static final Logger logger = LoggerFactory.getLogger(SuggestionController.class);

    @Resource
    SuggestionService suggestionService;

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             Suggestion suggestion) {
        PageInfo<Suggestion> pageInfo = suggestionService.selectPage(pageNum, pageSize, suggestion);
        return Result.success(pageInfo);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Suggestion suggestion) {
        logger.info("接收到的建议数据: {}", suggestion);
        suggestionService.add(suggestion);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Suggestion suggestion) {
        suggestionService.update(suggestion);
        return Result.success();
    }

    @GetMapping("/selectAll")
    public Result selectAll(Suggestion suggestion) {
        List<Suggestion> suggestionList = suggestionService.selectAll(suggestion);
        return Result.success(suggestionList);
    }

    @PostMapping("/insert")
    public Result insert(@RequestBody Suggestion suggestion) {
        suggestionService.insert(suggestion);
        return Result.success();
    }

    @PostMapping("/updateById")
    public Result updateById(@RequestBody Suggestion suggestion) {
        suggestionService.updateById(suggestion);
        return Result.success();
    }

    @DeleteMapping("/deleteById/{id}")
    public Result deleteById(@PathVariable String id) {
        suggestionService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/selectById/{userId}")
    public Result selectByid(@PathVariable String userId) {
        logger.info("根据用户ID查询建议列表，用户ID: {}", userId);
        List<Suggestion> suggestionList = suggestionService.selectByid(userId);
        return Result.success(suggestionList);
    }

    @PostMapping("/saveReply")
    public Result saveReply(@RequestBody Suggestion suggestion) {
        suggestionService.saveReply(suggestion);
        return Result.success();
    }}