package org.example.getstartedwithgraphql.controller;

import org.example.getstartedwithgraphql.domain.Author;
import org.example.getstartedwithgraphql.domain.Book;
import org.example.getstartedwithgraphql.domain.Rating;
import org.example.getstartedwithgraphql.dto.*;
import org.example.getstartedwithgraphql.repository.AuthorRepository;
import org.example.getstartedwithgraphql.repository.BookRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class BookGraphQlController {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    // emit events for subscriptions
    private final Sinks.Many<Book> bookAddedSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<Book> bookUpdatedSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<String> bookDeletedSink = Sinks.many().multicast().onBackpressureBuffer();


    public BookGraphQlController(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    // -------------- QUERIES -----------------
    @QueryMapping
    public List<Book> allBooks(
            @Argument BookFilter filter,
            @Argument Pagination pagination,
            @Argument BookSort sort
    ) {
        List<Book> books = bookRepository.findAll();
        // Apply in-memory filtering for demo.
        if (filter != null) {
            books = applyFilter(books, filter);
        }

        if (sort != null) {
            books = applySort(books, sort);
        }

        if (pagination != null) {
            books = applyPagination(books, pagination);
        }

        return books;
    }

    @QueryMapping
    public Book bookById(@Argument Long id) {
        return bookRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public List<Author> allAuthors() {
        return authorRepository.findAll();
    }

    @QueryMapping
    public Author authorById(@Argument Long id) {
        return authorRepository.findById(id).orElse(null);
    }


    // -------------- MUTATIONS -----------------

    @MutationMapping
    public Book createBook(@Argument CreateBookInput input) {
        Author author = authorRepository.findById(input.getAuthorId())
                .orElseThrow(() -> new RuntimeException("Author not found"));

        Book book = new Book(
                input.getTitle(),
                input.getPages(),
                input.getRating(),
                author
        );
        Book saved = bookRepository.save(book);
        bookAddedSink.tryEmitNext(saved);
        return saved;
    }

    @MutationMapping
    public Book updateBook(@Argument Long id, @Argument UpdateBookInput input) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (input.getTitle() != null) {
            book.setTitle(input.getTitle());
        }
        if (input.getPages() != null) {
            book.setPages(input.getPages());
        }
        if (input.getRating() != null) {
            book.setRating(input.getRating());
        }
        if (input.getAuthorId() != null) {
            Author author = authorRepository.findById(input.getAuthorId())
                    .orElseThrow(() -> new RuntimeException("Author not found"));
            book.setAuthor(author);
        }

        Book saved = bookRepository.save(book);
        bookUpdatedSink.tryEmitNext(saved);
        return saved;
    }

    @MutationMapping
    public Boolean deleteBook(@Argument Long id) {
        Optional<Book> bookOpt = bookRepository.findById(id);
        if (bookOpt.isEmpty()) {
            return false;
        }
        bookRepository.deleteById(id);
        bookDeletedSink.tryEmitNext(id.toString());
        return true;
    }

    @MutationMapping
    public Author createAuthor(@Argument CreateAuthorInput input) {
        Author author = new Author(input.getFirstName(), input.getLastName());
        return authorRepository.save(author);
    }

    @MutationMapping
    public Author updateAuthor(@Argument Long id, @Argument UpdateAuthorInput input) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found"));

        if (input.getFirstName() != null) {
            author.setFirstName(input.getFirstName());
        }
        if (input.getLastName() != null) {
            author.setLastName(input.getLastName());
        }

        return authorRepository.save(author);
    }

    @MutationMapping
    public Boolean deleteAuthor(@Argument Long id) {
        if (!authorRepository.existsById(id)) {
            return false;
        }
        authorRepository.deleteById(id);
        return true;
    }

    // -------------- SUBSCRIPTIONS -----------------
    @SubscriptionMapping
    public Flux<Book> bookAdded() {
        return bookAddedSink.asFlux();
    }

    @SubscriptionMapping
    public Flux<Book> bookUpdated() {
        return bookUpdatedSink.asFlux();
    }

    @SubscriptionMapping
    public Flux<String> bookDeleted() {
        // small delay just for demo smoothness
        return bookDeletedSink.asFlux().delayElements(Duration.ofMillis(10));
    }


    // -------------- Helpers: filter/sort/pagination -----------------

    private List<Book> applyFilter(List<Book> books, BookFilter filter) {
        return books.stream()
                .filter(b -> filter.getRating() == null || b.getRating() == filter.getRating())
                .filter(b -> filter.getMinPages() == null || (b.getPages() != null && b.getPages() >= filter.getMinPages()))
                .filter(b -> filter.getMaxPages() == null || (b.getPages() != null && b.getPages() <= filter.getMaxPages()))
                .filter(b -> {
                    if (filter.getTitleContains() == null || filter.getTitleContains().isBlank()) {
                        return true;
                    }
                    String title = b.getTitle() == null ? "" : b.getTitle();
                    return title.toLowerCase().contains(filter.getTitleContains().toLowerCase());
                })
                .collect(Collectors.toList());
    }

    private List<Book> applySort(List<Book> books, BookSort sort) {
        Comparator<Book> comparator;

        switch (sort.getField()) {
            case TITLE -> comparator = Comparator.comparing(
                    b -> Optional.ofNullable(b.getTitle()).orElse(""));
            case PAGES -> comparator = Comparator.comparing(
                    b -> Optional.ofNullable(b.getPages()).orElse(0));
            case RATING -> comparator = Comparator.comparing(
                    b -> Optional.ofNullable(b.getRating()).orElse(Rating.ONE_STAR));
            default -> comparator = (a, b) -> 0;
        }

        if (sort.getDirection() == SortDirection.DESC) {
            comparator = comparator.reversed();
        }

        return books.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    private List<Book> applyPagination(List<Book> books, Pagination pagination) {
        int page = Optional.ofNullable(pagination.getPage()).orElse(0);
        int size = Optional.ofNullable(pagination.getSize()).orElse(10);

        int fromIndex = page * size;
        if (fromIndex >= books.size()) {
            return List.of();
        }
        int toIndex = Math.min(fromIndex + size, books.size());
        return books.subList(fromIndex, toIndex);
    }
}
