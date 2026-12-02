package kz.janapost.autotest.repository;

import kz.janapost.autotest.domain.Scenario;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ScenarioRepository extends MongoRepository<Scenario, String> {
}
