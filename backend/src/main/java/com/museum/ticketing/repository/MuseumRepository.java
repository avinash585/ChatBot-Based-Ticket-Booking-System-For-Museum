package com.museum.ticketing.repository;

import com.museum.ticketing.entity.Museum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MuseumRepository extends JpaRepository<Museum, Long> {
    List<Museum> findByCity(String city);
    List<Museum> findByCityContainingIgnoreCase(String city);
    List<Museum> findByNameContainingIgnoreCase(String name);
}
