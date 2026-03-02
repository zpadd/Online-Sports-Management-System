package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Notice;
import com.example.mapper.NoticeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeService {

    private final NoticeMapper noticeMapper;

    public NoticeService(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    // 方法名改为符合驼峰命名法
    public List<Notice> selectAll(Notice notice) {
        return noticeMapper.selectAll(notice);
    }

    // 插入操作通常无返回值，或者返回影响的行数
    public void insert(Notice notice) {
        noticeMapper.insert(notice);
    }

    // 更新操作通常无返回值，或者返回影响的行数
    public void updateById(Notice notice) {
        noticeMapper.updateById(notice);
    }

    // 删除操作通常无返回值，或者返回影响的行数
    public void deleteById(Integer id) {
        noticeMapper.deleteById(id);
    }

    public PageInfo<Notice> selectPage(Integer pageNum, Integer pageSize, Notice notice) {
        PageHelper.startPage(pageNum,pageSize);
        List<Notice> noticeList=noticeMapper.selectAll(notice);
        return PageInfo.of(noticeList);
    }

    public Void add(Notice notice) {
        notice.setTime(DateUtil.now());
        noticeMapper.insert(notice);
        return null;
    }

    public void update(Notice notice) {
        noticeMapper.update(notice);
    }

}