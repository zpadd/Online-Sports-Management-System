package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.example.entity.Admin;
import com.example.entity.User;
import com.example.exception.CustomerException;
import com.example.mapper.AdminMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final AdminMapper adminMapper;
    public AdminService(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    public  void add(Admin admin) {
        //是否存在相同账号
       Admin dbAdmim=adminMapper.selectByadminId(admin.getAdminId());
        if(dbAdmim!=null) throw new CustomerException("账号重复");
        adminMapper.insert(admin);
    }

    public Admin selectById(String userId) {
        return adminMapper.selectByadminId( userId);
    }
    public List<Admin> selectAll(Admin admin){
        return adminMapper.selectAll(admin);
    }

    public PageInfo<Admin> selectPage(Integer pageNum,Integer pageSize,Admin admin) {
        /*开启分页查询*/
        PageHelper.startPage(pageNum,pageSize);
        List<Admin> adminList=adminMapper.selectAll(admin);
        return PageInfo.of(adminList);
    }

    public void update(Admin admin) {
        adminMapper.updateById(admin);
    }

    public void deleteById(String id) {
        adminMapper.deleteById(id);
    }

    public void deleteBatch(List<Admin> list) {
        for (Admin admin : list) {
            this.deleteById(admin.getAdminId());
        }
    }

    public Admin login(Admin admin) {
        //验证账号是否存在
        Admin dbAdmin=adminMapper.selectByadminId(admin.getAdminId());
        if(dbAdmin==null){
            throw new CustomerException("账号不存在,请确认后再输入！");
        }
        //验证密码是否正确
        if(!dbAdmin.getAdminPassword().equals(admin.getAdminPassword())){
            throw new CustomerException("账号或密码错误");
        }
        //创建token并返回前端
        String token= TokenUtils.createToken(dbAdmin.getAdminId()+"-"+"ADMIN",dbAdmin.getAdminPassword());
        dbAdmin.setToken(token);
        return dbAdmin;
    }

    public void updatepassword(Admin admin) {adminMapper.updatepassword(admin);}
}
