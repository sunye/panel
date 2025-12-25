package capstone.core.service;

import capstone.controller.credentials.LabEvaluationCredentials;
import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.core.entity.labevaluation.LabEvaluation;
import capstone.core.entity.teachingunit.TeachingUnit;
import capstone.core.entity.user.Users;
import capstone.core.service.exception.teachingunit.TeachingUnitAlreadyExistsException;
import capstone.core.service.exception.teachingunit.TeachingUnitNotFoundException;

import java.util.Collection;

public interface TeachingUnitService {

    /**
     * Determine whether there is a teaching unit corresponding to the code
     * @param code, the code of the teaching unit
     * @return true if there is a teaching unit corresponding to the code, false otherwise
     */
    Boolean exists(String code);


    /**
     * Create a teaching unit with the given credentials.
     * @param teachingUnit, the teaching unit credentials
     * @throws TeachingUnitAlreadyExistsException if there is already a teaching unit corresponding to the given code
     */
    void saveTeachingUnit(TeachingUnitCredentials teachingUnit);

    /**
     * Retrieve all the teaching units in the repository
     * @return A list composed of the teaching units of the repository
     */
    Collection<TeachingUnit> findAll();

    /**
     * Retrieve the teaching units corresponding to the code
     * @param code, the code of the teaching unit
     * @return the teaching units corresponding to the code
     * @throws TeachingUnitNotFoundException if code does not correspond to any teaching unit
     */
    TeachingUnit findByCode(String code);


    /**
     * Retrieve all users present in the teaching unit
     * @param code, the code f the teaching unit
     * @return all users present in the teaching unit
     * @throws TeachingUnitNotFoundException if code does not correspond to any teaching unit
     */
    Collection<Users> getUsers(String code);

    /**
     * Rename the teaching unit corresponding to the code
     * @param code, code of the teaching unit
     * @param newName, new name of the teaching unit
     * @throws TeachingUnitNotFoundException if code does not correspond to any teaching unit
     */
    void renameTeachingUnit(String code, String newName);

    /**
     * Add a lab evaluation given its credentials in a teaching unit
     * @param code, the code of the teaching unit
     * @param labEvaluationCredentials, credentials of the lab evaluation
     * @throws TeachingUnitNotFoundException if code does not correspond to any teaching unit
     */
    void addLabEvaluation(String code, LabEvaluationCredentials labEvaluationCredentials);

    /**
     * Retrieve all lab evaluations present in the teaching unit
     * @param code, the code of the teaching unit
     * @return all lab evaluations present in the teaching unit
     * @throws TeachingUnitNotFoundException if code does not correspond to any teaching unit
     */
    Collection<LabEvaluation> findAllLabEvaluations(String code);

}
