package com.internship.backend.controller;

import com.internship.backend.entity.Internship;
import com.internship.backend.repository.InternshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/internship")
public class InternshipController {

    @Autowired
    private InternshipRepository internshipRepository;

    // 发布实习岗位
    @PostMapping("/publish")
    public Map<String, Object> publish(@RequestBody Internship internship) {
        Map<String, Object> result = new HashMap<>();

        // 补全字段
        internship.setCreateTime(LocalDateTime.now());
        internship.setUpdateTime(LocalDateTime.now());
        if (internship.getStatus() == null) {
            internship.setStatus(0); // 默认招聘中
        }

        Internship saved = internshipRepository.save(internship);

        result.put("code", 200);
        result.put("message", "发布成功");
        result.put("data", saved);
        return result;
    }

    // 查询所有岗位（招聘中）
    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        List<Internship> list = internshipRepository.findByStatus(0);
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    // 根据ID查询岗位详情
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        return internshipRepository.findById(id)
                .map(internship -> {
                    result.put("code", 200);
                    result.put("data", internship);
                    return result;
                })
                .orElseGet(() -> {
                    result.put("code", 404);
                    result.put("message", "岗位不存在");
                    return result;
                });
    }

    // 更新岗位信息
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody Internship internship) {
        Map<String, Object> result = new HashMap<>();

        if (!internshipRepository.existsById(internship.getId())) {
            result.put("code", 404);
            result.put("message", "岗位不存在");
            return result;
        }

        internship.setUpdateTime(LocalDateTime.now());
        Internship updated = internshipRepository.save(internship);

        result.put("code", 200);
        result.put("message", "更新成功");
        result.put("data", updated);
        return result;
    }

    // 下架岗位
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        if (!internshipRepository.existsById(id)) {
            result.put("code", 404);
            result.put("message", "岗位不存在");
            return result;
        }

        internshipRepository.deleteById(id);
        result.put("code", 200);
        result.put("message", "下架成功");
        return result;
    }
}