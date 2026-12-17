package com.jbrempresa.backend.dto.administracion;

/** Datos públicos de la ficha empresarial, sin configuración ni credenciales. */
public record EmpresaConsulta(Long empId, String empNom, String empRazSoc, String empNif,
    String empActEco, String empTel, String empEma, String empWeb, String domDirFiscal) {}
