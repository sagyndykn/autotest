package kz.janapost.scenariorunner.repository;

import kz.janapost.scenariorunner.domain.ScenarioRun;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ScenarioRunRepository extends MongoRepository<ScenarioRun, String> {

    List<ScenarioRun> findAllByOrderByStartedAtDesc(Pageable pageable);
}
