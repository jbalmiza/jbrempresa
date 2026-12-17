import { puedeConsultarEmpresas } from '../../shared/utils/permisos-empresa.util';
// La l�gica de la pantalla (Framework Angular / Lenguaje TypeScript)

// Importa libreria Component para crear componentes Angular
// Importa libreria Input para recibir datos que son las opciones de men�
import { Component, Input, OnChanges, OnInit } from '@angular/core';

// Importa funcionalidades comunes de Angular.
import { CommonModule } from '@angular/common';

// Importa Router para navegar entre p�ginas.
import { Router } from '@angular/router';
import { MENUS_MODULOS } from '../../config/menu-modulos.config';
import { DocumentoVentaService } from '../../services/documento-venta.service';
import { abrirManualUso } from '../../shared/utils/manual-uso-navigation.util';

// Se define la configuraci�n del componente Angular
@Component({
  selector: 'sidebar', // Nombre HTML del componente
  standalone: true, // El componente funciona de forma independiente, sin m�dulos (NgModule).
  imports: [CommonModule], // Otros componentes o m�dulos usados por este componente.
  templateUrl: './sidebar.html', // Archivo HTML que usa este componente.
  styleUrl: './sidebar.css' // Archivo CSS que usa este componente.
})

// Definici�n de la l�gica del componente
export class Sidebar implements OnChanges, OnInit {
  readonly menus=MENUS_MODULOS;

  // Nombre del usuario conectado.
  usuarioNombre: string = '';

  // Perfil del usuario conectado.
  usuarioPerfil: string = '';

  // Recibe el m�dulo actual desde el componente padre.
  @Input() modulo: string = '';
  get menuActual(){return this.menus[this.modulo];}
  get todosDesplegados(){return this.modulo==='proveedores';}
  ngOnChanges(){
    const grupos = this.menuActual?.grupos ?? [];

    // Al entrar en cualquier m�dulo se abre su bloque de Gesti�n (menu2).
    // En una opci�n concreta se muestra el bloque que contiene la ruta activa.
    this.menuAbierto = grupos.find(grupo => grupo.id === 'menu2')?.id ?? grupos[0]?.id ?? '';

    const ruta = this.router.url.split('?')[0].split('#')[0].split('/').filter(Boolean)[1];
    if (!ruta) return;

    const grupoActivo = grupos.find(grupo => grupo.opciones.some(opcion => opcion.ruta === ruta));
    if (grupoActivo) this.menuAbierto = grupoActivo.id;
  }

  // Men� actualmente abierto.
  // La segunda secci�n corresponde a la gesti�n principal en todos los m�dulos.
  menuAbierto: string = 'menu2';
  
  // Indica si el sidebar est� abierto en m�vil.
  menuMovilAbierto: boolean = false;

  // Constructor del componente.
  //
  // Angular inyecta autom�ticamente Router.
  mostrarPresupuestos = false;
  mostrarAlbaranes = false;

  constructor(private router: Router, private documentosVenta: DocumentoVentaService) {

    // Obtiene el nombre del usuario almacenado.
    this.usuarioNombre = localStorage.getItem('usuario') || '';

    // Obtiene el perfil almacenado.
    this.usuarioPerfil = localStorage.getItem('perfil') || '';

  }

  // Abre o cierra un men�.
  toggleMenu(menu: string) {
    if(this.todosDesplegados)return;

    // Si el men� ya est� abierto.
    if (this.menuAbierto === menu) {

      // Lo cierra.
      this.menuAbierto = '';

    } else {

      // Abre el men� seleccionado.
      this.menuAbierto = menu;

    }

  }
  
  // Abre o cierra el sidebar completo, en modo m�vil.
  toggleSidebar() {

    this.menuMovilAbierto = !this.menuMovilAbierto;

  }

  // M�todo para abrir la p�gina de submenu.
  abrirPagina(submenu: string) {

    // Navega a la p�gina seleccionada.
    const destino = '/' + this.modulo + '/' + submenu;
    const rutaActual = this.router.url.split('?')[0].split('#')[0].replace(/\/$/, '');

    // Al repetir la pantalla actual se reinicia su estado interno.
    if (rutaActual === destino) {
      window.location.reload();
      return;
    }

    this.router.navigate([destino]);

  }
  abrirManual(){abrirManualUso(this.router,{modulo:this.modulo});}

  ngOnInit() {
    if(this.modulo==='compras'){this.mostrarPresupuestos=true;this.mostrarAlbaranes=true;return;}
    if (this.modulo !== 'ventas') return;
    this.documentosVenta.configuracion().subscribe({next: c => {
      this.mostrarPresupuestos = c.mostrarPresupuestos;
      this.mostrarAlbaranes = c.mostrarAlbaranes;
    }});
  }

  esActiva(submenu?:string):boolean{return !!submenu&&this.router.url.split('?')[0].split('#')[0].replace(/\/$/,'')===`/${this.modulo}/${submenu}`;}
  opcionesVisibles(opciones:{texto:string;ruta?:string}[]){
    const exclusivasAdministrador = new Set(['perfiles', 'modulos', 'gestionModulos', 'mensajes', 'gestionMensajes']);
    const administrador = this.usuarioPerfil.trim().toUpperCase() === 'ADMINISTRADOR';
    return opciones.filter(opcion => {
      if(opcion.ruta && ['empresas','gestionEmpresas'].includes(opcion.ruta) && !puedeConsultarEmpresas(this.usuarioPerfil))return false;
      if (!administrador && opcion.ruta && exclusivasAdministrador.has(opcion.ruta)) return false;
      if (opcion.ruta === 'presupuestos' || opcion.ruta === 'gestionPresupuestos') return this.mostrarPresupuestos;
      if (opcion.ruta === 'albaranes' || opcion.ruta === 'gestionAlbaranes') return this.mostrarAlbaranes;
      return true;
    });
  }

  // Se define el m�todo volver.
  modulos() {

    // Cambia la p�gina a m�dulos.
    this.router.navigate(['/accesoModulos']);

  }
  
  // Se define el m�todo volver.
  salir() {

	// Elimina todos los datos de sesión.
	const usuarioRecordado = localStorage.getItem('login.usuarioRecordado');
	localStorage.clear();
	if (usuarioRecordado) localStorage.setItem('login.usuarioRecordado', usuarioRecordado);

	// Vuelve a la pantalla de login.
	this.router.navigate(['/accesoLogin']);

  }

}
