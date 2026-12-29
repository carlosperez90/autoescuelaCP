package com.example.demo.model;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.annotation.Generated;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

public class Especialidad {
    
 @Id
@GeneratedValue(strategy = GenerationType.IDENTITY)

 private Long Id;


 @Enumerated(EnumType.STRING)
    private TipoEspecialidad nombre;

@Enumerated(EnumType.STRING)
    private TipoCarnet carnet;

 

}