package com.dfl.aihrsystem;

import com.dfl.aihrsystem.client.dto.ResumeAnalysisResponse;
import com.dfl.aihrsystem.entity.InterviewResumeAnalysis;
import com.dfl.aihrsystem.mapper.InterviewResumeAnalysisMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@SpringBootTest
class AiHrSystemApplicationTests {

    @Autowired
    private  InterviewResumeAnalysisMapper resumeAnalysisMapper;
    @Test
    void contextLoads() {
    }


    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    @GetMapping("/test")
    public void test(){
        List<Map<String,Object>> list =
                jdbcTemplate.queryForList("select * from interview_questions");

        System.out.println(list);
    }


    @Test
    public void testJson() throws JsonProcessingException {
        try {
            InterviewResumeAnalysis getAnalysis = resumeAnalysisMapper.selectByResumeId(6L);
            ObjectMapper mapper = new ObjectMapper();
            // 将 JSON 字符串转为 Java 对象
            ResumeAnalysisResponse analysisRes = mapper.readValue(getAnalysis.getAnalysisJson(), ResumeAnalysisResponse.class);
            System.out.println(analysisRes);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("json转换成分析结果类失败", e);
        }


    }
}
