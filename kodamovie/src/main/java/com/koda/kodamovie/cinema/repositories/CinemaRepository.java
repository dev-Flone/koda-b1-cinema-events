package com.koda.kodamovie.cinema.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodamovie.cinema.model.Cinema;

public interface CinemaRepository extends JpaRepository<Cinema, Long> {

    Page<Cinema> findByCityContainingIgnoreCase(String city, Pageable pageable);

}
