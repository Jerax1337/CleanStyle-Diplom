
package ru.drycleaning.drycleaning.repository;

import ru.drycleaning.drycleaning.entity.ReceptionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReceptionRecordRepository
        extends JpaRepository<ReceptionRecord, Long> {

    Optional<ReceptionRecord> findByOrderId(Long orderId);

    boolean existsByOrderId(Long orderId);
}
