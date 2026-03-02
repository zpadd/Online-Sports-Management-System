package com.example.controller;


import com.example.common.Result;
import com.example.entity.Schema;
import com.example.service.SchemaService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173") // 允许来自指定源的请求
@RestController
@RequestMapping("/schema")
public class SchemaController {
    @Resource
    SchemaService SchemaService;

    //添加一级评论
    @PostMapping("/addComment")
    public Result addComment(@RequestBody Schema Schema){
        //@RequestBody 接受前端传来的json参数
        SchemaService.addComment(Schema);
        return  Result.success();
    }

    //查询一级评论
    @GetMapping("/getCommentsByPostId/{postId}")
    public Result getCommentsByPostId(
            @PathVariable String postId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "5") Integer pageSize) {
        try {
            List<Schema> comments = SchemaService.getCommentsByPostId(postId);
            long total = SchemaService.getTotalCommentsByPostId(postId);
            Result result = Result.success(comments,total);
            result.setComments(comments);
            result.setTotal(total);
            return result;
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    // 根据评论 ID 获取子评论列表
    @GetMapping("/children/{id}")
    public Map<String, Object> getChildrenComments(@PathVariable("id") String id) {
        return SchemaService.getChildrenComments(id);
    }

    //二级评论回复
    @PostMapping("/addReply")
    public Map<String, Object> addReply(@RequestBody Schema reply) {
        Map<String, Object> result = new HashMap<>();
        SchemaService.addReply(reply);
        result.put("code", "200");
        result.put("msg", "回复发布成功");
        return result;
    }

    // 评论删除
    @PostMapping("/deleteById")
    public Map<String, Object> deleteById(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        Object idObj = request.get("id");
        if (idObj == null) {
            response.put("code", 400);
            response.put("msg", "请求参数中缺少 id");
            return response;
        }
        Long id;
        try {
            id = Long.valueOf(idObj.toString());
        } catch (NumberFormatException e) {
            response.put("code", 400);
            response.put("msg", "无效的 id 格式");
            return response;
        }
        try {
            boolean success = SchemaService.deleteById(id);
            if (success) {
                response.put("code", 200);
                response.put("msg", "删除成功");
            } else {
                response.put("code", 500);
                response.put("msg", "删除失败");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "删除时发生错误: " + e.getMessage());
        }
        return response;
    }

//    @DeleteMapping("/delete/{id}")
//    public Result delete(@PathVariable String id){
//        //@PathVariable 接受前端传来的路径参数
//        SchemaService.deleteById(id);
//        return  Result.success();
//    }
//    @GetMapping("/selectAll")     //完整的请求路径：http：//ip:port/Schema/selectAll
//    public Result selectAll(Schema Schema){
//        List<Schema> SchemaList=SchemaService.selectAll(Schema);
//        return Result.success(SchemaList);
//    }
//    /*分页查询 pageNum:当前的页码 pageSize：每页展示数据的个数*/
//    @GetMapping("/selectPage")
//    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
//                             @RequestParam(defaultValue = "10") Integer pageSize,
//                             Schema Schema){
//        PageInfo<Schema> pageInfo=SchemaService.selectPage(pageNum,pageSize,Schema);
//        return  Result.success(pageInfo);
//    }
//    /*根据id查询*/
//    @GetMapping("/selectById/{id}")
//    public Result selectById(@PathVariable String id){
//        //@PathVariable 接受前端传来的路径参数
//        SchemaService.selectById(id);
//        return  Result.success(SchemaService.selectById(id));
//    }
//
//
}
