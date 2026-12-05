package com.local.TesteAppIA;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DataHoraController {

	private static final Logger logger = LogManager.getLogger(DataHoraController.class);
	private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm");

	@GetMapping("/api/data-hora")
	public DataHoraResponse obterDataHoraAtual() {
		String dataHora = OffsetDateTime.now().format(FORMATO_DATA_HORA);
		logger.info("GET /api/data-hora concluido; data/hora retornada: {}", dataHora);
		return new DataHoraResponse(dataHora);
	}

	public record DataHoraResponse(String dataHora) {
	}
}
