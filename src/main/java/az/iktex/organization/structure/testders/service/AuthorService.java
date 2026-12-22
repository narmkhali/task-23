package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Author;
import az.iktex.organization.structure.testders.entity.AuthorBook;
import az.iktex.organization.structure.testders.entity.Book;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.exception.AlreadyExistsException;
import az.iktex.organization.structure.testders.exception.NotFoundException;
import az.iktex.organization.structure.testders.mapper.AuthorMapper;
import az.iktex.organization.structure.testders.mapper.BookMapper;
import az.iktex.organization.structure.testders.repository.AuthorRepository;
import az.iktex.organization.structure.testders.request.AuthorRequest;
import az.iktex.organization.structure.testders.response.AuthorResponse;
import az.iktex.organization.structure.testders.response.BookResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;
    private final BookMapper bookMapper;

    @Transactional(propagation = Propagation.REQUIRED)
    public AuthorResponse create(AuthorRequest request) {
        if (authorRepository.existsByNameAndSurname(request.name(), request.surname())) {
            throw new AlreadyExistsException(ErrorCode.AUTHOR_ALREADY_EXISTS, request.name(), request.surname());
        }
        Author author = authorRepository.save(authorMapper.toEntity(request));
        return authorMapper.toResponse(author);
    }

    public AuthorResponse getById(Long id) {
        return authorMapper.toResponse(findAuthor(id));
    }

    public List<AuthorResponse> getAll(String country) {
        List<Author> authors = country == null
                ? authorRepository.findAll()
                : authorRepository.findAllByCountry(country);
        return authorMapper.toResponseList(authors);
    }

    public List<AuthorResponse> getAllWithoutBooks() {
        return authorMapper.toResponseList(authorRepository.findAllWithoutBooks());
    }

    public List<BookResponse> getBooks(Long authorId) {
        // JPQL yox, kolleksiya oxunur ki, collection cache işləsin. Birinci dəfə SELECT-lər gedir, sonra hamısı cache-dən gəlir
        List<Book> books = findAuthor(authorId).getAuthorBooks().stream()
                .map(AuthorBook::getBook)
                .toList();
        return bookMapper.toResponseList(books);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = findAuthor(id);
        if (authorRepository.existsByNameAndSurnameAndIdNot(request.name(), request.surname(), id)) {
            throw new AlreadyExistsException(ErrorCode.AUTHOR_ALREADY_EXISTS, request.name(), request.surname());
        }
        authorMapper.updateEntity(request, author);
        return authorMapper.toResponse(author);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void delete(Long id) {
        // cascade yalnız author_book sətirlərini silir, kitablar qalır
        authorRepository.delete(findAuthor(id));
    }

    private Author findAuthor(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.AUTHOR_NOT_FOUND, id));
    }
}
