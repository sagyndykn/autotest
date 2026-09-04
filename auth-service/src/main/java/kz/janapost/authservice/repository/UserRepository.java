package kz.janapost.authservice.repository;

import kz.janapost.authservice.domain.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByJpid(String jpid);
}
