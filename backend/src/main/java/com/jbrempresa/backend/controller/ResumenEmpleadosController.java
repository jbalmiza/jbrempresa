package com.jbrempresa.backend.controller;
import org.springframework.web.bind.annotation.*;import com.jbrempresa.backend.service.ResumenEmpleadosService;import com.jbrempresa.backend.dto.agenda.ResumenEmpleados;
@RestController @RequestMapping("/empleados/resumen")
public class ResumenEmpleadosController {
 private final ResumenEmpleadosService servicio;
 public ResumenEmpleadosController(ResumenEmpleadosService servicio){this.servicio=servicio;}
 @GetMapping public ResumenEmpleados consultar(){return servicio.consultar();}
}
