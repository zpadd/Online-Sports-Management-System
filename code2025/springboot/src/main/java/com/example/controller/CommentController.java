package com.example.controller;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.Result;
import com.example.entity.Admin;
import com.example.entity.Comment;
import com.example.entity.User;
import com.example.mapper.AdminMapper;
import com.example.mapper.UserMapper;
import com.example.service.CommentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/comment")
public class CommentController {

    @Resource
    CommentService commentService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private AdminMapper adminMapper;

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             Comment comment){
        PageInfo<Comment> pageInfo=commentService.selectPage(pageNum,pageSize,comment);
        return  Result.success(pageInfo);
    }
    @PostMapping("/add")
    public Result add(@RequestBody Comment comment){
        commentService.add(comment);
        return Result.success();
    }
    @PutMapping("/update")
    public Result update(@RequestBody Comment comment){
        commentService.update(comment);
        return Result.success();
    }
    @GetMapping("/selectAll")
    public Result selectAll(Comment comment) {
        // 获取公告列表
        List<Comment> commentList = commentService.selectAll(comment);
        return Result.success(commentList);
    }
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id){
        //@PathVariable 接受前端传来的路径参数
        commentService.deleteById(id);
        return  Result.success();
    }
    @GetMapping("/selectAllY")
    public Result selectAllY(Comment comment) {
        // 获取公告并且已经被审核的列表
        List<Comment> commentList = commentService.selectAllY(comment);
        return Result.success(commentList);
    }
    @PostMapping("/insert")
    public Result insert(@RequestBody Comment comment) {
        // 插入公告
        commentService.insert(comment);
        return Result.success();
    }

    @PostMapping("/updateById")
    public Result updateById(@RequestBody Comment comment) {
        // 更新公告
        commentService.updateById(comment);
        return Result.success();
    }

    @PostMapping("/deleteById")
    public Result deleteById(@RequestParam Integer id) {
        // 删除公告
        commentService.deleteById(id);
        return Result.success();
    }
    @PostMapping("/audit/{id}")
    public Result auditComment(@PathVariable int id) {
       commentService.auditComment(id);
        return Result.success();
    }
    @PostMapping("/audit1/{id}")
    public Result auditComment1(@PathVariable String id) {
        commentService.auditComment1(id);
        return Result.success();
    }
    @GetMapping("/selectById/{id}")
    public Comment selectById(@PathVariable Integer id){
        Comment comment= commentService.selectById(id);
        String userRole= comment.getRole();
        if(Objects.equals(userRole, "user")){
            String userID=comment.getUserId();
            User user =userMapper.selectByuserId(userID);
            if(ObjectUtil.isNotEmpty(user)){
                comment.setUserProfile(user.getUserProfile());
            }
        }else{
            String userID=comment.getUserId();
            Admin user =adminMapper.selectByadminId(userID);
            if(ObjectUtil.isNotEmpty(user)){
                comment.setUserProfile(user.getAdminProfile());
            }
        }
        return comment;
    }
    @GetMapping("/selectByuserId/{id}")
    public List<Comment> selectByuserId(@PathVariable Integer id){
        return (List<Comment>) commentService.selectByuserId(id);
    }
    @PostMapping("/updateViewCount/{id}")
    public Result updateViewCount(@PathVariable Integer id){
        commentService.updateViewCount(id);
        return Result.success();
    }
    @PostMapping("/updateLikeCount/{id}")
    public Result updateLikeCount(@PathVariable Integer id){
        commentService.updateLikeCount(id);
        return Result.success();
    }
    @PostMapping("/updatenoLikeCount/{id}")
    public Result updatenoLikeCount(@PathVariable Integer id){
        commentService.updatenoLikeCount(id);
        return Result.success();
    }
}