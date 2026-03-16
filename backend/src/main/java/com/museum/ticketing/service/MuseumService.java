package com.museum.ticketing.service;

import com.museum.ticketing.entity.Museum;
import com.museum.ticketing.repository.MuseumRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MuseumService {

    @Autowired
    private MuseumRepository museumRepository;

    public List<Museum> getAllMuseums() {
        return museumRepository.findAll();
    }

    public List<Museum> getMuseumsByCity(String city) {
        return museumRepository.findByCityContainingIgnoreCase(city);
    }

    public List<Museum> searchMuseumsByName(String name) {
        return museumRepository.findByNameContainingIgnoreCase(name);
    }

    public Museum getMuseumById(Long id) {
        return museumRepository.findById(id).orElse(null);
    }
}
