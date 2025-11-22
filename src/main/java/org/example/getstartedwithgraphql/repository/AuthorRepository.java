package org.example.getstartedwithgraphql.repository;

import org.example.getstartedwithgraphql.domain.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}
