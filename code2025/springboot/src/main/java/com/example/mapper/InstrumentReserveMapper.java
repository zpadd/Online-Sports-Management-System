package com.example.mapper;

import com.example.entity.InstrumentReserve;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface InstrumentReserveMapper {

    // 查询所有数据，返回 InstrumentReserve 列表
    List<InstrumentReserve> selectAll(InstrumentReserve instrumentReserve);

    // 根据 ID 删除数据，返回删除操作影响的行数
    @Delete("delete from `instrument_reserve` where id=#{id}")
    int deleteById(String id);

    // 插入数据，返回插入操作影响的行数，增加reserve_time字段并设为当前时间
    @Insert("SET @auto_increment_id = (SELECT COALESCE(MAX(id), 0) + 1 FROM `instrument_reserve`); " +
            "INSERT INTO `instrument_reserve` (id, user_id, instrument_id, user_name, instrument_name, instrument_kinds, instrument_location, reply_name, r_yon, reserve_time) " +
            "VALUES (IFNULL(#{id}, @auto_increment_id), #{userId}, #{instrumentId}, #{userName}, #{instrumentName}, #{instrumentKinds}, #{instrumentLocation}, #{replyName},  IFNULL(#{rYoN}, 'no'), NOW())")
    int insert(InstrumentReserve instrumentReserve);

    // 修改审核状态，返回更新操作影响的行数
    @Update("UPDATE `instrument_reserve` " +
            "SET r_yon = 'yesS' ,reason='' " +
            "WHERE id = #{id}")
    int auditInstrumentReserve1(String id);

    @Update("UPDATE `instrument_reserve` " +
            "SET r_yon = 'yesN'" +
            "WHERE id = #{id}")
    int auditInstrumentReserve2(String id);

    @Update("UPDATE `instrument_reserve` SET reason = #{reason} WHERE id = #{id}")
    void updateById(InstrumentReserve instrumentReserve);

    @Select("SELECT COUNT(*) FROM `instrument_reserve` WHERE instrument_id = #{instrumentId} AND r_yon = 'yesS'")
    long countById(String instrumentId);

    @Select("SELECT * FROM `instrument_reserve` WHERE id = #{id}")
    InstrumentReserve selectById(String id);

    // 根据用户ID和仪器ID查询是否存在报名记录
    @Select("SELECT COUNT(*) > 0 FROM `instrument_reserve` WHERE user_id = #{userId} AND instrument_id = #{instrumentId}")
    int checkUserParticipation(String userId, String instrumentId);

    @Select("SELECT count(*) FROM `instrument_reserve`")
    int Count(InstrumentReserve instrumentReserve);

    @Update("UPDATE `instrument` SET instrument_numI = instrument_numI + 1 WHERE instrument_id = #{instrumentId}")
    int incrementInstrumentNum(String instrumentId);

    @Update("UPDATE `instrument` SET instrument_numI = instrument_numI - 1 WHERE instrument_id = #{instrumentId} AND instrument_numI>0")
    int decrementInstrumentNum(String instrumentId);

}