package com.local.TesteAppIA;

import java.time.LocalDate;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ConsultaSelicController {

	private static final Logger logger = LogManager.getLogger(ConsultaSelicController.class);
	private static final String BRASIL_API_URL = "https://brasilapi.com.br/api/taxas/v1";
	private static final ParameterizedTypeReference<List<TaxaResponse>> TAXAS_TYPE = new ParameterizedTypeReference<>() {
	};

	private final RestClient restClient;
	private final JdbcTemplate jdbcTemplate;

	@Autowired
	public ConsultaSelicController(JdbcTemplate jdbcTemplate) {
		this(RestClient.create(), jdbcTemplate);
	}

	ConsultaSelicController(RestClient restClient, JdbcTemplate jdbcTemplate) {
		this.restClient = restClient;
		this.jdbcTemplate = jdbcTemplate;
	}

	@GetMapping("/api/consulta-selic")
	public TaxasResponse consultarSelic() {
		logger.info("Iniciando consulta da API");
		List<TaxaResponse> taxas;
		try {
			taxas = restClient.get()
					.uri(BRASIL_API_URL)
					.retrieve()
					.body(TAXAS_TYPE);
		} catch (RestClientException exception) {
			logger.error("Falha ao consultar as taxas na BrasilAPI.", exception);
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Não foi possível consultar a taxa Selic na BrasilAPI.", exception);
		}

		if (taxas == null) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"A BrasilAPI retornou uma resposta vazia.");
		}

		logger.info("Iterando retorno");
		TaxaResponse selic = encontrarTaxa(taxas, "Selic");
		TaxaResponse cdi = encontrarTaxa(taxas, "CDI");
		TaxaResponse ipca = encontrarTaxa(taxas, "IPCA");
		LocalDate dataConsulta = LocalDate.now();

		try {
			jdbcTemplate.update(
					"INSERT INTO TAXAS (DSC_TAXA, VALOR, DT_ATUALIZACAO) "
							+ "VALUES (?, ?, ?), (?, ?, ?), (?, ?, ?)",
					selic.nome(), selic.valor(), dataConsulta,
					cdi.nome(), cdi.valor(), dataConsulta,
					ipca.nome(), ipca.valor(), dataConsulta);
		} catch (DataAccessException exception) {
			logger.error("Falha ao salvar as taxas consultadas.", exception);
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
					"As taxas foram consultadas, mas não foi possível salvá-las.", exception);
		}

		return new TaxasResponse(selic.valor(), cdi.valor(), ipca.valor());
	}

	private TaxaResponse encontrarTaxa(List<TaxaResponse> taxas, String nome) {
		return taxas.stream()
				.filter(taxa -> nome.equalsIgnoreCase(taxa.nome()))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_GATEWAY,
						"A BrasilAPI não retornou a taxa " + nome + "."));
	}

	private record TaxaResponse(String nome, double valor) {
	}

	public record TaxasResponse(double valor, double cdi, double ipca) {
	}
}
