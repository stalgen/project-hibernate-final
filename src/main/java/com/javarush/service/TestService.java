package com.javarush.service;

import com.javarush.domain.City;
import com.javarush.redis.CityCountry;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisStringCommands;
import org.hibernate.Session;

import java.util.List;

public class TestService {

    private final DataService dataService;

    public TestService(DataService dataService) {
        this.dataService = dataService;
    }

    public long testRedis(List<Integer> ids) {
        long start = System.currentTimeMillis();
        try (StatefulRedisConnection<String, String> connection =
                     dataService.getRedisClient().connect()) {

            RedisStringCommands<String, String> sync = connection.sync();
            for (Integer id : ids) {
                String json = sync.get(String.valueOf(id));
                dataService.getMapper().readValue(json, CityCountry.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return System.currentTimeMillis() - start;
    }

    public long testMysql(List<Integer> ids) {
        long start = System.currentTimeMillis();
        try (Session session = dataService.getSessionFactory().getCurrentSession()) {
            session.beginTransaction();
            for (Integer id : ids) {
                City city = dataService.getCityDAO().getById(id);
                city.getCountry().getLanguages().size();
            }
            session.getTransaction().commit();
        }
        return System.currentTimeMillis() - start;
    }
}
