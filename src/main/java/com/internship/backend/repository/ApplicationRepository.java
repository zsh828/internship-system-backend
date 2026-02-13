package com.internship.backend.repository;

import com.internship.backend.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // 根据学生ID查询所有申请
    List<Application> findByStudentId(Long studentId);

    // 根据岗位ID查询所有申请（企业查看谁投了）
    List<Application> findByInternshipId(Long internshipId);

    // 根据状态查询申请
    List<Application> findByStatus(Integer status);

    // 查询学生是否已经申请过某个岗位（防止重复申请）
    Optional<Application> findByInternshipIdAndStudentId(Long internshipId, Long studentId);

    // 企业端：查询自己发布的岗位收到的所有申请（需要联表，稍后实现）
}