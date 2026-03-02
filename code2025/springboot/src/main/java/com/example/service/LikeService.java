package com.example.service;

import com.example.entity.Like;
import com.example.mapper.LikeMapper;
import org.springframework.stereotype.Service;

@Service
public class LikeService {

    private final LikeMapper likeMapper;

    public LikeService(LikeMapper likeMapper) {
        this.likeMapper = likeMapper;
    }

    public Like selectById(Like like) {
        return  likeMapper.selectById(like);
    }

    public void insertById(Like like) {
        likeMapper.insertById(like);
    }

    public void updateById(Like like) {
        likeMapper.updateById(like);
    }
}
