package historia_consoles.backendConsoles;

import org.junit.jupiter.api.Test;
import historia_consoles.backend_Consoles.aplicacao.BackendConsolesApplication;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = BackendConsolesApplication.class)
class BackendConsolesApplicationTests extends PostgresIntegrationTest {

	@Test
	void contextLoads() {
	}

}
