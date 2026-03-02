package com.example.mapper;

import com.example.entity.Admin;
import com.example.entity.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface AdminMapper {

    List<Admin> selectAll(Admin admin);

    void insert(Admin admin);

    @Select("select * from admin  where Admin_id=#{adminId}")
    Admin selectByadminId(String adminId);

    void updateById(Admin admin);

    @Delete("delete from admin where Admin_id=#{id} ")
    void deleteById(String id);

    @Update("UPDATE admin SET Admin_password =#{adminPassword} WHERE Admin_id = #{adminId}")
    void updatepassword(Admin admin);
}
