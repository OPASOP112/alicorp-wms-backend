package com.alicorp.wms.security;
import com.alicorp.wms.repository.SesionRevocadaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.HexFormat;
@Service @RequiredArgsConstructor
public class TokenBlacklistService {
 private final SesionRevocadaRepository repository;
 static String fingerprint(String token){
  try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));}
  catch(NoSuchAlgorithmException e){throw new IllegalStateException("SHA-256 no disponible",e);}
 }
 @Transactional
 public void blacklistToken(String token,long expirationTimestamp){
  if(token!=null&&!token.isBlank()&&expirationTimestamp>System.currentTimeMillis())repository.revoke(fingerprint(token),expirationTimestamp);
 }
 @Transactional(readOnly=true)
 public boolean isBlacklisted(String token){
  return token!=null&&!token.isBlank()&&repository.findById(fingerprint(token)).map(row->row.getExpiraEn()>System.currentTimeMillis()).orElse(false);
 }
 @Scheduled(fixedRate=1800000) @Transactional
 public void cleanupExpiredTokens(){repository.deleteByExpiraEnLessThan(System.currentTimeMillis());}
}
