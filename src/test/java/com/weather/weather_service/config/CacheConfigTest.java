package com.weather.weather_service.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = CacheConfig.class)
public
class CacheConfigTest {

    @Autowired
    private CacheConfig cacheConfig;

    @Test
    void testBeanCreation() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        assertNotNull(cacheManager);
        assertTrue(cacheManager instanceof ConcurrentMapCacheManager);
    }

    @Test
    void testNotNull() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        assertNotNull(cacheManager);
    }

    @Test
    void testType() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        assertTrue(cacheManager instanceof ConcurrentMapCacheManager);
    }

    @Test
    void testWeatherCacheExists() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        assertNotNull(weatherCache);
        assertEquals("weather", weatherCache.getName());
    }

    @Test
    void testWeatherCacheOperations() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        String key = "testKey";
        String value = "testValue";
        weatherCache.put(key, value);
        Cache.ValueWrapper retrievedValue = weatherCache.get(key);
        assertNotNull(retrievedValue);
        assertEquals(value, retrievedValue.get());
    }

    @Test
    void testWeatherCacheEviction() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        String key = "testKey";
        String value = "testValue";
        weatherCache.put(key, value);
        weatherCache.evict(key);
        Cache.ValueWrapper retrievedValue = weatherCache.get(key);
        assertNull(retrievedValue);
    }

    @Test
    void testWeatherCacheClear() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        String key1 = "testKey1";
        String key2 = "testKey2";
        String value = "testValue";
        weatherCache.put(key1, value);
        weatherCache.put(key2, value);
        weatherCache.clear();
        assertNull(weatherCache.get(key1));
        assertNull(weatherCache.get(key2));
    }

    @Test
    void testWeatherCacheMultipleValues() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        String key1 = "key1";
        String key2 = "key2";
        String value1 = "value1";
        String value2 = "value2";
        weatherCache.put(key1, value1);
        weatherCache.put(key2, value2);
        assertEquals(value1, weatherCache.get(key1).get());
        assertEquals(value2, weatherCache.get(key2).get());
    }

    @Test
    void testWeatherCacheNullValue() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        String key = "testKey";
        weatherCache.put(key, null);
        Cache.ValueWrapper retrievedValue = weatherCache.get(key);
        assertNotNull(retrievedValue);
        assertNull(retrievedValue.get());
    }

    @Test
    void testWeatherCacheNonExistentKey() {

        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        String nonExistentKey = "nonExistentKey";
        Cache.ValueWrapper retrievedValue = weatherCache.get(nonExistentKey);
        assertNull(retrievedValue);
    }

    @Test
    void testWeatherCacheValueUpdate() {

        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        String key = "testKey";
        String initialValue = "initialValue";
        String updatedValue = "updatedValue";
        weatherCache.put(key, initialValue);
        weatherCache.put(key, updatedValue);
        assertEquals(updatedValue, weatherCache.get(key).get());
    }

    @Test
    void testWeatherCacheWithComplexObject() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        String key = "complexKey";
        Object complexValue = new Object() {
            @Override
            public String toString() {
                return "complexObject";
            }
        };
        weatherCache.put(key, complexValue);
        Cache.ValueWrapper retrievedValue = weatherCache.get(key);
        assertNotNull(retrievedValue);
        assertEquals(complexValue, retrievedValue.get());
    }

    @Test
    void testWeatherCacheWithNumericKey() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        Integer numericKey = 123;
        String value = "numericKeyValue";
        weatherCache.put(numericKey, value);
        Cache.ValueWrapper retrievedValue = weatherCache.get(numericKey);
        assertNotNull(retrievedValue);
        assertEquals(value, retrievedValue.get());
    }

    @Test
    void testWeatherCacheWithBooleanValue() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        String key = "booleanKey";
        Boolean booleanValue = true;
        weatherCache.put(key, booleanValue);
        Cache.ValueWrapper retrievedValue = weatherCache.get(key);
        assertNotNull(retrievedValue);
        assertEquals(booleanValue, retrievedValue.get());
    }

    @Test
    void testWeatherCacheWithDoubleValue() {
        CacheManager cacheManager = cacheConfig.cacheManager();
        Cache weatherCache = cacheManager.getCache("weather");
        String key = "doubleKey";
        Double doubleValue = 25.5;
        weatherCache.put(key, doubleValue);
        Cache.ValueWrapper retrievedValue = weatherCache.get(key);
        assertNotNull(retrievedValue);
        assertEquals(doubleValue, retrievedValue.get());
    }
} 