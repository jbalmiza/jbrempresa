import { BarraAcciones } from '../../../directives/barraAcciones/barraAcciones';
import { avisarAplicacion, confirmarAplicacion } from '../../../core/interaccion/dialogos.service';
import { DatosMovimiento } from '../../../components/datosMovimiento/datosMovimiento';
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Supbar } from '../../../components/supbar/supbar';
import { Sidebar } from '../../../components/sidebar/sidebar';
import { Tabla } from '../../../components/tabla/tabla';
import { SelectorBusqueda } from '../../../components/selectorBusqueda/selectorBusqueda';
import { DatosPersonaRelacion } from '../../../components/datosPersonaRelacion/datosPersonaRelacion';
import { PersonaComplementosService } from '../../../services/persona-complementos.service';
import { PersonaService } from '../../../services/persona.service';
import { DomicilioService } from '../../../services/domicilio.service';
import { Persona } from '../../../interfaces/persona.interface';
import { Domicilio } from '../../../interfaces/domicilio.interface';
import { avisarCamposObligatorios } from '../../../shared/utils/validacion-formulario.util';
@Component({
  selector: 'complementos-persona',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    Supbar,
    Sidebar,
    Tabla,
    SelectorBusqueda,
    DatosPersonaRelacion,
    DatosMovimiento,
    BarraAcciones,
  ],
  templateUrl: './complementosPersona.html',
  styleUrl: './complementosPersona.css',
})
export class ComplementosPersona implements OnInit {
  mostrarObligatorios = false;
  tipo = 'representantes';
  titulo = 'REPRESENTANTES';
  vista: 'tabla' | 'registro' = 'tabla';
  modo: 'insertar' | 'modificar' = 'insertar';
  datos: any[] = [];
  seleccionado: any = null;
  registro: any = {};
  personas: Persona[] = [];
  domicilios: Domicilio[] = [];
  columnas: string[] = [];
  titulos: any = {};
  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private service: PersonaComplementosService,
    private personaService: PersonaService,
    private domicilioService: DomicilioService,
  ) {}
  ngOnInit() {
    this.personaService.obtenerPersonas().subscribe((v) => {
      this.personas = v.filter((x: Persona) => x.perTipMov !== 'B');
      this.enriquecer();
    });
    this.domicilioService.obtenerDomicilios().subscribe((v) => {
      this.domicilios = v.filter((x: Domicilio) => x.domTipMov !== 'B');
      this.enriquecer();
    });
    this.route.data.subscribe((d) => {
      this.tipo = d['tipo'];
      this.configurar();
      this.datos = [];
      this.seleccionado = null;
      this.vista = 'tabla';
    });
  }
  configurar() {
    if (this.tipo === 'representantes') {
      this.titulo = 'REPRESENTANTES';
      this.columnas = [
        'repId',
        'persona',
        'representante',
        'repTip',
        'repFecDes',
        'repFecHas',
        'repPri',
        'repUsuMov',
        'repFecMov',
      ];
      this.titulos = {
        repId: 'Id',
        persona: 'Persona representada',
        representante: 'Representante',
        repTip: 'Tipo',
        repFecDes: 'Desde',
        repFecHas: 'Hasta',
        repPri: 'Principal',
        repUsuMov: 'Usuario',
        repFecMov: 'Movimiento',
      };
    } else if (this.tipo === 'domicilios-notificacion') {
      this.titulo = 'DOMICILIOS DE NOTIFICACIÓN';
      this.columnas = [
        'donId',
        'persona',
        'domicilio',
        'donTip',
        'donFecDes',
        'donFecHas',
        'donPri',
        'donUsuMov',
        'donFecMov',
      ];
      this.titulos = {
        donId: 'Id',
        persona: 'Persona',
        domicilio: 'Domicilio',
        donTip: 'Tipo',
        donFecDes: 'Desde',
        donFecHas: 'Hasta',
        donPri: 'Principal',
        donUsuMov: 'Usuario',
        donFecMov: 'Movimiento',
      };
    } else {
      this.titulo = 'DOMICILIACIONES BANCARIAS';
      this.columnas = [
        'dobId',
        'persona',
        'dobTip',
        'dobTit',
        'dobIban',
        'dobBic',
        'dobRefMan',
        'dobFecMan',
        'dobPri',
        'dobEst',
        'dobUsuMov',
        'dobFecMov',
      ];
      this.titulos = {
        dobId: 'Id',
        persona: 'Persona',
        dobTip: 'Movimiento',
        dobTit: 'Titular',
        dobIban: 'IBAN',
        dobBic: 'BIC',
        dobRefMan: 'Mandato',
        dobFecMan: 'Fecha mandato',
        dobPri: 'Principal',
        dobEst: 'Estado',
        dobUsuMov: 'Usuario',
        dobFecMov: 'Movimiento',
      };
    }
  }
  consultar() {
    this.vista = 'tabla';
    this.seleccionado = null;
    this.service.consultar(this.tipo).subscribe({
      next: (v) => {
        this.datos = v;
        this.enriquecer();
      },
      error: (e) => this.error(e),
    });
  }
  insertar() {
    this.mostrarObligatorios = false;
    this.modo = 'insertar';
    this.registro = this.nuevo();
    this.vista = 'registro';
  }
  modificar() {
    if (!this.seleccionado) return;
    this.mostrarObligatorios = false;
    this.modo = 'modificar';
    this.registro = { ...this.seleccionado };
    this.vista = 'registro';
  }
  guardar() {
    if (!this.validar()) return;
    const id = this.idRegistro();
    const peticion =
      this.modo === 'insertar'
        ? this.service.crear(this.tipo, this.registro)
        : this.service.actualizar(this.tipo, id, this.registro);
    peticion.subscribe({ next: () => this.consultar(), error: (e) => this.error(e) });
  }
  async eliminar() {
    if (
      !this.seleccionado ||
      !(await confirmarAplicacion('¿Desea eliminar el registro seleccionado?', true))
    )
      return;
    this.service
      .eliminar(this.tipo, this.idRegistro(this.seleccionado))
      .subscribe({ next: () => this.consultar(), error: (e) => this.error(e) });
  }
  volver() {
    if (this.vista === 'registro') {
      this.consultar();
      return;
    }
    this.router.navigate(['/personas']);
  }
  private nuevo() {
    if (this.tipo === 'representantes')
      return {
        repId: 0,
        perId: 0,
        repPerId: 0,
        repTip: 'LEGAL',
        repFecDes: null,
        repFecHas: null,
        repPri: false,
        repObs: '',
      };
    if (this.tipo === 'domicilios-notificacion')
      return {
        donId: 0,
        perId: 0,
        domId: 0,
        donTip: 'POSTAL',
        donFecDes: null,
        donFecHas: null,
        donPri: false,
        donObs: '',
      };
    return {
      dobId: 0,
      perId: 0,
      dobTip: 'CARGO',
      dobTit: '',
      dobIban: '',
      dobBic: '',
      dobRefMan: '',
      dobFecMan: null,
      dobPri: false,
      dobEst: 'ACTIVA',
    };
  }
  private idRegistro(v = this.registro) {
    return this.tipo === 'representantes'
      ? v.repId
      : this.tipo === 'domicilios-notificacion'
        ? v.donId
        : v.dobId;
  }
  private validar() {
    this.mostrarObligatorios = true;
    const pendiente = !this.registro.perId
      || (this.tipo === 'representantes' && (!this.registro.repPerId || !this.registro.repTip))
      || (this.tipo === 'domicilios-notificacion' && (!this.registro.domId || !this.registro.donTip))
      || (this.tipo === 'domiciliaciones-bancarias' && (!this.registro.dobTip || !this.registro.dobTit?.trim() || !this.registro.dobIban?.trim()));
    if (pendiente) avisarCamposObligatorios();
    return !pendiente;
  }
  private enriquecer() {
    this.datos = this.datos.map((v) => ({
      ...v,
      persona: this.personas.find((p) => p.perId === v.perId)?.perNomCom || '',
      representante: this.personas.find((p) => p.perId === v.repPerId)?.perNomCom || '',
      domicilio: this.domicilios.find((d) => d.domId === v.domId)?.domDir || '',
    }));
  }
  private error(e: any) {
    console.error(e);
    avisarAplicacion(e?.error?.message || e?.error?.detail || 'No se pudo completar la operación.');
  }
}
