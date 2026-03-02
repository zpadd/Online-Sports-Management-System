package com.example.service;

import com.example.entity.Schema;
import com.example.exception.CustomerException;
import com.example.mapper.SchemaMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.print.Pageable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SchemaService {

    private final SchemaMapper SchemaMapper;
    public SchemaService(SchemaMapper SchemaMapper) {
        this.SchemaMapper = SchemaMapper;
    }

    public void addComment(Schema schema) {
        SchemaMapper.addComment(schema);
    }

    public List<Schema> getCommentsByPostId(String postId) {
        return SchemaMapper.findByPostId(postId);
    }

    public long getTotalCommentsByPostId(String postId) {
        return SchemaMapper.countByPostId(postId);
    }

    public Map<String, Object> getChildrenComments(String id) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Schema> childrenComments = SchemaMapper.getChildrenComments(id);
            result.put("code", "200");
            result.put("data", childrenComments);
        } catch (Exception e) {
            result.put("code", "500");
            result.put("msg", "获取子评论列表失败：" + e.getMessage());
        }
        return result;
    }

    @Transactional
    public void addReply(Schema reply) {
        // 判断是否为一级评论的回复
        if (isFirstLevelReply(reply)) {
            reply.setParentId(null);
        }
        SchemaMapper.addReply(reply);
    }

    private boolean isFirstLevelReply(Schema reply) {
        // 这里简单判断如果回复的评论没有父评论ID，则认为是一级评论的回复
        return reply.getParentId() == null;
    }

    public boolean deleteById(Long id) {
        // 调用 Mapper 方法删除评论或回复
        int rows = SchemaMapper.deleteById(id);
        return rows > 0;
    }
}
