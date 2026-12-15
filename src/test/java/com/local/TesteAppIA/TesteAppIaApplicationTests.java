package com.local.TesteAppIA;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;

import com.jayway.jsonpath.JsonPath;
import com.local.TesteAppIA.Configs.ConfigTeste;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:testeia;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver"
})
class TesteAppIaApplicationTests {

	private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm");

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private ConfigTeste configTeste;

	@Test
	void contextLoads() {
	}

	@Test
	void flywayCriaTabelaStartComIdSequencial() {
		Long ultimoId = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(ID), 0) FROM `start`", Long.class);
		String execucao = "teste de migracao";
		jdbcTemplate.update("INSERT INTO `start` (EXECUCAO) VALUES (?)", execucao);

		Long id = jdbcTemplate.queryForObject(
				"SELECT ID FROM `start` WHERE EXECUCAO = ?", Long.class, execucao);

		assertEquals(ultimoId + 1, id);
	}

	@Test
	void testeExecGravaDataHoraNaTabelaStart() {
		configTeste.testeExec();

		String execucao = jdbcTemplate.queryForObject(
				"SELECT EXECUCAO FROM `start` ORDER BY ID DESC LIMIT 1", String.class);
		LocalDateTime dataHoraGravada = assertDoesNotThrow(
				() -> LocalDateTime.parse(execucao, FORMATO_DATA_HORA));

		assertEquals(execucao, FORMATO_DATA_HORA.format(dataHoraGravada));
	}

	@Test
	void consultaTaxasPersisteValoresEData() throws Exception {
		RestClient.Builder restClientBuilder = RestClient.builder();
		MockRestServiceServer apiMock = MockRestServiceServer.bindTo(restClientBuilder).build();
		apiMock.expect(request -> {
			assertEquals(HttpMethod.GET, request.getMethod());
			assertEquals("https://brasilapi.com.br/api/taxas/v1", request.getURI().toString());
		}).andRespond(org.springframework.test.web.client.response.MockRestResponseCreators
				.withSuccess("[{\"nome\":\"Selic\",\"valor\":10.5},"
						+ "{\"nome\":\"CDI\",\"valor\":12.25},"
						+ "{\"nome\":\"IPCA\",\"valor\":4.65}]", MediaType.APPLICATION_JSON));
		MockMvc mockMvc = MockMvcBuilders
				.standaloneSetup(new ConsultaSelicController(restClientBuilder.build(), jdbcTemplate))
				.build();
		Long ultimoId = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(ID), 0) FROM TAXAS", Long.class);
		LocalDate dataConsulta = LocalDate.now();

		mockMvc.perform(get("/api/consulta-selic"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valor").value(10.5))
				.andExpect(jsonPath("$.cdi").value(12.25))
				.andExpect(jsonPath("$.ipca").value(4.65));

		List<Map<String, Object>> taxasSalvas = jdbcTemplate.queryForList(
				"SELECT ID, DSC_TAXA, VALOR, DT_ATUALIZACAO FROM TAXAS WHERE ID > ? ORDER BY ID",
				ultimoId);
		assertEquals(3, taxasSalvas.size());
		assertEquals(List.of("Selic", "CDI", "IPCA"),
				taxasSalvas.stream().map(taxa -> taxa.get("DSC_TAXA").toString()).toList());
		assertEquals(List.of(10.5, 12.25, 4.65),
				taxasSalvas.stream().map(taxa -> ((Number) taxa.get("VALOR")).doubleValue()).toList());
		assertEquals(List.of(dataConsulta, dataConsulta, dataConsulta),
				taxasSalvas.stream()
						.map(taxa -> ((java.sql.Date) taxa.get("DT_ATUALIZACAO")).toLocalDate())
						.toList());
		apiMock.verify();
	}

	@Test
	void retornaDataEHoraAtualPorRest() throws Exception {
		MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new DataHoraController()).build();
		MvcResult result = mockMvc.perform(get("/api/data-hora"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.dataHora").isString())
				.andReturn();

		String dataHora = JsonPath.read(result.getResponse().getContentAsString(), "$.dataHora");
		LocalDateTime dataHoraParseada = assertDoesNotThrow(() -> LocalDateTime.parse(dataHora, FORMATO_DATA_HORA));
		assertEquals(dataHora, FORMATO_DATA_HORA.format(dataHoraParseada));
	}

}
