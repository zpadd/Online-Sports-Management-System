package com.example.service;

import com.example.common.Result;
import com.example.entity.Instrument;
import com.example.entity.Sports;
import com.example.mapper.InstrumentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstrumentService {

    private final InstrumentMapper instrumentMapper;

    public InstrumentService(InstrumentMapper instrumentMapper) {
        this.instrumentMapper = instrumentMapper;
    }

    // 方法名改为符合驼峰命名法
    public List<Instrument> selectAll(Instrument instrument) {
        return instrumentMapper.selectAll(instrument);
    }

    // 插入操作通常无返回值，或者返回影响的行数
    public void insert(Instrument instrument) {
        instrumentMapper.insert(instrument);
    }

    // 更新操作通常无返回值，或者返回影响的行数
    public void updateById(Instrument instrument) {
        instrumentMapper.updateById(instrument);
    }

    // 删除操作通常无返回值，或者返回影响的行数
    public void deleteById(String id) {
        instrumentMapper.deleteById(id);
    }

    public PageInfo<Instrument> selectPage(Integer pageNum, Integer pageSize, Instrument instrument) {
        PageHelper.startPage(pageNum,pageSize);
        List<Instrument> instrumentList=instrumentMapper.selectAll(instrument);
        return PageInfo.of(instrumentList);
    }

    public Void add(Instrument instrument) {
        instrumentMapper.insert(instrument);
        return null;
    }

    public void update(Instrument instrument) {
        instrumentMapper.updateById(instrument);
    }

    public void auditInstrument(int id) {
        instrumentMapper.auditInstrument(id);
    }

    public Instrument selectById(String id) {
        return instrumentMapper.selectById(id);
    }

    public int Count(Instrument instrument) { return instrumentMapper.Count(instrument);}
}