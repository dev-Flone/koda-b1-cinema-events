package com.koda.kodamovie.movie.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodamovie.category.models.Category;
import com.koda.kodamovie.category.repositories.CategoryRepository;
import com.koda.kodamovie.common.aspect.TrackExecutionTime;
import com.koda.kodamovie.movie.dtos.response.MoviePageResponse;
import com.koda.kodamovie.movie.dtos.response.MovieResponse;
import com.koda.kodamovie.movie.exceptions.InvalidMovieRequestException;
import com.koda.kodamovie.movie.model.Movie;
import com.koda.kodamovie.movie.repository.MovieRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final CategoryRepository categoryRepository;

    // Find By Id
    @TrackExecutionTime
    @Transactional
    public Optional<MovieResponse> findById(long id) {

        validateId(id);

        return movieRepository.findById(id).map(MovieResponse::from);
    }

    // Find Page
    @TrackExecutionTime
    @Transactional(readOnly = true)
    public MoviePageResponse findPage(Long afterId, int size) {

        if (afterId < 0)
            throw new InvalidMovieRequestException("Id cannot be negative");

        if (size < 1 || size > 100)
            throw new InvalidMovieRequestException("Page size must be beteen 1 and 100");

        var pageable = PageRequest.of(0, size + 1);

        List<Movie> results = movieRepository.findByIdGreaterThanOrderByIdAsc(afterId, pageable);

        boolean hasMore = results.size() > size;

        List<Movie> items = hasMore ? results.subList(0, size) : results;

        Long nextCursor = hasMore ? items.getLast().getId() : null;

        List<MovieResponse> responses = items.stream()
                .map(MovieResponse::from)
                .toList();

        return new MoviePageResponse(responses, nextCursor);
    }

    // Create
    @TrackExecutionTime
    @Transactional
    public MovieResponse create(String name, Set<Long> categoryIds) {

        List<Category> categories = categoryRepository.findAllById(categoryIds);

        if (categories.size() != categoryIds.size())
            throw new InvalidMovieRequestException("One or more category IDs do not exists");

        Movie movie = new Movie();
        movie.setName(normalizedName(name));
        movie.getCategories().addAll(categories);

        Movie saved = movieRepository.save(movie);

        return MovieResponse.from(saved);
    }

    // Update
    @TrackExecutionTime
    @Transactional
    public Optional<MovieResponse> update(long id, String name, Set<Long> categoryIds) {

        validateId(id);

        List<Category> categories = categoryRepository.findAllById(categoryIds);

        if (categories.size() != categoryIds.size())
            throw new InvalidMovieRequestException("One or more category IDs do not exists");

        return movieRepository.findById(id)
                .map(movie -> {
                    movie.setName(normalizedName(name));
                    movie.getCategories().clear();
                    movie.getCategories().addAll(categories);

                    return movieRepository.save(movie);
                })
                .map(MovieResponse::from);
    }

    // Delete
    @TrackExecutionTime
    @Transactional
    public boolean delete(long id) {

        validateId(id);

        return movieRepository.findById(id)
                .map(movie -> {
                    movieRepository.delete(movie);

                    return true;
                })
                .orElse(false);
    }

    // Helper
    private String normalizedName(String name) {
        return name == null ? null : name.trim();
    }

    private void validateId(long id) {
        if (id <= 0)
            throw new IllegalArgumentException("Movie ID must be greater than zero");
    }
}
