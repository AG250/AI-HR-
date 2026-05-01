package com.dfl.aihrsystem.config;

import com.dfl.aihrsystem.constant.ResumeConstant;
import com.dfl.aihrsystem.consumer.ResumeConsumer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.StreamMessageListenerContainer.StreamMessageListenerContainerOptions;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class RedisStreamConfig {

    @Bean
    public StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamMessageListenerContainer(
            RedisConnectionFactory redisConnectionFactory, ResumeConsumer resumeConsumer) {
        
        // 创建固定线程池
        ExecutorService executor = Executors.newFixedThreadPool(5);
        
        // 配置 StreamMessageListenerContainer
        StreamMessageListenerContainerOptions<String, MapRecord<String, String, String>> options = 
                StreamMessageListenerContainerOptions.builder()
                        .batchSize(1)
                        .pollTimeout(Duration.ofSeconds(2))
                        .executor(executor)
                        .build();
        
        // 创建容器
        StreamMessageListenerContainer<String, MapRecord<String, String, String>> container = 
                StreamMessageListenerContainer.create(redisConnectionFactory, options);
        
        // 注册消费者
        container.receive(
                Consumer.from(ResumeConstant.RESUME_GROUP_NAME, "worker-1"),
                StreamOffset.create(ResumeConstant.RESUME_STREAM_KEY, ReadOffset.lastConsumed()),
                resumeConsumer
        );
        
        // 启动容器
        container.start();
        
        return container;
    }
}
