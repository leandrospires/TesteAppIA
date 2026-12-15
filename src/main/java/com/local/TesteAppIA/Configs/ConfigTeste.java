package com.local.TesteAppIA.Configs;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ConfigTeste {
	
	private static final Logger logger = LogManager.getLogger(ConfigTeste.class);
	private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm");

	private final JdbcTemplate jdbcTemplate;

	public ConfigTeste(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public void testeExec() {
		
		String dataHora = OffsetDateTime.now().format(FORMATO_DATA_HORA);
		jdbcTemplate.update("INSERT INTO `start` (EXECUCAO) VALUES (?)", dataHora);
		logger.info("EXEC: " + dataHora);
		
	}

}
