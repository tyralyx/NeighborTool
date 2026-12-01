package com.dailylife.neighbortool.repository;

import com.dailylife.neighbortool.domain.Neighbor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface NeighborRepository extends JpaRepository<Neighbor, UUID> {

    Optional<Neighbor> findByHandle(String handle);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT n FROM Neighbor n WHERE n.handle = :handle")
    Optional<Neighbor> findByHandleForUpdate(@Param("handle") String handle);
}