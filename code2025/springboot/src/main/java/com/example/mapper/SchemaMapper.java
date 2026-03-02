package com.example.mapper;

import com.example.entity.Schema;

import java.util.List;

public interface SchemaMapper {

    //添加一级评论
    void addComment(Schema schema);

    List<Schema> findByPostId(String postId);

    long countByPostId(String postId);

    List<Schema> getChildrenComments(String id);

    void addReply(Schema reply);

    int deleteById(Long id);
}
