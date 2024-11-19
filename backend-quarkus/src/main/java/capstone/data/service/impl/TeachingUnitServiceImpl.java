package capstone.data.service.impl;

import capstone.controller.credentials.TeachingUnitCredentials;
import capstone.core.teachingunit.TeachingUnit;
import capstone.core.user.Teacher;
import capstone.core.user.Users;
import capstone.core.util.Constant;
import capstone.data.repository.TeachingUnitRepository;
import capstone.data.repository.UsersRepository;
import capstone.data.service.TeachingUnitService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Path;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;

@Slf4j
@Path("/user")
public class TeachingUnitServiceImpl implements TeachingUnitService {
    private TeachingUnitRepository teachingUnitRepository;

    /**
     * Constructor of a UserServiceImpl
     * @param teachingUnitRepository teachingUnitRepository field
     */
    public TeachingUnitServiceImpl(TeachingUnitRepository teachingUnitRepository){
        this.teachingUnitRepository = teachingUnitRepository;
        for (int i = 1 ; i <= 5 ; i++) {
            teachingUnitRepository.save(new TeachingUnit("X2272"+i,"intitulé"+i));
        }
    }
    @Override
    public Boolean isInRepository(String code) {
        return teachingUnitRepository.findByCode(code) != null;
    }

    @Override
    public TeachingUnit saveTeachingUnit(TeachingUnitCredentials teachingUnit) {
        TeachingUnit teachingUnitToSave = new TeachingUnit(teachingUnit.getCode(),teachingUnit.getName());
        return teachingUnitRepository.save(teachingUnitToSave);
    }

    @Override
    public Collection<TeachingUnit> findAll() {
        return teachingUnitRepository.findAll();
    }

    @Override
    public TeachingUnit findByCode(String code) {
        return teachingUnitRepository.findByCode(code);
    }

    @Override
    public Collection<Users> getUsers(String code) {
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);
        if(teachingUnit != null) {
            return teachingUnit.getUsers();
        }
        return null;
    }

    @Override
    public Boolean renameTeachingUnit(String code, String newName) {
        TeachingUnit teachingUnit = teachingUnitRepository.findByCode(code);
        if(teachingUnit != null) {
            teachingUnit.setName(newName);
            teachingUnitRepository.save(teachingUnit);
            return true;
        }
        return false;
    }
}
