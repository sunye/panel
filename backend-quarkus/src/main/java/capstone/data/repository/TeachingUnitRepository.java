package capstone.data.repository;

import capstone.core.entity.teachingunit.TeachingUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TeachingUnitRepository extends JpaRepository<TeachingUnit, String> {
    /**
     * Find a teaching unit by his code
     * @param code teaching unit to be find in repository
     * @return the teaching unit found, null if none
     */
    @Query("SELECT t FROM TeachingUnit t WHERE t.code=?1")
    TeachingUnit findByCode(String code);
}
