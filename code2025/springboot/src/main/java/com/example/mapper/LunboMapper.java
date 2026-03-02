package com.example.mapper;

import com.example.entity.Lunbo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface LunboMapper {

    
    List<Lunbo> selectAll();

    int insert(Lunbo lunbo);


    int updateById(Lunbo lunbo);

  
    @Delete("delete from `lunbo` where Lun_id=#{id}")
    int deleteById(Integer id);

    void update(Lunbo lunbo);

    @Update("UPDATE lunbo SET status = '已审核' WHERE Lun_id = #{id}")
    void auditLunbo(int id);

    @Select("select * from `lunbo` where Lun_id=#{id}")
    Lunbo selectById(Integer id);

    @Update("UPDATE lunbo SET ViewCount=ViewCount+1 WHERE Lun_id=#{id}")
    void updateViewCount(Integer id);

    @Update("UPDATE lunbo SET LikeCount=LikeCount+1 WHERE Lun_id=#{id}")
    void updateLikeCount(Integer id);

    @Update("UPDATE lunbo SET LikeCount=LikeCount-1 WHERE Lun_id=#{id}")
    void updatenoLikeCount(Integer id);

    List<Lunbo> selectAll1();
}
