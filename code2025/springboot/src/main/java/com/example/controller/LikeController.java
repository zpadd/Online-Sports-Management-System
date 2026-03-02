package com.example.controller;

import com.example.common.Result;
import com.example.entity.Like;
import com.example.service.LikeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/like")
public class LikeController {

    @Resource
    LikeService likeService;


    @PostMapping("/selectById")
    public Result selectById(@RequestBody Like like) {
        try {
            Like likeResult = likeService.selectById(like);
            return Result.success(likeResult);
        } catch (Exception e) {
            return Result.error("查询点赞信息失败，请稍后重试");
        }
    }
    @PostMapping("/insertById")
    public Result insertById(@RequestBody Like like){
       likeService.insertById(like);
        return Result.success();
    }
    @PostMapping("/updateById")
    public  Result updateById(@RequestBody Like like){
        likeService.updateById(like);
        return Result.success();
    }
}
