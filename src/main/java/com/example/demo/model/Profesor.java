package com.example.demo.model;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.annotation.Generated;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.util.List;
import java.util.ArrayList;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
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

 @ManyToMany
 @JoinTable(
    name = "profesor_especialidad",
    joinColumns = @JoinColumn(name = "profesor_id")

 )
 
 private List<Especialidad> especialidades = new ArrayList<>();

}
