package com.example.service;

import com.example.entity.Lunbo;
import com.example.mapper.LunboMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LunboService {

    private final LunboMapper lunboMapper;

    public LunboService(LunboMapper lunboMapper) {
        this.lunboMapper = lunboMapper;
    }

    // 方法名改为符合驼峰命名法
    public List<Lunbo> selectAll() {
        return lunboMapper.selectAll();
    }

    // 插入操作通常无返回值，或者返回影响的行数
    public void insert(Lunbo lunbo) {
        lunboMapper.insert(lunbo);
    }

    // 更新操作通常无返回值，或者返回影响的行数
    public void updateById(Lunbo lunbo) {
       lunboMapper.updateById(lunbo);
    }

    // 删除操作通常无返回值，或者返回影响的行数
    public void deleteById(Integer id) {
        lunboMapper.deleteById(id);
    }

    public PageInfo<Lunbo> selectPage(Integer pageNum, Integer pageSize, Lunbo lunbo) {
        PageHelper.startPage(pageNum,pageSize);
        List<Lunbo> lunboList=lunboMapper.selectAll();
        return PageInfo.of(lunboList);
    }

    public Void add(Lunbo lunbo) {
        lunboMapper.insert(lunbo);
        return null;
    }

    public void update(Lunbo lunbo) {
        lunboMapper.update(lunbo);
    }

    public void auditLunbo(int id) {
       lunboMapper.auditLunbo(id);
    }

    public Lunbo selectById(Integer id) {
       return lunboMapper.selectById(id);
    }

    public void updateViewCount(Integer id) {
        lunboMapper.updateViewCount(id);
    }

    public void updateLikeCount(Integer id) {
        lunboMapper.updateLikeCount(id);
    }

    public void updatenoLikeCount(Integer id) {
        lunboMapper.updatenoLikeCount(id);
    }

    public List<Lunbo> selectAll1() {
        return lunboMapper.selectAll1();
    }
}