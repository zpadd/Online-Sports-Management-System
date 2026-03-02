package com.example.service;

import com.example.entity.Category;
import com.example.mapper.CategoryMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    // 方法名改为符合驼峰命名法
    public List<Category> selectAll(Category category) {
        return categoryMapper.selectAll(category);
    }

    // 插入操作通常无返回值，或者返回影响的行数
    public void insert(Category category) {
        categoryMapper.insert(category);
    }

    // 更新操作通常无返回值，或者返回影响的行数
    public void updateById(Category category) {
        categoryMapper.updateById(category);
    }

    // 删除操作通常无返回值，或者返回影响的行数
    public void deleteById(String id) {
        categoryMapper.deleteById(id);
    }

    public PageInfo<Category> selectPage(Integer pageNum, Integer pageSize, Category category) {
        PageHelper.startPage(pageNum,pageSize);
        List<Category> categoryList = categoryMapper.selectAll(category);
        return PageInfo.of(categoryList);
    }

    public Void add(Category category) {
        categoryMapper.insert(category);
        return null;
    }

    public void update(Category category) {
        categoryMapper.updateById(category);
    }


    public List<Map<String, Object>> queryDetails() {
        return categoryMapper.queryDetails();
    }
}