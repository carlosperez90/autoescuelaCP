package com.example.demo.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Especialidad;
import com.example.demo.model.TipoEspecialidad;
import com.example.demo.model.TipoCarnet;
import java.util.List;
import java.lang.Long;


    public interface EspecialidadRepository extends JpaRepository<Especialidad, Long>{
    
        List<Especialidad> findByNombreAndCarnet(
            TipoEspecialidad nombre, TipoCarnet carnet
        );
  
    }

