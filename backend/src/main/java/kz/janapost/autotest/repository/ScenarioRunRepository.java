package kz.janapost.autotest.repository;

import kz.janapost.autotest.domain.ScenarioRun;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ScenarioRunRepository extends MongoRepository<ScenarioRun, String> {

    List<ScenarioRun> findAllByOrderByStartedAtDesc(Pageable pageable);
}
