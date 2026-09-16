package kz.janapost.scenariorunner.repository;

import kz.janapost.scenariorunner.domain.Integration;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IntegrationRepository extends MongoRepository<Integration, String> {
}
