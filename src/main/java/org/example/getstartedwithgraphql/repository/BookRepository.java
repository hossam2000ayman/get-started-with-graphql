package org.example.getstartedwithgraphql.repository;

import org.example.getstartedwithgraphql.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}
