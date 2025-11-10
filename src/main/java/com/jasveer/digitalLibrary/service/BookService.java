package com.jasveer.digitalLibrary.service;


import com.jasveer.digitalLibrary.dto.BookDTO;
import com.jasveer.digitalLibrary.entity.Book;
import com.jasveer.digitalLibrary.mapper.BookMapper;
import com.jasveer.digitalLibrary.repository.jpa.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public List<BookDTO> getAll() {
        return bookMapper.toDtoList(bookRepository.findAll());
    }

    public BookDTO getById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id " + id));
        return bookMapper.toDto(book);
    }

    public BookDTO addBook(BookDTO bookDTO) {
        bookRepository.findByIsbn(bookDTO.getIsbn()).ifPresent(b -> {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ISBN already exists");
        });

        Book book = bookMapper.toEntity(bookDTO);
        Book savedBook = bookRepository.save(book);
        return bookMapper.toDto(savedBook);
    }

    public BookDTO updateBook(Long id, BookDTO bookDTO) {
        Book oldBook = bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

        oldBook.setName(bookDTO.getName());
        oldBook.setAuthor(bookDTO.getAuthor());

        if (!oldBook.getIsbn().equals(bookDTO.getIsbn())) {
            bookRepository.findByIsbn(bookDTO.getIsbn()).ifPresent(b -> {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ISBN already exists");
            });
            oldBook.setIsbn(bookDTO.getIsbn());
        }

        Book updatedBook = bookRepository.save(oldBook);
        return bookMapper.toDto(updatedBook);
    }

    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id " + id);
        }
        bookRepository.deleteById(id);
    }
}
