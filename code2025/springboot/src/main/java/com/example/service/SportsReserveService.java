package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.SportsReserve;
import com.example.mapper.SportsReserveMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SportsReserveService {

    private final SportsReserveMapper sportsReserveMapper;

    public SportsReserveService(SportsReserveMapper sportsReserveMapper) {
        this.sportsReserveMapper = sportsReserveMapper;
    }

    // 查询所有数据，返回 SportsReserve 列表
    public List<SportsReserve> selectAll(SportsReserve sportsReserve) {
        return sportsReserveMapper.selectAll(sportsReserve);
    }


    // 根据 ID 删除数据，返回删除操作影响的行数
    public int deleteById(String goalsId) {
        return sportsReserveMapper.deleteById(goalsId);
    }

    // 分页查询数据，返回 PageInfo<SportsReserve>
    public PageInfo<SportsReserve> selectPage(Integer pageNum, Integer pageSize, SportsReserve sportsReserve) {
        PageHelper.startPage(pageNum, pageSize);
        List<SportsReserve> sportsReserveList = sportsReserveMapper.selectAll(sportsReserve);
        return PageInfo.of(sportsReserveList);
    }


    // 修改审核状态，返回更新操作影响的行数
    public void auditsportsReserve1(int id) {
        // 查询当前记录
        SportsReserve reserve = sportsReserveMapper.selectById(String.valueOf(id));
        if (reserve == null) {
            throw new IllegalArgumentException("比赛预约记录不存在，ID: " + id);
        }

        String oldStatus = reserve.getRYoN();

        // 执行状态更新（从 no/yesN 变为 yesS）
        int updateRows = sportsReserveMapper.auditsportsReserve1(id);

        if (updateRows > 0) {
            // 状态从 no/yesN 变为 yesS
            if ("no".equals(oldStatus) || "yesN".equals(oldStatus)) {
                String sportsId = reserve.getSportsId();
                sportsReserveMapper.incrementSportsNum(sportsId);
            }
        }
    }
    public void auditsportsReserve2(int id) {
        // 查询当前记录
        SportsReserve reserve = sportsReserveMapper.selectById(String.valueOf(id));
        if (reserve == null) {
            throw new IllegalArgumentException("比赛预约记录不存在，ID: " + id);
        }

        String oldStatus = reserve.getRYoN();

        // 执行状态更新（从 yesS 变为 yesN）
        int updateRows = sportsReserveMapper.auditsportsReserve2(id);

        if (updateRows > 0) {
            // 状态从 yesS 变为 yesN
            if ("yesS".equals(oldStatus)) {
                String sportsId = reserve.getSportsId();
                sportsReserveMapper.decrementSportsNum(sportsId);
            }
        }
    }


    public void updateById(SportsReserve sportsReserve) {
        sportsReserveMapper.updateById(sportsReserve);
    }

    public long countById(String sportsId) {
        return sportsReserveMapper.countById(sportsId);
    }

    public void insert(SportsReserve sportsReserve) {
        sportsReserveMapper.insert(sportsReserve);
    }

    public SportsReserve selectById(String id) {
        return sportsReserveMapper.selectById(id);
    }

    public int checkUserParticipation(String userId, String sportsId) {
        return sportsReserveMapper.checkUserParticipation(userId, sportsId);
    }

    public int Count(SportsReserve sportsReserve) {return sportsReserveMapper.Count(sportsReserve);}
}