package com.jbrempresa.backend.entity;
import java.io.Serializable;import java.util.Objects;
public class PromocionId implements Serializable{private Long empId;private Long prmId;private Long prmIdHis;public PromocionId(){}public boolean equals(Object o){if(this==o)return true;if(!(o instanceof PromocionId i))return false;return Objects.equals(empId,i.empId)&&Objects.equals(prmId,i.prmId)&&Objects.equals(prmIdHis,i.prmIdHis);}public int hashCode(){return Objects.hash(empId,prmId,prmIdHis);}}
