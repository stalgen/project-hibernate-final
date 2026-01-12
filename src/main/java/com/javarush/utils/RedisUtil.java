package com.javarush.utils;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;

public class RedisUtil {
    public static RedisClient createClient() {
        return RedisClient.create(RedisURI.create("localhost", 6379));
    }
}

