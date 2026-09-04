package kz.janapost.scenariorunner.repository;

import kz.janapost.scenariorunner.domain.Step;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StepRepository extends MongoRepository<Step, String> {

    List<Step> findByScenarioIdOrderByOrderIndexAsc(String scenarioId);

    long deleteByScenarioId(String scenarioId);
}
