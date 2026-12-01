package com.alicorp.wms.security;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.core.userdetails.User;
import java.security.KeyPairGenerator;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
class JwtSessionIdentityTest {
 @Test void simultaneousLoginsHaveIndependentSessionIdentifiers() throws Exception {
  var generator=KeyPairGenerator.getInstance("RSA");generator.initialize(2048);var pair=generator.generateKeyPair();
  var jwt=new JwtUtils();ReflectionTestUtils.setField(jwt,"privateKey",pair.getPrivate());ReflectionTestUtils.setField(jwt,"publicKey",pair.getPublic());ReflectionTestUtils.setField(jwt,"jwtExpiration",3600000L);
  var user=User.withUsername("PRUEBA").password("test-only").roles("ADMINISTRADOR").build();
  String first=jwt.generateToken(Map.of(),user),second=jwt.generateToken(Map.of(),user);
  assertNotEquals(first,second);assertNotEquals(jwt.extractClaim(first,io.jsonwebtoken.Claims::getId),jwt.extractClaim(second,io.jsonwebtoken.Claims::getId));assertTrue(jwt.isTokenValid(first,user));assertTrue(jwt.isTokenValid(second,user));
 }
}
