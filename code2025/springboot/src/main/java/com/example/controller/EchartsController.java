package com.example.controller;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.Result;
import com.example.entity.*;
import com.example.service.*;
import jakarta.annotation.Resource;
import net.sf.jsqlparser.expression.DateTimeLiteralExpression;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/echarts")
public class EchartsController {

    private final CategoryService categoryService;
    private final SportsReserveService sportsReserveService;
    private final InstrumentService instrumentService ;
    private final CommentService commentService;
    private final InstrumentReserveService instrumentReserveService;

    public EchartsController(CategoryService categoryService, SportsReserveService sportsReserveService, InstrumentService instrumentService,InstrumentReserveService instrumentReserveService, CommentService commentService) {
        this.categoryService = categoryService;
        this.sportsReserveService = sportsReserveService;
        this.instrumentService = instrumentService;
        this.instrumentReserveService=instrumentReserveService;
        this.commentService = commentService;
    }

    @GetMapping("/pie")
    public Result pie() {
        List<Map<String, Object>> list = new ArrayList<>();
        // 1. 查询出所有的分类信息
        List<Category> categories = categoryService.selectAll(new Category());
        // 2. 查询出所有状态为 yesS 的比赛信息
        List<SportsReserve> sportsReserve = sportsReserveService.selectAll(new SportsReserve()).stream()
                .filter(x -> "yesS".equals(x.getRYoN()))
                .toList();

        for (Category category : categories) {
            if (category.getId().startsWith("C")) {
                long count = sportsReserve.stream().filter(x -> category.getId().equals(x.getSportsKinds())).count();
                Map<String, Object> map = new HashMap<>();
                map.put("name", category.getTitle());
                map.put("value", count);
                list.add(map);
            }
        }
        return Result.success(list);
    }
    @GetMapping("/bar")
    public Result bar() {
        Map<String, Object> resultMap = new HashMap<>();
        List<String> xList = new ArrayList<>();
        List<Long> yList = new ArrayList<>();
        Map<String, Long> map = new HashMap<>();

        // 查询所有仪器
        List<Instrument> instruments = instrumentService.selectAll(new Instrument());
        // 查询所有仪器租赁记录
        List<InstrumentReserve> instrumentReserves = instrumentReserveService.selectAll(new InstrumentReserve());

        for (Instrument instrument : instruments) {
            long count = instrumentReserves.stream()
                    .filter(x -> ObjectUtil.isNotEmpty(x.getInstrumentId()) && x.getInstrumentId().equals(instrument.getInstrumentId()))
                    .count();
            map.put(instrument.getInstrumentName(), count);
        }

        // 对map进行排序，按value进行倒序
        LinkedHashMap<String, Long> collectMap = map.entrySet().stream()
                .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));

        // 只保留前五个元素 Top5
        int count = 0;
        for (String key : collectMap.keySet()) {
            if (count >= 5) break;
            xList.add(key);
            yList.add(collectMap.get(key));
            count++;
        }

        resultMap.put("xAxis", xList);
        resultMap.put("yAxis", yList);
        return Result.success(resultMap);
    }

    @GetMapping("/line")
    public Result line(){
        Map<String,Object> resultMap=new HashMap<>();
        List<String> xList=new ArrayList<>();
        List<Long> yList=new ArrayList<>();

        //获取最近多少天的年月日List
        Date today=new Date();
        DateTime start= DateUtil.offsetDay(today,-6);
        List<String> list=DateUtil.rangeToList(start,today, DateField.DAY_OF_YEAR).stream().map(DateUtil::formatDate).toList();
        //查询所有帖子
        List<Comment> comments=commentService.selectAll(new Comment());
        for (String day:list){
           long count= comments.stream().filter(x-> ObjectUtil.isNotEmpty(x.getCreateTime())&&x.getCreateTime().contains(day)).count();
           xList.add(day);
           yList.add(count);
        }

        resultMap.put("xAxis",xList);
        resultMap.put("yAxis",yList);
        return  Result.success(resultMap);
    }
}
