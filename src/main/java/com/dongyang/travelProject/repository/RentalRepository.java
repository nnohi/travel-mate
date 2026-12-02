package com.dongyang.travelProject.repository;

import com.dongyang.travelProject.entity.RentalEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface RentalRepository extends CrudRepository<RentalEntity, Long> {

    List<RentalEntity> findByMemberIdOrderByIdDesc(Long memberId);

    List<RentalEntity> findAllByOrderByIdDesc();

    @Query("SELECT COUNT(r) > 0 FROM RentalEntity r " +
            "WHERE r.carrierId = :carrierId " +
            "AND r.status NOT IN ('CANCELED', 'COMPLETED') " +
            "AND r.blockStart <= :blockEnd " +
            "AND r.blockEnd >= :blockStart")
    boolean existsOverlappingRental(@Param("carrierId") Long carrierId,
                                    @Param("blockStart") LocalDate blockStart,
                                    @Param("blockEnd") LocalDate blockEnd);
}