package com.javarush.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javarush.dao.CityDAO;
import com.javarush.dao.CountryDAO;
import com.javarush.domain.City;
import com.javarush.domain.Country;
import com.javarush.domain.CountryLanguage;
import com.javarush.redis.CityCountry;
import com.javarush.redis.Language;
import com.javarush.utils.HibernateUtil;
import com.javarush.utils.RedisUtil;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisStringCommands;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class DataService {

    private final SessionFactory sessionFactory;
    private final RedisClient redisClient;
    private final ObjectMapper mapper;

    private final CityDAO cityDAO;
    private final CountryDAO countryDAO;

    public DataService() {
        this.sessionFactory = HibernateUtil.buildSessionFactory();
        this.redisClient = RedisUtil.createClient();
        this.mapper = new ObjectMapper();

        this.cityDAO = new CityDAO(sessionFactory);
        this.countryDAO = new CountryDAO(sessionFactory);
    }

    public List<City> fetchCities() {
        try (Session session = sessionFactory.getCurrentSession()) {
            session.beginTransaction();

            int total = cityDAO.getTotalCount();
            int step = 500;
            List<City> result = new ArrayList<>();

            for (int i = 0; i < total; i += step) {
                result.addAll(cityDAO.getItems(i, step));
            }

            session.getTransaction().commit();
            return result;
        }
    }

public List<CityCountry> transformData(List<City> cities) {
        return cities.stream().map(city -> { CityCountry res = new CityCountry();
            res.setId(city.getId());
            res.setName(city.getName());
            res.setPopulation(city.getPopulation());
            res.setDistrict(city.getDistrict());
            Country country = city.getCountry();
            res.setAlternativeCountryCode(country.getAlternativeCode());
            res.setContinent(country.getContinent());
            res.setCountryCode(country.getCode());
            res.setCountryName(country.getName());
            res.setCountryPopulation(country.getPopulation());
            res.setCountryRegion(country.getRegion());
            res.setCountrySurfaceArea(country.getSurfaceArea());
            Set<CountryLanguage> countryLanguages = country.getLanguages();
            Set<Language> languages = countryLanguages.stream().map(cl -> { Language language = new Language();
                language.setLanguage(cl.getLanguage());
                language.setOfficial(cl.getOfficial());
                language.setPercentage(cl.getPercentage());
                return language; }).collect(Collectors.toSet());
            res.setLanguages(languages);
            return res; }).collect(Collectors.toList());
    }

    public void pushToRedis(List<CityCountry> data) {
        try (StatefulRedisConnection<String, String> connection = redisClient.connect()) {
            RedisStringCommands<String, String> sync = connection.sync();
            for (CityCountry cc : data) {
                sync.set(String.valueOf(cc.getId()), mapper.writeValueAsString(cc));
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public RedisClient getRedisClient() {
        return redisClient;
    }

    public ObjectMapper getMapper() {
        return mapper;
    }

    public CityDAO getCityDAO() {
        return cityDAO;
    }

    public void shutdown() {
        sessionFactory.close();
        redisClient.shutdown();
    }
}

