package kz.janapost.autotest.repository;

import kz.janapost.autotest.domain.Integration;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IntegrationRepository extends MongoRepository<Integration, String> {
}
