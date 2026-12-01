package com.dailylife.neighbortool.repository;

import com.dailylife.neighbortool.domain.ToolItem;
import com.dailylife.neighbortool.domain.ToolStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ToolItemRepository extends JpaRepository<ToolItem, UUID> {

    Optional<ToolItem> findByToolCode(String toolCode);

    List<ToolItem> findAllByStatus(ToolStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM ToolItem t WHERE t.toolCode = :toolCode")
    Optional<ToolItem> findByToolCodeForUpdate(@Param("toolCode") String toolCode);
}