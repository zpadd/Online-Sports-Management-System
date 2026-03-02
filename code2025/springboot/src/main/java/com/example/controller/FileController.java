package com.example.controller;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import com.example.common.Result;
import com.example.exception.CustomerException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

/*
* 文件上传与下载接口
* */
@RestController
@RequestMapping("/files")
public class FileController {

    /*文件上传
     *
     * */
    @PostMapping("/upload")
    public Result upload(@RequestParam("file")MultipartFile file) throws  Exception{
        //1.文件上传位置
        String filePath= System.getProperty("user.dir")+"/files/";
        if(FileUtil.isDirectory(filePath)){
            FileUtil.mkdir(filePath);
        }
        byte[] bytes = file.getBytes();
        String fileName=System.currentTimeMillis() +"_"+ file.getOriginalFilename();   //当前毫秒时间+文件的原始名称
        //2.写入文件
        FileUtil.writeBytes(bytes,filePath + fileName);
        String url="http://localhost:9999/files/download/"+fileName;
        return Result.success(url);
    }


    /*文件下载
     * 下载路径：http://localhost:9999/files/download/404.jpg
     * */
    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) throws Exception{
        //1.找到文件的位置
        String filePath= System.getProperty("user.dir")+"/files/"; //获取当前项目的根路径(code2025的绝对路径 D:\work\app\code2025\files）
        String realPath= filePath + fileName; //D:\work\app\code2025\files\404.jpg
        boolean exist= FileUtil.exist((realPath));
        if(!exist){
            throw new CustomerException("文件不存在");
        }
        //2.读取文件的字节流
        byte[] bytes= FileUtil.readBytes(realPath);
        ServletOutputStream os= response.getOutputStream();
        //3.输出流对象把文件下载到客户端
        os.write(bytes);
        os.flush();
        os.close();
    }
    // 假设这两个变量在类中定义

    /*wang-editor编辑器文件上传接口*/
    @PostMapping("/wang/upload")
    public Map<String, Object> wangEditorUpload(@RequestParam("file") MultipartFile file) {
        Map<String, Object> resMap = new HashMap<>();
        String flag = System.currentTimeMillis() + "";

        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            resMap.put("error", 1);
            resMap.put("message", "未上传文件，请选择文件后再上传");
            return resMap;
        }

        String fileName = file.getOriginalFilename();
        String filePath = System.getProperty("user.dir") + "/files/";
        java.io.File directory = new java.io.File(filePath);

        // 检查文件存储目录是否存在，不存在则创建
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                resMap.put("error", 1);
                resMap.put("message", "创建文件存储目录失败");
                return resMap;
            }
        }

        try {
            // 文件存储形式，时间戳+文件名
            FileUtil.writeBytes(file.getBytes(), filePath + flag + "-" + fileName);
            // 上传成功返回信息
            resMap.put("error", 0);
            String http = "http://localhost:9999/files/download/";
            resMap.put("data", CollUtil.newArrayList(Dict.create().set("url", http + flag + "-" + fileName)));
        } catch (IOException e) {
            // 处理文件写入异常
            resMap.put("error", 1);
            resMap.put("message", "文件写入失败：" + e.getMessage());
        }

        return resMap;
    }
}
