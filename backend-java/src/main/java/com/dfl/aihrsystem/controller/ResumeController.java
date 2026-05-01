package com.dfl.aihrsystem.controller;

import com.dfl.aihrsystem.common.ApiResponse;
import com.dfl.aihrsystem.vo.ResumeDetailVO;
import com.dfl.aihrsystem.vo.ResumeListItemVO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.dfl.aihrsystem.service.ResumeService;

import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }



    /**
     * 上传简历
     *
     * @param file 简历文件（支持PDF、DOCX、DOC、TXT、MD等）
     * @param userId 用户ID
     * @return 简历分析结果，包含评分和建议
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, Object>> upload(@RequestParam("file") MultipartFile file, @RequestParam("userId") Long userId) {
        Map<String, Object> result = resumeService.upload(file, userId);
        return ApiResponse.success(result);
    }

    /**
     * 获取所有简历列表
     */
    @GetMapping("")
    public ApiResponse<List<ResumeListItemVO>> getAllResumes() {
        List<ResumeListItemVO> resumes = resumeService.getAllResumes();
        return ApiResponse.success(resumes);
    }

    /**
     * 获取简历详情（包含分析历史）
     */
    @GetMapping("/{id}/detail")
    public ApiResponse<ResumeDetailVO> getResumeDetail(@PathVariable Long id) {
        ResumeDetailVO detail = resumeService.getResumeDetail(id);
        return ApiResponse.success(detail);
    }

    /**
     * 导出简历分析报告为PDF
     */
    @GetMapping("/{id}/export")
    public ResponseEntity<byte[]> exportAnalysisPdf(@PathVariable Long id) {
        byte[] pdfBytes = resumeService.exportAnalysisPdf(id);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", 
            URLEncoder.encode("resume-analysis.pdf", StandardCharsets.UTF_8));
        
        return ResponseEntity.ok()
            .headers(headers)
            .body(pdfBytes);
    }

    /**
     * 删除简历
     *
     * @param id 简历ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteResume(@PathVariable Long id) {
        resumeService.deleteResume(id);
        return ApiResponse.success();
    }

    /**
     * 分析简历（手动分析）
     * 失败后重试分析
     *
     * @param id 简历ID
     * @return 结果
     */
    @PostMapping("/{id}/reanalyze")
    public ApiResponse<Void> reanalyze(@PathVariable Long id) {
        resumeService.reanalyze(id);
        return ApiResponse.success();
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public ApiResponse<Map<String, String>> health() {
        Map<String, String> status = resumeService.health();
        return ApiResponse.success(status);
    }

}
