package com.example.mapper;

import com.example.entity.SportsReserve;
import java.util.List;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;

public interface SportsReserveMapper {

    // 查询所有数据，返回 SportsReserve 列表
    List<SportsReserve> selectAll(SportsReserve sportsReserve);

    // 根据 ID 删除数据，返回删除操作影响的行数
    @Delete("delete from `sports_reserve` where goals_id=#{goalsId}")
    int deleteById(String goalsId);

    // 插入数据，返回插入操作影响的行数，增加reserve_time字段并设为当前时间
    @Insert("SET @auto_increment_goals_id = (SELECT COALESCE(MAX(goals_id), 0) + 1 FROM `sports_reserve`); " +
            "INSERT INTO `sports_reserve` (goals_id, user_id, sports_id, user_name, sports_name, sports_kinds, sports_location, referee_name, r_yon, reserve_time) " +
            "VALUES (IFNULL(#{goalsId}, @auto_increment_goals_id), #{userId}, #{sportsId}, #{userName}, #{sportsName}, #{sportsKinds}, #{sportsLocation}, #{refereeName},  IFNULL(#{rYoN}, 'no'), NOW())")
    int insert(SportsReserve sportsReserve);
    // 修改审核状态，返回更新操作影响的行数
    @Update("UPDATE `sports_reserve` " +
            "SET r_yon = 'yesS' ,reason='' " +
            "WHERE goals_id = #{id}")
    int auditsportsReserve1(int id);

    @Update("UPDATE `sports_reserve` " +
            "SET r_yon = 'yesN' " +
            "WHERE goals_id = #{id}")
    int auditsportsReserve2(int id);

    @Update("UPDATE `sports_reserve` SET reason = #{reason} WHERE goals_Id = #{goalsId}")
    void updateById(SportsReserve sportsReserve);

    @Select("SELECT COUNT(*) FROM `sports_reserve` WHERE sports_id = #{sportsId} AND r_yon = 'yesS'")
    long countById(String sportsId);

    @Select("SELECT * FROM `sports_reserve` WHERE goals_Id= #{id}")
    SportsReserve selectById(String id);

    // 根据用户ID和活动ID查询是否存在报名记录
    @Select("SELECT COUNT(*) > 0 FROM `sports_reserve` WHERE user_id = #{userId} AND sports_id = #{sportsId}")
    int checkUserParticipation(String userId, String sportsId);

    @Select("SELECT count(*) FROM `sports_reserve`")
    int Count(SportsReserve sportsReserve);

    @Update("UPDATE `sports` SET sports_PeonumI = sports_PeonumI - 1 WHERE sports_id = #{sportsId} AND sports_PeonumI > 0")
    int decrementSportsNum(String sportsId);

    @Update("UPDATE `sports` SET sports_PeonumI = sports_PeonumI + 1 WHERE sports_id = #{sportsId}")
    void incrementSportsNum(String sportsId);
}