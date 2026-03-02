package com.example.mapper;
import com.example.common.Result;
import com.example.entity.Instrument;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface InstrumentMapper {

    // 查询所有仪器，返回仪器列表
    List<Instrument> selectAll(Instrument instrument);

    // 插入仪器，返回插入操作影响的行数
    int insert(Instrument instrument);

    // 根据 ID 更新仪器，返回更新操作影响的行数
    int updateById(Instrument instrument);

    // 根据 ID 删除仪器，返回删除操作影响的行数
    @Delete("delete from `instrument` where Instrument_id=#{id}")
    int deleteById(String id);

    @Update("UPDATE instrument " +
            "SET status = CASE " +
            "WHEN status = '可租赁' THEN '不可租赁' " +
            "WHEN status = '不可租赁' THEN '可租赁' " +
            "ELSE status " +
            "END " +
            "WHERE instrument_id = #{id}")
    void auditInstrument(int id);

    @Select("select * FROM instrument WHERE instrument_id = #{id}")
    Instrument selectById(String id);

    @Select("SELECT count(*) FROM `instrument`")
    int Count(Instrument instrument);
}
