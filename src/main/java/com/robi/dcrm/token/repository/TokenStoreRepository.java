package com.robi.dcrm.token.repository;

import com.robi.dcrm.token.entity.DistributedTokenStore;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface TokenStoreRepository extends JpaRepository<DistributedTokenStore, String> {
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM DistributedTokenStore t WHERE t.id = :id")
    Optional<DistributedTokenStore> findByIdForUpdate(String id);
}
