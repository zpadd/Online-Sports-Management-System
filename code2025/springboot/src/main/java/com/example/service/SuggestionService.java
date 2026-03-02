package com.example.service;

import com.example.entity.Suggestion;
import com.example.mapper.SuggestionMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class SuggestionService {

    private static final Logger logger = LoggerFactory.getLogger(SuggestionService.class);

    @Resource
    SuggestionMapper suggestionMapper;

    public List<Suggestion> selectAll(Suggestion suggestion) {
        return suggestionMapper.selectAll(suggestion);
    }

    public void insert(Suggestion suggestion) {
        logger.info("准备插入的建议数据: {}", suggestion);
        suggestionMapper.insert(suggestion);
    }

    public void updateById(Suggestion suggestion) {
        suggestionMapper.updateById(suggestion);
    }

    public void deleteById(String id) {
        suggestionMapper.deleteById(id);
    }

    public PageInfo<Suggestion> selectPage(Integer pageNum, Integer pageSize, Suggestion suggestion) {
        PageHelper.startPage(pageNum, pageSize);
        List<Suggestion> suggestionList = suggestionMapper.selectAll(suggestion);
        return PageInfo.of(suggestionList);
    }

    public Void add(Suggestion suggestion) {
        suggestionMapper.insert(suggestion);
        return null;
    }

    public void update(Suggestion suggestion) {
        suggestionMapper.updateById(suggestion);
    }

    public List<Suggestion> selectByid(String userId) {
        return suggestionMapper.selectByid(userId);
    }

    public void saveReply(Suggestion suggestion) {
        suggestionMapper.update(suggestion);
    }
}