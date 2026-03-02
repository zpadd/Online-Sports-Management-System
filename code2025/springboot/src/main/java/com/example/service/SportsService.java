package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Sports;
import com.example.mapper.SportsMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SportsService {

    private final SportsMapper sportsMapper;

    public SportsService(SportsMapper sportsMapper) {
        this.sportsMapper = sportsMapper;
    }

    // 方法名改为符合驼峰命名法
    public List<Sports> selectAll(Sports sports) {
        return sportsMapper.selectAll(sports);
    }

    // 插入操作通常无返回值，或者返回影响的行数
    public void insert(Sports sports) {
        sportsMapper.insert(sports);
    }

    // 更新操作通常无返回值，或者返回影响的行数
    public void updateById(Sports sports) {
        sportsMapper.updateById(sports);
    }

    // 删除操作通常无返回值，或者返回影响的行数
    public void deleteById(String id) {
        sportsMapper.deleteById(id);
    }

    public PageInfo<Sports> selectPage(Integer pageNum, Integer pageSize, Sports sports) {
        PageHelper.startPage(pageNum,pageSize);
        List<Sports> sportsList=sportsMapper.selectAll(sports);
        return PageInfo.of(sportsList);
    }

    public Void add(Sports sports) {
        sportsMapper.insert(sports);
        return null;
    }

    public void update(Sports sports) {
        sportsMapper.updateById(sports);
    }

    public Sports selectById(String sportsId) {
       return sportsMapper.selectById(sportsId);
    }

    public int Count(Sports sports) {return sportsMapper.Count(sports);}
}