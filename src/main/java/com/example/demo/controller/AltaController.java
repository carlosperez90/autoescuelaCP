package com.example.demo.controller;

import com.example.demo.dto.SeleccionProfesorDTO;
import com.example.demo.model.*;
import com.example.demo.repository.AlumnoRepository;
import com.example.demo.repository.EspecialidadRepository;
import com.example.demo.repository.ProfesorRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AltaController {

    private final ProfesorRepository profesorRepository;
    private final AlumnoRepository alumnoRepository;
    private final EspecialidadRepository especialidadRepository;


    public AltaController(ProfesorRepository profesorRepository,
                          AlumnoRepository alumnoRepository, EspecialidadRepository especialidadRepository) {
        this.profesorRepository = profesorRepository;
        this.alumnoRepository = alumnoRepository;
        this.especialidadRepository = especialidadRepository;
    }

    @GetMapping("/guardarProfesores")
    public String mostrarProfesores(Model model) {

        model.addAttribute("profesores", profesorRepository.findAll());
        model.addAttribute("especialidades", TipoEspecialidad.values());
        model.addAttribute("carnets", TipoCarnet.values());
        model.addAttribute("seleccionDTO", new SeleccionProfesorDTO());

        return "guardarProfesores";
    }

    @Transactional
    @PostMapping("/guardarProfesores")
    public String guardarEspecialidades(@ModelAttribute SeleccionProfesorDTO seleccionDTO) {
        Profesor profesor = profesorRepository.findById(seleccionDTO.getProfesorId()).orElse(null);
        if (profesor != null) {
            List<Especialidad> toSave = especialidadRepository.findByNombreAndCarnet(seleccionDTO.getEspecialidad(), seleccionDTO.getCarnet());
            profesor.getEspecialidades().addAll(toSave.stream()
                    .filter(especialidad -> profesor.getEspecialidades().stream()
                            .noneMatch(actual -> actual.getId().equals(especialidad.getId())))
                    .toList());
            profesorRepository.save(profesor);
        }

        return "redirect:/admin/guardarProfesores";
    }

    @GetMapping("/mostrarProfesor")
    public String mostrarCrearProfesor(Model model) {
        model.addAttribute("especialidades", TipoEspecialidad.values());
        model.addAttribute("carnets", TipoCarnet.values());
        return "crearProfesor2";
    }

    @GetMapping("/mostrarAlumno")
    public String mostrarCrearAlumno() {
        return "crearAlumno";
    }

    /*@PostMapping("/crearProfesor")
    public String crearProfesor(@RequestParam String nombreProfesor,
                                @RequestParam String especialidad) {

        Profesor profesor = new Profesor();

        profesor.setNombre(nombreProfesor);
        //profesor.setEspecialidad(especialidad);

        Profesor profesorPersisted = profesorRepository.save(profesor);


        String[] especialidades = especialidad.split(",");
        for (String especialidadCarnet : especialidades) {
            String[] arr = especialidadCarnet.split(":");
            TipoEspecialidad nombre = TipoEspecialidad.valueOf(arr[0]);
            TipoCarnet carnet = TipoCarnet.valueOf(arr[1]);
            profesorPersisted.getEspecialidades()
                    .addAll(especialidadRepository.findByNombreAndCarnet(nombre, carnet));
        }
        profesorRepository.save(profesorPersisted);

        return "redirect:/perfil";
    }**/

    @PostMapping("/crearProfesor2")
    public String crearProfesor2(@RequestParam String nombreProfesor,
                                 @RequestParam Especialidad especialidad,
                                 @RequestParam TipoCarnet carnet) {
        Profesor profesor = new Profesor();

        profesor.setNombre(nombreProfesor);

        Profesor profesorPersisted = profesorRepository.save(profesor);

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
