package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.model.Alumno;
import com.example.demo.model.Profesor;
import com.example.demo.model.Especialidad;
import com.example.demo.model.TipoCarnet;
import com.example.demo.model.TipoEspecialidad;
import com.example.demo.repository.AlumnoRepository;
import com.example.demo.repository.ProfesorRepository;

@Controller
@RequestMapping("/admin")
public class AltaController {
    
    private final ProfesorRepository profesorRepository;
    private final AlumnoRepository alumnoRepository;
    

    public AltaController(ProfesorRepository profesorRepository,
                          AlumnoRepository alumnoRepository) {
        this.profesorRepository = profesorRepository;
        this.alumnoRepository = alumnoRepository;
    }

    @GetMapping("/mostrarProfesores")
    public String mostrarProfesores(Model model){
     
        model.addAttribute("profesores", profesorRepository.findAll());
        return "perfil";
    }

    @GetMapping("/mostrarProfesor")
    public String mostrarCrearProfesor(Model model) {
        model.addAttribute("especialidades", TipoEspecialidad.values());
        model.addAttribute("carnets", TipoCarnet.values());
        return "crearProfesor";
    }

    @GetMapping("/mostrarAlumno")
    public String mostrarCrearAlumno(){
        return "crearAlumno";
    }

   @PostMapping("/crearProfesor")
   public String crearProfesor(@RequestParam String nombreProfesor,
                                @RequestParam String especialidad) {

        Profesor profesor = new Profesor();

        profesor.setNombre(nombreProfesor);
        //profesor.setEspecialidad(especialidad);

        profesorRepository.save(profesor);

        return "redirect:/perfil";
    }

    @PostMapping("/crearAlumno")
    public String crearAlumno(@RequestParam String nombreAlumno,
                              @RequestParam Long profesorId) {

        Profesor profesor = profesorRepository.findById(profesorId)
                .orElseThrow();

        Alumno alumno = new Alumno();

        alumno.setNombre(nombreAlumno);
        alumno.setProfesor(profesor);

        alumnoRepository.save(alumno);

        return "redirect:/perfil";
    }



}
