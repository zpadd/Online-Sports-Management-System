package com.example.utils;

import cn.hutool.core.date.DateUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import java.util.Date;

public class TokenUtils {

    /*生成token*/
    public static String createToken(String data,String sign){
        return JWT.create().withAudience(data) //将userId-role保存到token里面，作为载荷
                .withExpiresAt(DateUtil.offsetDay(new Date(),1)) //1天后token到期
                .sign(Algorithm.HMAC256(sign)); //以password作为token的密钥，HMAC256算法加密
    }
    //获取当前登录的用户信息
}
