package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Comment;
import com.example.mapper.CommentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentMapper commentMapper;

    public CommentService(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    // 方法名改为符合驼峰命名法
    public List<Comment> selectAll(Comment comment) {
        return commentMapper.selectAll(comment);
    }

    // 插入操作通常无返回值，或者返回影响的行数
    public void insert(Comment comment) {
        commentMapper.insert(comment);
    }

    // 更新操作通常无返回值，或者返回影响的行数
    public void updateById(Comment comment) {
       commentMapper.updateById(comment);
    }

    // 删除操作通常无返回值，或者返回影响的行数
    public void deleteById(Integer id) {
        commentMapper.deleteById(id);
    }

    public PageInfo<Comment> selectPage(Integer pageNum, Integer pageSize, Comment comment) {
        PageHelper.startPage(pageNum,pageSize);
        List<Comment> commentList=commentMapper.selectAll(comment);
        return PageInfo.of(commentList);
    }

    public Void add(Comment comment) {
        commentMapper.insert(comment);
        return null;
    }

    public void update(Comment comment) {
        commentMapper.update(comment);
    }

    public void auditComment(int id) {
       commentMapper.auditComment(id);
    }

    public Comment selectById(Integer id) {
       return commentMapper.selectById(id);
    }

    public void updateViewCount(Integer id) {
        commentMapper.updateViewCount(id);
    }

    public void updateLikeCount(Integer id) {
        commentMapper.updateLikeCount(id);
    }

    public void updatenoLikeCount(Integer id) {
        commentMapper.updatenoLikeCount(id);
    }

    public List<Comment> selectByuserId(Integer id) {
        return  commentMapper.selectByuserId(id);
    }

    public void auditComment1(String id) {
        commentMapper.auditComment1(id);
    }

    public List<Comment> selectAllY(Comment comment) {
        return commentMapper.selectAllY(comment);
    }
}