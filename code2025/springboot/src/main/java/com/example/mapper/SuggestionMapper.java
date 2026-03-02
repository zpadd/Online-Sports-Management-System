package com.example.mapper;

import com.example.entity.Suggestion;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SuggestionMapper {

    // 查询所有建议，返回建议列表
    List<Suggestion> selectAll(Suggestion suggestion);

    // 插入建议，返回插入操作影响的行数
    int insert(Suggestion suggestion);

    // 根据 ID 更新建议，返回更新操作影响的行数
    int updateById(Suggestion suggestion);

    // 根据 ID 删除建议，返回删除操作影响的行数
    @Delete("delete from `suggestion` where suggestionId = #{id}")
    int deleteById(String id);

    @Select("SELECT * FROM `suggestion` WHERE  userId= #{userId}")
    List<Suggestion> selectByid(String userId);

    void update(Suggestion suggestion);
}