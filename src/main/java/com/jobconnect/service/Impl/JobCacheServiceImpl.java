package com.jobconnect.service.Impl;

import com.jobconnect.dto.JobResponseDTO;
import com.jobconnect.entity.Jobs;
import com.jobconnect.service.JobCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.List;

@Service
@Slf4j
public class JobCacheServiceImpl implements JobCacheService {


    @Autowired
    private RedisTemplate<String, Object> redisTemplate;


    @Override
    public List<JobResponseDTO> getAllJobsFromCache() {
        Object cached = redisTemplate.opsForValue().get("jobs:all");

        if (cached != null) {
            log.info("Jobs fetched from Redis cache");
            return (List<JobResponseDTO>) cached;
        }
        log.info("Jobs cache miss");
        return null;
    }


    @Override
    public void saveAllJobsToCache(List<JobResponseDTO> jobs) {
        redisTemplate.opsForValue().set("jobs:all", jobs, Duration.ofMinutes(20));

        log.info("Jobs saved to Redis cache");
    }


    @Override
    public void deleteAllJobsCache() {
        redisTemplate.delete("jobs:all");
        log.info("Jobs cache temporary deleted");
    }
}
