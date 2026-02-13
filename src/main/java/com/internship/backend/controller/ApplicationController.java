package com.internship.backend.controller;

import com.internship.backend.entity.Application;
import com.internship.backend.repository.ApplicationRepository;
import com.internship.backend.repository.InternshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/application")
public class ApplicationController {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    // 学生：申请实习
    @PostMapping("/apply")
    public Map<String, Object> apply(@RequestBody Application application) {
        Map<String, Object> result = new HashMap<>();

        // 检查岗位是否存在
        if (!internshipRepository.existsById(application.getInternshipId())) {
            result.put("code", 404);
            result.put("message", "岗位不存在");
            return result;
        }

        // 检查是否已经申请过
        if (applicationRepository.findByInternshipIdAndStudentId(
                application.getInternshipId(), application.getStudentId()).isPresent()) {
            result.put("code", 400);
            result.put("message", "您已经申请过该岗位");
            return result;
        }

        // 补全字段
        application.setStatus(0); // 默认待审核
        application.setCreateTime(LocalDateTime.now());
        application.setUpdateTime(LocalDateTime.now());

        Application saved = applicationRepository.save(application);

        result.put("code", 200);
        result.put("message", "申请成功");
        result.put("data", saved);
        return result;
    }

    // 学生：查看我的申请列表
    @GetMapping("/student/{studentId}")
    public Map<String, Object> getByStudent(@PathVariable Long studentId) {
        Map<String, Object> result = new HashMap<>();
        List<Application> list = applicationRepository.findByStudentId(studentId);
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    // 学生：取消申请
    @PutMapping("/cancel/{id}")
    public Map<String, Object> cancel(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        return applicationRepository.findById(id)
                .map(application -> {
                    application.setStatus(3); // 已取消
                    application.setUpdateTime(LocalDateTime.now());
                    applicationRepository.save(application);
                    result.put("code", 200);
                    result.put("message", "取消成功");
                    return result;
                })
                .orElseGet(() -> {
                    result.put("code", 404);
                    result.put("message", "申请记录不存在");
                    return result;
                });
    }

    // 企业：查看某个岗位的所有申请
    @GetMapping("/internship/{internshipId}")
    public Map<String, Object> getByInternship(@PathVariable Long internshipId) {
        Map<String, Object> result = new HashMap<>();

        // 检查岗位是否存在
        if (!internshipRepository.existsById(internshipId)) {
            result.put("code", 404);
            result.put("message", "岗位不存在");
            return result;
        }

        List<Application> list = applicationRepository.findByInternshipId(internshipId);
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    // 企业：审核申请（通过/拒绝）
    @PutMapping("/review")
    public Map<String, Object> review(@RequestBody Map<String, Object> reviewRequest) {
        Map<String, Object> result = new HashMap<>();

        Long id = Long.valueOf(reviewRequest.get("id").toString());
        Integer status = Integer.valueOf(reviewRequest.get("status").toString());
        String feedback = (String) reviewRequest.get("feedback");

        return applicationRepository.findById(id)
                .map(application -> {
                    application.setStatus(status); // 1-通过, 2-拒绝
                    application.setFeedback(feedback);
                    application.setUpdateTime(LocalDateTime.now());
                    applicationRepository.save(application);
                    result.put("code", 200);
                    result.put("message", status == 1 ? "已通过" : "已拒绝");
                    return result;
                })
                .orElseGet(() -> {
                    result.put("code", 404);
                    result.put("message", "申请记录不存在");
                    return result;
                });
    }
}