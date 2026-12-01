package com.alicorp.wms.security;
import com.alicorp.wms.service.*;
import com.alicorp.wms.repository.UsuarioRepository;
import com.alicorp.wms.dto.AuthRequestDTO;
import com.alicorp.wms.entity.Usuario;
import com.alicorp.wms.exception.InvalidCredentialsException;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AccountAccessTest {
 @AfterEach void cleanup(){SecurityContextHolder.clearContext();}
 @Test void inactiveLoginNeverIssuesToken(){var users=mock(UsuarioRepository.class);var jwt=mock(JwtUtils.class);var encoder=mock(PasswordEncoder.class);var service=new AuthService(users,encoder,jwt,mock(TokenBlacklistService.class),mock(LogAuditoriaService.class));when(users.findByUsername("PRUEBA")).thenReturn(Optional.of(Usuario.builder().username("PRUEBA").estado(false).build()));var request=new AuthRequestDTO();request.setUsername("PRUEBA");request.setPassword("test-only");assertThrows(InvalidCredentialsException.class,()->service.login(request,"",""));verifyNoInteractions(jwt,encoder);}
 @Test void tokenOfInactiveUserGetsUnauthorized() throws Exception {assertDenied(User.withUsername("PRUEBA").password("test-only").roles("ADMINISTRADOR").disabled(true).build());}
 @Test void tokenOfLockedUserGetsUnauthorized() throws Exception {assertDenied(User.withUsername("PRUEBA").password("test-only").roles("ADMINISTRADOR").accountLocked(true).build());}
 private void assertDenied(UserDetails user) throws Exception {var jwt=mock(JwtUtils.class);var users=mock(UserDetailsService.class);when(jwt.extractUsername("test-token")).thenReturn("PRUEBA");when(users.loadUserByUsername("PRUEBA")).thenReturn(user);var filter=new JwtAuthenticationFilter(jwt,users,mock(TokenBlacklistService.class));var request=new MockHttpServletRequest();request.addHeader("Authorization","Bearer test-token");var response=new MockHttpServletResponse();var chain=mock(jakarta.servlet.FilterChain.class);filter.doFilter(request,response,chain);assertEquals(401,response.getStatus());assertNull(SecurityContextHolder.getContext().getAuthentication());verifyNoInteractions(chain);}
 @Test void activeUserContinuesThroughFilter() throws Exception {var user=User.withUsername("PRUEBA").password("test-only").roles("ADMINISTRADOR").build();var jwt=mock(JwtUtils.class);var users=mock(UserDetailsService.class);when(jwt.extractUsername("test-token")).thenReturn("PRUEBA");when(jwt.isTokenValid("test-token",user)).thenReturn(true);when(users.loadUserByUsername("PRUEBA")).thenReturn(user);var filter=new JwtAuthenticationFilter(jwt,users,mock(TokenBlacklistService.class));var request=new MockHttpServletRequest();request.addHeader("Authorization","Bearer test-token");var response=new MockHttpServletResponse();var chain=mock(jakarta.servlet.FilterChain.class);filter.doFilter(request,response,chain);verify(chain).doFilter(request,response);assertNotNull(SecurityContextHolder.getContext().getAuthentication());}
}
