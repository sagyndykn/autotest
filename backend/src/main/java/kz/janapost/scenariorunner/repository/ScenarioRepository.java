package kz.janapost.scenariorunner.repository;

import kz.janapost.scenariorunner.domain.Scenario;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ScenarioRepository extends MongoRepository<Scenario, String> {
}
