package com.dfl.aihrsystem.consumer;

import com.dfl.aihrsystem.constant.ResumeConstant;
import com.dfl.aihrsystem.service.ResumeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

@Component
public class ResumeConsumer implements StreamListener<String, MapRecord<String, String, String>> {

    private static final Logger logger = LoggerFactory.getLogger(ResumeConsumer.class);

    private final ResumeService resumeService;
    private final StringRedisTemplate stringRedisTemplate;

    @Autowired
    public ResumeConsumer(ResumeService resumeService, StringRedisTemplate stringRedisTemplate) {
        this.resumeService = resumeService;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public void onMessage(MapRecord<String, String, String> message) {
        try {
            // 1. 读取 resumeId
            String resumeIdStr = message.getValue().get("resumeId");
            logger.info("Receive message: {}", message);
            if (resumeIdStr == null) {
                logger.warn("Received message without resumeId");
                return;
            }

            // 2. 转换为 Long
            Long resumeId = Long.parseLong(resumeIdStr);

            //3. 调用解析文本方法
            resumeService.parseResumeTextAndAnalyze(resumeId);
            // 4. 如果执行成功，ACK 消息
            stringRedisTemplate.opsForStream().acknowledge(
                    ResumeConstant.RESUME_STREAM_KEY,
                    ResumeConstant.RESUME_GROUP_NAME,
                    message.getId()
            );

            logger.info("Processed resume: {}", resumeId);
        } catch (Exception e) {
            // 5. 如果执行失败，不要 ACK，让任务重新处理
            logger.error("Failed to process resume message", e);
        }
    }
}
