package kz.janapost.scenariorunner.service;

import kz.janapost.scenariorunner.domain.Scenario;
import kz.janapost.scenariorunner.exception.NotFoundException;
import kz.janapost.scenariorunner.repository.ScenarioRepository;
import kz.janapost.scenariorunner.repository.StepRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScenarioService {

    private final ScenarioRepository scenarioRepository;
    private final StepRepository stepRepository;

    public List<Scenario> findAll() {
        return scenarioRepository.findAll();
    }

    public Scenario findById(String id) {
        return scenarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Scenario not found: " + id));
    }

    public Scenario create(Scenario scenario) {
        Instant now = Instant.now();
        scenario.setId(null);
        scenario.setCreatedAt(now);
        scenario.setUpdatedAt(now);
        return scenarioRepository.save(scenario);
    }

    public Scenario update(String id, Scenario changes) {
        Scenario existing = findById(id);
        existing.setName(changes.getName());
        existing.setDescription(changes.getDescription());
        existing.setUpdatedAt(Instant.now());
        return scenarioRepository.save(existing);
    }

    public void delete(String id) {
        findById(id);
        stepRepository.deleteByScenarioId(id);
        scenarioRepository.deleteById(id);
    }
}
