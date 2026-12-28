package com.example.demo.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Profesor;

import java.lang.Long;
import java.util.List;


    public interface ProfesorRepository extends JpaRepository<Profesor, Long>{
     
    List<Profesor> findByNombre(String nombre);

    }
