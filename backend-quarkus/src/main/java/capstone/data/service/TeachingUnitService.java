package capstone.data.service;

import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.core.labevaluation.LabEvaluation;
import capstone.core.teachingunit.TeachingUnit;
import capstone.core.user.Users;

import java.util.Collection;

public interface TeachingUnitService {

    Boolean isInRepository(String code);

    TeachingUnit saveTeachingUnit(TeachingUnitCredentials teachingUnit);

    Collection<TeachingUnit> findAll();

    TeachingUnit findByCode(String code);
    Collection<Users> getUsers(String code);

    Boolean renameTeachingUnit(String code, String newName);

    Boolean addLabEvaluation(String code, LabEvaluationCredentials labEvaluationCredentials);

    Collection<LabEvaluation> findAllLabEvaluations(String code);

}
