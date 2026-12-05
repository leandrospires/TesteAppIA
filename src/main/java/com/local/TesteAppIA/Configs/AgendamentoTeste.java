package com.local.TesteAppIA.Configs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AgendamentoTeste {

	private final ConfigTeste configTeste;

	public AgendamentoTeste(ConfigTeste configTeste) {
		this.configTeste = configTeste;
	}

	@Scheduled(cron = "0 */3 20-22 * * *")
	public void executarTesteAgendado() {
		configTeste.testeExec();
	}
}
