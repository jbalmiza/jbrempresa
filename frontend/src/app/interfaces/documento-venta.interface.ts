export interface DocumentoVentaDetalle {
  dvdId: number;
  dovId: number;
  dvdTipLin: '' | 'P' | 'S' | 'C';
  proId: number | null;
  serId: number | null;
  cmpId?: number | null;
  dvdNom: string;
  dvdObs?: string;
  dvdCan: number;
  dvdPre: number;
  dvdDes: number;
  dvdIva: number;
  dvdImp: number;
  dvdDurUni: number;
  dvdDurTot: number;
  dvdTam?: string | null;
  dvdCmpSel?: string | null;
  referencia?: number;
}
export interface DocumentoVenta {
  numeroProveedor?: string;
  version?: number;
  proveedorEmpresaId?: number;
  pedidoVentaId?: number;
  pedidoVentaNumero?:string;
  albaranes?: number[];
  dovId: number;
  empId: number;
  dovTip: 'PRE' | 'PED' | 'ALB' | 'FAC';
  dovNum: string;
  perId: number;
  personaNomCom?: string;
  dovFec: string;
  dovPlanIni?: string | null;
  dovPlanFin?: string | null;
  dovEst: string;
  dovPag: boolean;
  importePagado?: number;
  importePendiente?: number;
  dovTipFac?: 'NORMAL' | 'SIMPLIFICADA' | null;
  dovIdOri: number | null;
  dovIdRai: number | null;
  dovUbi: string;
  dovOri?: 'INTERNO' | 'CATALOGO';
  dovMod?: 'EN_POSICION' | 'DOMICILIO';
  dovDirEnv?: string;
  dovFilMal: number | null;
  dovColMal: number | null;
  dovImpSub: number;
  dovImpDes: number;
  dovImpIva: number;
  dovImpTot: number;
  dovObs: string;
  dovUsuMov: string;
  dovFecMov: string;
  dovAct: boolean;
  detalles: DocumentoVentaDetalle[];
}

export interface DocumentoVentaMovimiento {
  dvmId: number;
  empId: number;
  dovId: number;
  dovTip: string;
  dovNum: string;
  perId: number;
  dovFec: string;
  dovEst: string;
  dovTipFac?: 'NORMAL' | 'SIMPLIFICADA' | null;
  dovUbi: string;
  dovFilMal: number | null;
  dovColMal: number | null;
  dovImpTot: number;
  dvmTipMov: string;
  dvmCauMov: string;
  dvmUsuMov: string;
  dvmFecMov: string;
}
