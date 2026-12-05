package com.local.TesteAppIA;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
class TesteAppIaApplicationTests {

	private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm");

	@Test
	void contextLoads() {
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
