package com.example.mapper;
import com.example.entity.Category;
import org.apache.ibatis.annotations.Delete;

import java.util.List;
import java.util.Map;

public interface CategoryMapper {

    // 查询所有仪器，返回仪器列表
    List<Category> selectAll(Category category);

    // 插入仪器，返回插入操作影响的行数
    int insert(Category category);

    // 根据 ID 更新仪器，返回更新操作影响的行数
    int updateById(Category category);

    // 根据 ID 删除仪器，返回删除操作影响的行数
    @Delete("delete from `category` where id=#{id}")
    int deleteById(String id);

    List<Map<String, Object>> queryDetails();
}
