package kz.janapost.scenariorunner.service;

import kz.janapost.scenariorunner.domain.Step;
import kz.janapost.scenariorunner.exception.NotFoundException;
import kz.janapost.scenariorunner.repository.StepRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StepService {

    private final StepRepository stepRepository;
    private final ScenarioService scenarioService;

    public List<Step> findByScenario(String scenarioId) {
        scenarioService.findById(scenarioId);
        return stepRepository.findByScenarioIdOrderByOrderIndexAsc(scenarioId);
    }

    public Step findById(String id) {
        return stepRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Step not found: " + id));
    }

    public Step create(String scenarioId, Step step) {
        scenarioService.findById(scenarioId);

        Instant now = Instant.now();
        step.setId(null);
        step.setScenarioId(scenarioId);
        if (step.getOrderIndex() == 0) {
            step.setOrderIndex(nextOrderIndex(scenarioId));
        }
        step.setCreatedAt(now);
        step.setUpdatedAt(now);
        return stepRepository.save(step);
    }

    public Step update(String id, Step changes) {
        Step existing = findById(id);
        existing.setName(changes.getName());
        existing.setDescription(changes.getDescription());
        existing.setOrderIndex(changes.getOrderIndex());
        existing.setActive(changes.isActive());
        existing.setType(changes.getType());
        existing.setRequest(changes.getRequest());
        existing.setValidationRules(changes.getValidationRules());
        existing.setUpdatedAt(Instant.now());
        return stepRepository.save(existing);
    }

    public void delete(String id) {
        Step step = findById(id);
        stepRepository.deleteById(step.getId());
    }

    private int nextOrderIndex(String scenarioId) {
        return stepRepository.findByScenarioIdOrderByOrderIndexAsc(scenarioId).size();
    }
}
