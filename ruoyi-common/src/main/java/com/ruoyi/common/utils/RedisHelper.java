package com.ruoyi.common.utils;

import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisHelper {
    @Autowired
    RedisTemplate redisTemplate;
    public void  set(String key,Object obj)
    {
        redisTemplate.opsForValue().set(key,obj);
    }
    public Object get(String key)
    {
        return  redisTemplate.opsForValue().get(key);
    }


    public Boolean hasKey(String key){
        return redisTemplate.hasKey(key);
    }

    public void hPut(String key, String field,Object obj){
        redisTemplate.opsForHash().put(key,field,obj);
    }


    public <T> T hGet(String key,String field,Class<T> clazz){
        if(!hasKey(key)){
            return null;
        }
        String mapJson = JSON.toJSONString(redisTemplate.opsForHash().get(key,field));
        return JSON.parseObject(mapJson,clazz);
    }

    public Long getRandomNumber(String key){
        return redisTemplate.opsForValue().increment(key, 1);
    }


}
