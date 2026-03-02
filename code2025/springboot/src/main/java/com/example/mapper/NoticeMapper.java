package com.example.mapper;
import com.example.entity.Notice;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

public interface NoticeMapper {

    // 查询所有公告，返回公告列表
    List<Notice> selectAll(Notice notice);

    // 插入公告，返回插入操作影响的行数
    int insert(Notice notice);

    // 根据 ID 更新公告，返回更新操作影响的行数
    int updateById(Notice notice);

    // 根据 ID 删除公告，返回删除操作影响的行数
    @Delete("delete from `notice` where id=#{id}")
    int deleteById(Integer id);

    void update(Notice notice);
}
