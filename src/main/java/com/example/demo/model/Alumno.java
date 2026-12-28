package com.example.demo.model;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.annotation.Generated;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

public class Alumno {
    
 @Id
@GeneratedValue(strategy = GenerationType.IDENTITY)

 private Long Id;

 private String nombre;

 @ManyToOne
 @JoinColumn(name = "profesor_id")
 private Profesor profesor;

}