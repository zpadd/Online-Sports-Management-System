package com.example.mapper;

import com.example.entity.Like;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface LikeMapper {

    @Select("SELECT * FROM `like` WHERE id = #{id} AND user_id = #{userId} AND type = #{type}")
    Like selectById(Like like);

    @Insert("INSERT INTO `like` (id, user_id, type) VALUES (#{id}, #{userId}, #{type})")
    void  insertById(Like like);

    @Update("UPDATE`like` SET yon = #{yon} WHERE id = #{id}  AND user_id = #{userId} AND type = #{type}")
    void updateById(Like like);
}
