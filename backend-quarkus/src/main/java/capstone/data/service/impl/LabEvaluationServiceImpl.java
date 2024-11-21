package capstone.data.service.impl;

import capstone.core.labevaluation.LabEvaluation;
import capstone.data.repository.LabEvaluationRepository;
import capstone.data.service.LabEvaluationService;
import jakarta.enterprise.context.ApplicationScoped;

import java.sql.Date;
import java.util.Optional;

@ApplicationScoped
public class LabEvaluationServiceImpl implements LabEvaluationService {
    private LabEvaluationRepository labEvaluationRepository;

    public LabEvaluationServiceImpl(LabEvaluationRepository labEvaluationRepository) {
        this.labEvaluationRepository = labEvaluationRepository;
    }

    @Override
    public Boolean renameLabEvaluation(Long id, String newName) {
        Optional<LabEvaluation> labEvaluationOptional = labEvaluationRepository.findById(id);
        if(labEvaluationOptional.isPresent()) {
            LabEvaluation labEvaluation = labEvaluationOptional.get();
            labEvaluation.setName(newName);
            labEvaluationRepository.save(labEvaluation);
            return true;
        }
        // TODO: throw exception
        return false;
    }

    @Override
    public Boolean updateLabEvaluationStartDate(Long id, Date newStartDate) {
        Optional<LabEvaluation> labEvaluationOptional = labEvaluationRepository.findById(id);
        if(labEvaluationOptional.isPresent()) {
            LabEvaluation labEvaluation = labEvaluationOptional.get();
            Date endDate = labEvaluation.getEndDate();
            // TODO: throw exception if its the case
            if(newStartDate.after(endDate)) {
                return false;
            } else {
                labEvaluation.setStartDate(newStartDate);
                labEvaluationRepository.save(labEvaluation);
                return true;
            }
        }
        // TODO: throw exception
        return false;
    }

    @Override
    public Boolean updateLabEvaluationEndDate(Long id, Date newEndDate) {
        Optional<LabEvaluation> labEvaluationOptional = labEvaluationRepository.findById(id);
        if(labEvaluationOptional.isPresent()) {
            LabEvaluation labEvaluation = labEvaluationOptional.get();
            Date startDate = labEvaluation.getStartDate();
            // TODO: throw exception if its the case
            if(newEndDate.before(startDate)) {
                return false;
            } else {
                labEvaluation.setEndDate(newEndDate);
                labEvaluationRepository.save(labEvaluation);
                return true;
            }
        }
        // TODO: throw exception
        return false;
    }
}
