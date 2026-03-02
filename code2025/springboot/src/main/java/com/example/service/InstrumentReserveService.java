package com.example.service;

import com.example.entity.InstrumentReserve;
import com.example.mapper.InstrumentReserveMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstrumentReserveService {

    private final InstrumentReserveMapper instrumentReserveMapper;

    public InstrumentReserveService(InstrumentReserveMapper instrumentReserveMapper) {
        this.instrumentReserveMapper = instrumentReserveMapper;
    }

    // 查询所有数据，返回 InstrumentReserve 列表
    public List<InstrumentReserve> selectAll(InstrumentReserve instrumentReserve) {
        return instrumentReserveMapper.selectAll(instrumentReserve);
    }

    // 根据 ID 删除数据，返回删除操作影响的行数
    public int deleteById(String id) {
        return instrumentReserveMapper.deleteById(id);
    }

    // 分页查询数据，返回 PageInfo<InstrumentReserve>
    public PageInfo<InstrumentReserve> selectPage(Integer pageNum, Integer pageSize, InstrumentReserve instrumentReserve) {
        PageHelper.startPage(pageNum, pageSize);
        List<InstrumentReserve> instrumentReserveList = instrumentReserveMapper.selectAll(instrumentReserve);
        return PageInfo.of(instrumentReserveList);
    }

    public void auditInstrumentReserve1(String id) {
        // 1. 查询当前记录的状态
        InstrumentReserve reserve = instrumentReserveMapper.selectById(id);
        if (reserve == null) {
            throw new IllegalArgumentException("预约记录不存在，ID: " + id);
        }

        String oldStatus = reserve.getRYoN();

        // 2. 执行状态更新
        int rows = instrumentReserveMapper.auditInstrumentReserve1(id);

        if (rows > 0) {
            // 3. 判断状态是否从 no/yesN 变为 yesS
            if ("no".equals(oldStatus) || "yesN".equals(oldStatus)) {
                // 获取仪器ID并更新库存
                String instrumentId = reserve.getInstrumentId();
                instrumentReserveMapper.incrementInstrumentNum(instrumentId);
            }
        }
    }
    public void auditInstrumentReserve2(String id) {
        // 查询当前记录
        InstrumentReserve reserve = instrumentReserveMapper.selectById(id);
        if (reserve == null) {
            throw new IllegalArgumentException("预约记录不存在，ID: " + id);
        }

        String oldStatus = reserve.getRYoN();

        // 执行状态更新（从 yesS 变为 yesN）
        int updateRows = instrumentReserveMapper.auditInstrumentReserve2(id);

        if (updateRows > 0) {
            // 状态从 yesS 变为 yesN，减少仪器库存
            if ("yesS".equals(oldStatus)) {
                String instrumentId = reserve.getInstrumentId();
                instrumentReserveMapper.decrementInstrumentNum(instrumentId);
            }
        }
    }

    public void updateById(InstrumentReserve instrumentReserve) {
        instrumentReserveMapper.updateById(instrumentReserve);
    }

    public long countById(String instrumentId) {
        return instrumentReserveMapper.countById(instrumentId);
    }
    public void insert(InstrumentReserve instrumentReserve) {
        instrumentReserveMapper.insert(instrumentReserve);
    }

    public InstrumentReserve selectById(String id) {
        return instrumentReserveMapper.selectById(id);
    }

    public int checkUserParticipation(String userId, String instrumentId) {
        return instrumentReserveMapper.checkUserParticipation(userId, instrumentId);
    }

    public int Count(InstrumentReserve instrumentReserve) {return instrumentReserveMapper.Count(instrumentReserve);}
}