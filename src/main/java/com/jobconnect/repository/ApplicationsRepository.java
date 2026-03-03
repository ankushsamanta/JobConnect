package com.jobconnect.repository;

import com.jobconnect.entity.Applications;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationsRepository extends JpaRepository<Applications, Long> {

    boolean existsByUser_IdAndJob_Id(Long userId, Long jobId);

//    @Query("SELECT COUNT(a) > 0 FROM Applications a WHERE a.user.id = :userId AND a.job.id = :jobId")
//    boolean existsByUserIdAndJobId(@Param("userId") Long userId, @Param("jobId") Long jobId);

    List<Applications> findByUser_Id(Long userId);

    List<Applications> findByJob_Id(Long jobId);
}
