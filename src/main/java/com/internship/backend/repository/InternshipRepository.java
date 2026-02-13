package com.internship.backend.repository;

import com.internship.backend.entity.Internship;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InternshipRepository extends JpaRepository<Internship, Long> {

    // 根据发布人ID查询
    List<Internship> findByPublisherId(Long publisherId);

    // 根据状态查询
    List<Internship> findByStatus(Integer status);

    // 根据企业名称模糊查询
    List<Internship> findByCompanyContaining(String company);

    // 根据地点模糊查询
    List<Internship> findByLocationContaining(String location);
}