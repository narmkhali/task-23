package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Author;
import az.iktex.organization.structure.testders.entity.AuthorBook;
import az.iktex.organization.structure.testders.entity.Book;
import az.iktex.organization.structure.testders.mapper.BookMapper;
import az.iktex.organization.structure.testders.repository.AuthorBookRepository;
import az.iktex.organization.structure.testders.repository.AuthorRepository;
import az.iktex.organization.structure.testders.repository.BookRepository;
import az.iktex.organization.structure.testders.request.BookRequest;
import az.iktex.organization.structure.testders.response.BookResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final AuthorBookRepository authorBookRepository;
    private final BookMapper bookMapper;

    @Transactional(propagation = Propagation.REQUIRED)
    public BookResponse create(BookRequest request) {
        if (bookRepository.existsByTitle(request.title())) {
            throw new IllegalStateException("Bu adda kitab var: " + request.title());
        }
        Book book = bookRepository.save(bookMapper.toEntity(request));
        return bookMapper.toResponse(book);
    }

    public BookResponse getById(Long id) {
        return bookMapper.toDetailResponse(findBookWithAuthors(id));
    }

    public List<BookResponse> getAll(String title) {
        List<Book> books = title == null
                ? bookRepository.findAll()
                : bookRepository.findAllByTitleContainingIgnoreCase(title);
        return bookMapper.toResponseList(books);
    }

    public List<BookResponse> getAllCheaperThan(BigDecimal price) {
        return bookMapper.toResponseList(bookRepository.findAllByPriceLessThanEqualOrderByPriceAsc(price));
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public BookResponse update(Long id, BookRequest request) {
        Book book = findBook(id);
        if (bookRepository.existsByTitleAndIdNot(request.title(), id)) {
            throw new IllegalStateException("Bu adda başqa kitab var: " + request.title());
        }
        bookMapper.updateEntity(request, book);
        return bookMapper.toResponse(book);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void delete(Long id) {
        bookRepository.delete(findBook(id));
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public BookResponse addAuthor(Long bookId, Long authorId) {
        Book book = findBookWithAuthors(bookId);
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Müəllif tapılmadı: " + authorId));
        if (authorBookRepository.existsByAuthorIdAndBookId(authorId, bookId)) {
            throw new IllegalStateException("Bu müəllif artıq kitaba bağlıdır: " + authorId);
        }
        AuthorBook authorBook = new AuthorBook();
        authorBook.setAuthor(author);
        authorBook.setBook(book);
        authorBookRepository.save(authorBook);
        book.getAuthorBooks().add(authorBook);
        return bookMapper.toDetailResponse(book);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void removeAuthor(Long bookId, Long authorId) {
        int deleted = authorBookRepository.deleteLink(authorId, bookId);
        if (deleted == 0) {
            throw new EntityNotFoundException("Bu müəllif kitaba bağlı deyil: " + authorId);
        }
    }

    private Book findBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kitab tapılmadı: " + id));
    }

    private Book findBookWithAuthors(Long id) {
        return bookRepository.findByIdWithAuthors(id)
                .orElseThrow(() -> new EntityNotFoundException("Kitab tapılmadı: " + id));
    }
}
