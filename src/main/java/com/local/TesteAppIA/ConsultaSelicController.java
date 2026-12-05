package com.local.TesteAppIA;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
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

	public ConsultaSelicController() {
		this.restClient = RestClient.create();
	}

	@GetMapping("/api/consulta-selic")
	public SelicResponse consultarSelic() {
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
		return taxas.stream()
				.filter(taxa -> "Selic".equalsIgnoreCase(taxa.nome()))
				.findFirst()
				.map(taxa -> new SelicResponse(taxa.valor()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_GATEWAY,
						"A BrasilAPI não retornou a taxa Selic."));
	}

	private record TaxaResponse(String nome, double valor) {
	}

	public record SelicResponse(double valor) {
	}
}
