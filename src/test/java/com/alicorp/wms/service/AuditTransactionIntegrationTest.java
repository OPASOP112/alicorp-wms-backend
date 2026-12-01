package com.alicorp.wms.service;
import com.alicorp.wms.repository.LogAuditoriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@EnabledIfEnvironmentVariable(named="WMS_SQL_INTEGRATION",matches="true")
class AuditTransactionIntegrationTest {
 @Autowired LogAuditoriaService audit;
 @Autowired LogAuditoriaRepository repository;
 @Autowired PlatformTransactionManager transactions;
 @Autowired JdbcTemplate jdbc;
 @Test void rollbackAfterAuditRemovesEventInActualSqlServer(){
  String marker="PRUEBA-ROLLBACK-"+java.util.UUID.randomUUID();
  var transaction=new TransactionTemplate(transactions);
  assertThrows(IllegalStateException.class,()->transaction.executeWithoutResult(status->{
   audit.registrar(1002,"PRUEBA_ATOMICA","prueba_auditoria",1,null,null,"127.0.0.1","WMS-PRUEBA",marker);
   repository.flush();
   assertEquals(1,jdbc.queryForObject("SELECT COUNT(*) FROM log_auditoria WHERE observaciones=?",Integer.class,marker));
   throw new IllegalStateException("PRUEBA: fallo después de auditar");
  }));
  assertEquals(0,jdbc.queryForObject("SELECT COUNT(*) FROM log_auditoria WHERE observaciones=?",Integer.class,marker));
 }
}
