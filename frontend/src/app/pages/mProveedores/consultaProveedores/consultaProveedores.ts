import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { Supbar } from '../../../components/supbar/supbar';
import { Sidebar } from '../../../components/sidebar/sidebar';
import { Tabla } from '../../../components/tabla/tabla';
import { DatosEmpresa } from '../../../components/datosEmpresa/datosEmpresa';
import { DatosIdentificacion } from '../../../components/datosIdentificacion/datosIdentificacion';
import { BarraAcciones } from '../../../directives/barraAcciones/barraAcciones';
import { EmpresaConsulta } from '../../../interfaces/empresa.interface';
import { CatalogoService } from '../../../services/catalogo.service';
import { DialogosService } from '../../../core/interaccion/dialogos.service';
@Component({selector:'consulta-proveedores',standalone:true,imports:[CommonModule,Supbar,Sidebar,Tabla,DatosEmpresa,DatosIdentificacion,BarraAcciones],templateUrl:'./consultaProveedores.html',styleUrl:'../../../styles/estiloGeneral.css'})
export class ConsultaProveedores implements OnInit {
  datos:EmpresaConsulta[]=[];
  seleccionado:EmpresaConsulta|null=null;
  ficha:EmpresaConsulta|null=null;
  cargando=false;
  columnas=['empId','empNom','empRazSoc','empNif','empActEco','empTel','empEma','empWeb','domDirFiscal'];
  titulos={empId:'Empresa',empNom:'Nombre comercial',empRazSoc:'Razón social',empNif:'NIF/CIF',empActEco:'Actividad',empTel:'Teléfono',empEma:'Correo electrónico',empWeb:'Página web',domDirFiscal:'Domicilio fiscal'};
  constructor(private api:CatalogoService,private dialogos:DialogosService,private router:Router){}
  ngOnInit(){this.consultar();}
  consultar(){if(this.cargando)return;this.cargando=true;this.ficha=null;this.seleccionado=null;this.datos=[];
    this.api.datosProveedores().subscribe({next:r=>{this.datos=r;this.cargando=false;},error:e=>{this.cargando=false;this.dialogos.error(e);}});
  }
  ver(){if(!this.seleccionado||this.cargando)return;this.cargando=true;
    this.api.datosProveedor(this.seleccionado.empId).subscribe({next:r=>{this.ficha=r;this.cargando=false;},error:e=>{this.cargando=false;this.dialogos.error(e);}});
  }
  volver(){if(this.ficha)this.ficha=null;else this.router.navigate(['/proveedores']);}
}
