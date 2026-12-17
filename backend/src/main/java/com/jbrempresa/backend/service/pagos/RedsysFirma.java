package com.jbrempresa.backend.service.pagos;
import java.nio.charset.StandardCharsets;import java.security.MessageDigest;import java.util.*;
import javax.crypto.*;import javax.crypto.spec.*;
/** HMAC_SHA512_V2: AES-CBC PKCS7, clave diversificada en Base64 y HMAC-SHA512. */
public final class RedsysFirma {
 private RedsysFirma(){}
 public static String firmar(String clave,String referencia,String parametros){
  try{String k=(clave+"0000000000000000").substring(0,16);Cipher aes=Cipher.getInstance("AES/CBC/PKCS5Padding");aes.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(k.getBytes(StandardCharsets.UTF_8),"AES"),new IvParameterSpec(new byte[16]));
   String derivada=Base64.getEncoder().encodeToString(aes.doFinal(referencia.getBytes(StandardCharsets.UTF_8)));
   Mac mac=Mac.getInstance("HmacSHA512");mac.init(new SecretKeySpec(derivada.getBytes(StandardCharsets.UTF_8),"HmacSHA512"));return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(parametros.getBytes(StandardCharsets.UTF_8)));
  }catch(Exception e){throw new IllegalStateException("No se pudo firmar la operación de pago.");}
 }
 public static byte[] decodificar(String dato){return Base64.getUrlDecoder().decode(dato.replace('+','-').replace('/','_'));}
 public static boolean verificar(String clave,String referencia,String parametros,String firma){try{return MessageDigest.isEqual(decodificar(firmar(clave,referencia,parametros)),decodificar(firma));}catch(IllegalArgumentException e){return false;}}
}
