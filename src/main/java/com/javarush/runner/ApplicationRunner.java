package com.javarush.runner;

import com.javarush.domain.City;
import com.javarush.redis.CityCountry;
import com.javarush.service.DataService;
import com.javarush.service.TestService;

import java.util.List;

public class ApplicationRunner {

    private final DataService dataService;
    private final TestService testService;

    public ApplicationRunner() {
        this.dataService = new DataService();
        this.testService = new TestService(dataService);
    }

    public void run() {
        List<City> cities = dataService.fetchCities();
        List<CityCountry> preparedData = dataService.transformData(cities);
        dataService.pushToRedis(preparedData);

        List<Integer> ids = List.of(3, 2545, 123, 4, 189, 89, 3458, 1189, 10, 102);

        long redisTime = testService.testRedis(ids);
        long mysqlTime = testService.testMysql(ids);

        System.out.printf("Redis:\t%d ms\n", redisTime);
        System.out.printf("MySQL:\t%d ms\n", mysqlTime);

        dataService.shutdown();
    }
}

