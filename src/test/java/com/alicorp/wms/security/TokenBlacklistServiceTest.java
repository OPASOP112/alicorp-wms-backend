package com.alicorp.wms.security;
import com.alicorp.wms.entity.SesionRevocada;
import com.alicorp.wms.repository.SesionRevocadaRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class TokenBlacklistServiceTest {
 final SesionRevocadaRepository repo=mock(SesionRevocadaRepository.class);
 @Test void storesOnlySha256AndExpiry(){long expiry=System.currentTimeMillis()+60000;new TokenBlacklistService(repo).blacklistToken("test-only-not-a-jwt",expiry);String hash=TokenBlacklistService.fingerprint("test-only-not-a-jwt");assertEquals(64,hash.length());assertNotEquals("test-only-not-a-jwt",hash);verify(repo).revoke(hash,expiry);}
 @Test void newServiceInstanceReadsPersistedRevocation(){String hash=TokenBlacklistService.fingerprint("test");when(repo.findById(hash)).thenReturn(Optional.of(new SesionRevocada(hash,System.currentTimeMillis()+60000)));assertTrue(new TokenBlacklistService(repo).isBlacklisted("test"));assertTrue(new TokenBlacklistService(repo).isBlacklisted("test"));}
 @Test void expiredRowsDoNotBlock(){String hash=TokenBlacklistService.fingerprint("test");when(repo.findById(hash)).thenReturn(Optional.of(new SesionRevocada(hash,1L)));assertFalse(new TokenBlacklistService(repo).isBlacklisted("test"));}
 @Test void emptyAndExpiredTokensAreNotWritten(){var service=new TokenBlacklistService(repo);service.blacklistToken("test",1L);service.blacklistToken(" ",Long.MAX_VALUE);assertFalse(service.isBlacklisted(null));verifyNoInteractions(repo);}
 @Test void repositoryFailureNeverSilentlyAcceptsARevokedSession(){when(repo.findById(anyString())).thenThrow(new IllegalStateException("database offline"));assertThrows(IllegalStateException.class,()->new TokenBlacklistService(repo).isBlacklisted("test"));}
}
