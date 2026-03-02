package com.example.mapper;

import com.example.entity.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
public interface UserMapper {

    void putID( @Param("randomAccount") String randomAccount,@Param("username") String username, @Param("password") String password);

    @Select("select * from user  where  User_id=#{randomAccount}")
    User selectID(String randomAccount);

    @Select("select * from user  where  User_id=#{userId}")
    User selectByuserId(String userId);

    List<User> selectAll(User user);

    @Delete("delete from user where User_id=#{id} ")
    void deleteById(String id);
    @Update("UPDATE user SET User_State = '在线' WHERE User_id = #{userId}")
    int loginUpdate(User user);

    @Update("UPDATE user SET User_State = '离线', User_LastAdminDate = NOW() WHERE User_id = #{userId}")
    int logoutUpdate(User user);

    @Update("UPDATE user SET User_Profile = 'http://localhost:9999/files/download/默认头像.png' WHERE User_id = #{userId}")
    void updateProfile(User user);

    @Update("UPDATE user SET User_Name = '违规昵称' WHERE User_id = #{userId}")
    void updatName(User user);

    void update(User user);

    @Update("UPDATE user SET User_Password =#{userPassword},User_LastAdminDate = NOW(),User_State = '离线'WHERE User_id = #{userId}")
    void updatepassword(User user);
}
