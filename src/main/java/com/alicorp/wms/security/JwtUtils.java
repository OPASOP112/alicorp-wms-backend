package com.alicorp.wms.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Slf4j
@Component
public class JwtUtils {

    @Value("${app.security.jwt.private-key-path:classpath:private.pem}")
    private Resource privateKeyResource;

    @Value("${app.security.jwt.public-key-path:classpath:public.pem}")
    private Resource publicKeyResource;

    @Value("${app.security.jwt.expiration:3600000}")
    private long jwtExpiration;

    private PrivateKey privateKey;
    private PublicKey publicKey;

    // Inicializa las claves RSA (privada y publica) cargadas desde archivos PEM
    @PostConstruct
    public void init() {
        try {
            this.privateKey = loadPrivateKey(privateKeyResource);
            this.publicKey = loadPublicKey(publicKeyResource);
            log.info("Claves RSA cargadas exitosamente para algoritmo RS512");
        } catch (Exception e) {
            log.error("Error al inicializar claves RSA en JwtUtils: {}", e.getMessage(), e);
            throw new IllegalStateException("No se pudieron cargar las claves RSA para JWT", e);
        }
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Genera token JWT agregando el rol del usuario en los claims
    public String generateToken(UserDetailsImpl userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("rol", userDetails.getUsuario().getRol());
        return generateToken(claims, userDetails);
    }

    // Emite el token JWT firmado con RS512 usando la clave privada
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .id(java.util.UUID.randomUUID().toString())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(privateKey, Jwts.SIG.RS512)
                .compact();
    }

    // Valida autenticidad y vigencia del token contra los datos del usuario
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return userDetails.isEnabled() && userDetails.isAccountNonLocked()
                && userDetails.isAccountNonExpired() && userDetails.isCredentialsNonExpired()
                && username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private PrivateKey loadPrivateKey(Resource resource) throws Exception {
        try (InputStream is = resource.getInputStream()) {
            String pem = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            String cleanPem = pem
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replace("-----BEGIN RSA PRIVATE KEY-----", "")
                    .replace("-----END RSA PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");

            byte[] decoded = Base64.getDecoder().decode(cleanPem);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            try {
                return kf.generatePrivate(new PKCS8EncodedKeySpec(decoded));
            } catch (Exception e) {
                return wrapPkcs1ToPkcs8(kf, decoded);
            }
        }
    }

    private PrivateKey wrapPkcs1ToPkcs8(KeyFactory kf, byte[] pkcs1Bytes) throws Exception {
        int pkcs1Length = pkcs1Bytes.length;
        int totalLength = pkcs1Length + 22;
        byte[] pkcs8Header;
        if (pkcs1Length <= 127) {
            pkcs8Header = new byte[] {
                    0x30, (byte) (totalLength),
                    0x02, 0x01, 0x00,
                    0x30, 0x0d, 0x06, 0x09, 0x2a, (byte) 0x86, 0x48, (byte) 0x86, (byte) 0xf7, 0x0d, 0x01, 0x01, 0x01, 0x05, 0x00,
                    0x04, (byte) pkcs1Length
            };
        } else if (pkcs1Length <= 255) {
            pkcs8Header = new byte[] {
                    0x30, (byte) 0x82, (byte) ((totalLength + 2) >> 8), (byte) ((totalLength + 2) & 0xff),
                    0x02, 0x01, 0x00,
                    0x30, 0x0d, 0x06, 0x09, 0x2a, (byte) 0x86, 0x48, (byte) 0x86, (byte) 0xf7, 0x0d, 0x01, 0x01, 0x01, 0x05, 0x00,
                    0x04, (byte) 0x81, (byte) pkcs1Length
            };
        } else {
            pkcs8Header = new byte[] {
                    0x30, (byte) 0x82, (byte) ((totalLength + 3) >> 8), (byte) ((totalLength + 3) & 0xff),
                    0x02, 0x01, 0x00,
                    0x30, 0x0d, 0x06, 0x09, 0x2a, (byte) 0x86, 0x48, (byte) 0x86, (byte) 0xf7, 0x0d, 0x01, 0x01, 0x01, 0x05, 0x00,
                    0x04, (byte) 0x82, (byte) (pkcs1Length >> 8), (byte) (pkcs1Length & 0xff)
            };
        }
        byte[] pkcs8Bytes = new byte[pkcs8Header.length + pkcs1Bytes.length];
        System.arraycopy(pkcs8Header, 0, pkcs8Bytes, 0, pkcs8Header.length);
        System.arraycopy(pkcs1Bytes, 0, pkcs8Bytes, pkcs8Header.length, pkcs1Bytes.length);
        return kf.generatePrivate(new PKCS8EncodedKeySpec(pkcs8Bytes));
    }

    private PublicKey loadPublicKey(Resource resource) throws Exception {
        try (InputStream is = resource.getInputStream()) {
            String pem = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            String cleanPem = pem
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s+", "");

            byte[] decoded = Base64.getDecoder().decode(cleanPem);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePublic(new X509EncodedKeySpec(decoded));
        }
    }
}
