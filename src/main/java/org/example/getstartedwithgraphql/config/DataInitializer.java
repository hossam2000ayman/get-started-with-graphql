package org.example.getstartedwithgraphql.config;

import org.example.getstartedwithgraphql.domain.Author;
import org.example.getstartedwithgraphql.domain.Book;
import org.example.getstartedwithgraphql.domain.Rating;
import org.example.getstartedwithgraphql.repository.AuthorRepository;
import org.example.getstartedwithgraphql.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner initData(AuthorRepository authorRepository, BookRepository bookRepository) {
        return args -> {
            Author a1 = new Author("Martin", "Fowler");
            Author a2 = new Author("Joshua", "Bloch");

            authorRepository.save(a1);
            authorRepository.save(a2);

            bookRepository.save(new Book("Refactoring", 450, Rating.FIVE_STAR, a1));
            bookRepository.save(new Book("Patterns of Enterprise Application Architecture", 560, Rating.FOUR_STAR, a1));
            bookRepository.save(new Book("Effective Java", 420, Rating.FIVE_STAR, a2));
        };
    }
}
