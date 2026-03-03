package com.jobconnect.repository;

import com.jobconnect.entity.Jobs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface JobsRepository extends JpaRepository<Jobs, Long> {
    List<Jobs> findByPostedBy_Id(Long userId);
}
