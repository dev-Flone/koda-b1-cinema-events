package com.koda.kodamovie.movie.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodamovie.movie.model.Movie;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByIdGreaterThanOrderByIdAsc(Long afterId, Pageable pageable);
}
