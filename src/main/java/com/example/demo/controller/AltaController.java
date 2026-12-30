package com.example.demo.controller;

import com.example.demo.dto.SeleccionProfesorDTO;
import com.example.demo.model.Alumno;
import com.example.demo.model.Profesor;
import com.example.demo.model.TipoCarnet;
import com.example.demo.model.TipoEspecialidad;
import com.example.demo.repository.AlumnoRepository;
import com.example.demo.repository.EspecialidadRepository;
import com.example.demo.repository.ProfesorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
    model.addAttribute("seleccion", new SeleccionProfesorDTO());

    return "guardarProfesores";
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
    public String crearProfesor2(@RequestParam String nombreProfesor){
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
