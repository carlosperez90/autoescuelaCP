package com.example.demo.dto;

import com.example.demo.model.TipoCarnet;
import com.example.demo.model.TipoEspecialidad;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SeleccionProfesorDTO {

    private Long profesorId;
    private TipoEspecialidad especialidad;
    private TipoCarnet carnet;
}
