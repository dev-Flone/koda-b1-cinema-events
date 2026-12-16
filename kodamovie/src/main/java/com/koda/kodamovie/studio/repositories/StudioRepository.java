package com.koda.kodamovie.studio.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodamovie.studio.model.Studio;

public interface StudioRepository extends JpaRepository<Studio, Long> {

    Page<Studio> findByCinemaId(Long cinemaId, Pageable pageable);

    List<Studio> findByCinemaIdAndCapacityGreaterThanEqual(Long cinemaId, Integer minCapacity);

}
