import { Producto } from '../../interfaces/producto.interface';
import { errorFormularioProducto } from './validacion-producto.util';

describe('Validación del formulario de productos',()=>{
  const producto=()=>({proTipPro:'Carne',proNom:'Entrecot de ternera',proCat:'Platos',proMar:'Propia',
    proPreCom:8,proPreVen:15,proIvaCom:10,proPreIva:10,proConSto:true,proStoAct:50,proDurMin:25} as Producto);

  it('identifica el IVA de compra ausente y admite IVA cero',()=>{
    const p=producto();p.proIvaCom=undefined;
    expect(errorFormularioProducto(p)).toContain('IVA Compra');
    p.proIvaCom=0;p.proPreIva=0;expect(errorFormularioProducto(p)).toBeNull();
  });
  it('exige stock cuando se controla y permite cero',()=>{
    const p=producto();p.proStoAct=null as never;
    expect(errorFormularioProducto(p)).toContain('Stock Actual');
    p.proStoAct=-1;expect(errorFormularioProducto(p)).toContain('mayor o igual que cero');
    p.proStoAct=1.5;expect(errorFormularioProducto(p)).toContain('entero');
    p.proStoAct=0;expect(errorFormularioProducto(p)).toBeNull();
    p.proConSto=false;p.proStoAct=null as never;expect(errorFormularioProducto(p)).toBeNull();
  });
  it('acepta venta por tamaño y sigue exigiendo el IVA',()=>{
    const p=producto();p.proPreVen=0;p.proPreGrande=20;
    expect(errorFormularioProducto(p)).toBeNull();
    p.proPreIva=null as never;expect(errorFormularioProducto(p)).toContain('IVA Venta');
  });
  it('acepta Entera y XL y rechaza sus importes inválidos',()=>{
    const p=producto();p.proPreVen=0;p.proPreEntera=10;p.proPreXl=20;
    expect(errorFormularioProducto(p)).toBeNull();
    p.proPreXl=0;expect(errorFormularioProducto(p)).toContain('precios por tamaño');
    p.proPreXl=20.001;expect(errorFormularioProducto(p)).toContain('dos decimales');
  });
  it('identifica importes y duración fuera de rango',()=>{
    const p=producto();p.proPreIva=101;expect(errorFormularioProducto(p)).toContain('IVA Venta');
    p.proPreIva=10;p.proDurMin=12;expect(errorFormularioProducto(p)).toContain('múltiplo de 5');
  });
});
