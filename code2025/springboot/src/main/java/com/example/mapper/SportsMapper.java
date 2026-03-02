package com.example.mapper;
import com.example.entity.Sports;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface SportsMapper {

    // 查询所有比赛，返回比赛列表
    List<Sports> selectAll(Sports sports);

    // 插入比赛，返回插入操作影响的行数
    int insert(Sports sports);

    // 根据 ID 更新比赛，返回更新操作影响的行数
    int updateById(Sports sports);

    // 根据 ID 删除比赛，返回删除操作影响的行数
    @Delete("delete from `sports` where Sports_id=#{id}")
    int deleteById(String id);
    @Select("select * FROM sports WHERE Sports_id = #{sportsId}")
    Sports selectById(String sportsId);

    @Select("SELECT count(*) FROM `sports`")
    int Count(Sports sports);
}
