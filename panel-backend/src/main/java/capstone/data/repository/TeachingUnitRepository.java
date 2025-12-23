package capstone.data.repository;

import capstone.core.entity.teachingunit.TeachingUnit;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TeachingUnitRepository implements PanacheRepositoryBase<TeachingUnit, String> {
    /**
     * Find a teaching unit by his code
     * @param code teaching unit to be find in repository
     * @return the teaching unit found, null if none
     */
    public TeachingUnit findByCode(String code) {
        return find("code", code).firstResult();
    }
}
