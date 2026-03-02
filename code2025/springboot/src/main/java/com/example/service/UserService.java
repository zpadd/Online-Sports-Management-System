package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.example.entity.Admin;
import com.example.entity.User;
import com.example.exception.CustomerException;
import com.example.mapper.AdminMapper;
import com.example.mapper.UserMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class UserService {


    private final UserMapper userMapper;
    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }


    public User selectID(String randomAccount) {
        return userMapper.selectID(randomAccount);
    }
    public User selectById(String userId) {
        return userMapper.selectByuserId(userId);
    }
    public void putID(String randomAccount, String username,String password) {
        userMapper.putID(randomAccount,username,password);
    }

    public User login(User user) {
        //验证账号是否存在
        User dbUser=userMapper.selectByuserId(user.getUserId());
        if(dbUser==null){
            throw new CustomerException("账号不存在,请确认后再输入！");
        }
        //验证密码是否正确
        if(!dbUser.getUserPassword().equals(user.getUserPassword())){
            throw new CustomerException("账号或密码错误");
        }
        //创建token并返回前端
        String token= TokenUtils.createToken(dbUser.getUserId()+"-"+"User",dbUser.getUserPassword());
        dbUser.setToken(token);
        return dbUser;
    }


    public PageInfo<User> selectPage(Integer pageNum, Integer pageSize, User user) {
        PageHelper.startPage(pageNum,pageSize);
        List<User> userList=userMapper.selectAll(user);
        return PageInfo.of(userList);
    }

    public void deleteById(String id) {userMapper.deleteById(id);}

    public void deleteBatch(List<User> list) {
        for (User user : list) {
            this.deleteById(user.getUserId());
        }
    }

    public List<User> selectAll(User user) {
        return userMapper.selectAll(user);
    }

    public int loginUpdate(User user) {
        return userMapper.loginUpdate(user);
    }

    public int logoutUpdate(User user) {
        return userMapper.logoutUpdate(user);
    }

    public void updateProfile(User user) {
        userMapper.updateProfile(user);
    }

    public void updateName(User user) {
        userMapper.updatName(user);
    }

    public void update(User user) {
        userMapper.update(user);
    }

    public void updatepassword(User user) {userMapper.updatepassword(user);}
}
