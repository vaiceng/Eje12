package com.example.Ej12.repository;

import com.example.Ej12.entity.Log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface LogRepository extends JpaRepository<Log, Long> {

    @Query("SELECT l FROM Log l WHERE l.application.id = :applicationId ORDER BY l.createdAt DESC")
    List<Log> findByApplicationId(@Param("applicationId") UUID applicationId);

    @Query("SELECT l FROM Log l WHERE l.application.id = :applicationId " +
           "AND l.createdAt >= :from AND l.createdAt <= :to " +
           "ORDER BY l.createdAt DESC")
    List<Log> findByApplicationIdAndDateRange(
            @Param("applicationId") UUID applicationId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}
