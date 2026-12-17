import { of, Subject, throwError } from 'rxjs';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { AreasOrganizativas } from '../../pages/mAdministracion/areasOrganizativas/areasOrganizativas';
import { PersonalAreaPage } from '../../pages/mAdministracion/personalArea/personalArea';
import { ChatInterno } from '../../components/chatInterno/chatInterno';
import { DialogosService } from '../../core/interaccion/dialogos.service';

afterEach(()=>{vi.restoreAllMocks();localStorage.clear();});

describe('Retorno al origen de Modificar',()=>{
  for(const [nombre,Clase,campo,registro] of [
    ['Áreas',AreasOrganizativas,'area',{areId:1,areCod:'A',areNom:'Área',areAct:true}],
    ['Personal de Área',PersonalAreaPage,'asignacion',{peaId:1,areId:1,perId:1,peaAct:true}]
  ] as const){
    for(const origen of ['tabla','arbol'] as const){
      for(const exito of [true,false]){
        it(`${nombre}: ${exito?'actualizar vuelve a':'un error conserva edición desde'} ${origen}`,()=>{
          vi.spyOn(console,'error').mockImplementation(()=>{});
          const respuesta=new Subject<unknown>();
          const api={actualizar:vi.fn(()=>respuesta),consultar:vi.fn(()=>of([]))};
          const pagina=Object.assign(Object.create(Clase.prototype),{
            service:api,areaService:{consultar:()=>of([])},personaService:{obtenerPersonas:()=>of([])},
            vistaActiva:origen,seleccionada:registro
          });
          pagina.modificar();
          const datosEdicion=pagina[campo];
          pagina.guardar();
          expect(pagina.vistaActiva).toBe('registro');
          expect(api.consultar).not.toHaveBeenCalled();
          if(exito){
            respuesta.next({});
            expect(pagina.vistaActiva).toBe(origen);
            expect(api.consultar).toHaveBeenCalledOnce();
          }else{
            respuesta.error(new Error('No guardado'));
            expect(pagina.vistaActiva).toBe('registro');
            expect(pagina[campo]).toBe(datosEdicion);
            expect(api.consultar).not.toHaveBeenCalled();
          }
        });
      }
    }
  }

  it('Mensajes conserva conversación y texto si falla y cierra la edición al reintentar con éxito',async()=>{
    vi.spyOn(console,'error').mockImplementation(()=>{});
    localStorage.setItem('perfil','ADMINISTRADOR');
    const api={editar:vi.fn().mockReturnValueOnce(throwError(()=>new Error('Fallo')))
      .mockReturnValueOnce(of({contenido:'Corregido'})),conversaciones:vi.fn(()=>of([]))};
    const dialogos=new DialogosService();
    const chat=new ChatInterno(api as never,dialogos,{} as never);
    chat.modo='REGISTRO';chat.vista='CONVERSACION';chat.seleccion={id:1,activa:true} as never;
    const mensaje={id:2,propio:true,contenido:'Original'};
    const edicion=chat.editar(mensaje as never);
    expect(dialogos.solicitudTexto()?.valor).toBe('Original');
    await dialogos.responderTexto('Corregido');
    expect(chat.vista).toBe('CONVERSACION');
    expect(dialogos.solicitudTexto()?.valor).toBe('Corregido');
    expect(mensaje.contenido).toBe('Original');
    expect(api.conversaciones).not.toHaveBeenCalled();
    await dialogos.responderTexto('Corregido');await edicion;
    expect(dialogos.solicitudTexto()).toBeNull();
    expect(chat.vista).toBe('CONVERSACION');
    expect(mensaje.contenido).toBe('Corregido');
    expect(api.conversaciones).toHaveBeenCalledOnce();
  });

  it('cancelar el diálogo de edición no guarda ni cambia la vista',async()=>{
    const dialogos=new DialogosService(),guardar=vi.fn();
    const resultado=dialogos.solicitarTexto('Editar','Registro','text',{valorInicial:'Original',guardar});
    await dialogos.responderTexto(null);
    expect(await resultado).toBeNull();expect(guardar).not.toHaveBeenCalled();
  });
});
