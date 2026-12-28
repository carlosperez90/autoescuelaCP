package com.example.demo.model;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.annotation.Generated;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

public class Profesor {
    
 @Id
@GeneratedValue(strategy = GenerationType.IDENTITY)

 private Long Id;

 private String nombre;

 private String especialidad;

 

}
