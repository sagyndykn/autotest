package kz.janapost.authservice.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * An operator account. This service owns the only copy of {@link #passwordHash} —
 * other services never see or store a password, only the JWT this service issues.
 */
@Data
@Document(collection = "users")
public class User {

    @Id
    private String id;

    @Indexed(unique = true)
    private String jpid;

    private String passwordHash;
}
