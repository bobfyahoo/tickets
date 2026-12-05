package com.bobferrero.tickets.controller;

import com.bobferrero.tickets.model.Assignee;
import com.bobferrero.tickets.model.Status;
import com.bobferrero.tickets.model.Ticket;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TicketControllerIntTest {
    private static final String BASE_URL = "http://localhost:8080";
    private static final String URL_TICKET = BASE_URL + "/api/v3/ticket";
	private static final String URL_STATUSES = BASE_URL + "/api/v3/status";
	private static final String URL_ASSIGNEES = BASE_URL + "/api/v3/assignee";

	RestClient restClient;

	@BeforeEach
	void setUp() throws Exception {
		restClient = RestClient.create();
	}

	@Test
	void indexReturnsAllTickets() throws Exception {
		ResponseEntity<List<Map<String, Object>>> response = getAllTickets();

		Assertions.assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());
		log.info("all response={}", response.getBody());
	}

	private ResponseEntity<List<Map<String, Object>>> getAllTickets() {
		ResponseEntity<List<Map<String, Object>>> response = restClient.get()
                .uri(URL_TICKET)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>(){});
		return response;
	}

	@Test
	void getOneTicket() throws Exception {
		ResponseEntity<Map<String, Object>> response = createTicket();

		Assertions.assertEquals(HttpStatus.CREATED.value(), response.getStatusCode().value());
		log.info("getter create response={}", response.getBody());

		Assertions.assertNotNull(response.getBody());
		String id = response.getBody().get("id").toString();

		ResponseEntity<Map<String, Object>> getter = restClient.get()
                .uri(URL_TICKET + "/{id}", id)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>(){});

		Assertions.assertEquals(HttpStatus.OK.value(), getter.getStatusCode().value());
		log.info("getter response={}", getter.getBody());
	}

	@Test
	void statusesReturnsAll() throws Exception {
		ResponseEntity<List<Status>> response = restClient.get()
                .uri(URL_STATUSES)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>(){});

		Assertions.assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());
		log.info("statuses response={}", response.getBody());
	}

	@Test
	void assigneesReturnsAll() throws Exception {
		ResponseEntity<List<Assignee>> response = restClient.get()
                .uri(URL_ASSIGNEES)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>(){});

		Assertions.assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());
		log.info("assignees response={}", response.getBody());
	}

	@Test
	void create() throws Exception {
		ResponseEntity<Map<String, Object>> response = createTicket();

		Assertions.assertEquals(HttpStatus.CREATED.value(), response.getStatusCode().value());
		log.info("create response={}", response.getBody());
	}

	private ResponseEntity<Map<String, Object>> createTicket() {
		ResponseEntity<Map<String, Object>> response = restClient.post()
                .uri(URL_TICKET).body(Ticket.builder().summary("int test" + UUID.randomUUID().toString()).assignee("Robert").status("OPEN").build())
                .contentType(MediaType.APPLICATION_JSON)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});
		return response;
	}

	@Test
	void update() throws Exception {
		ResponseEntity<Map<String, Object>> response = createTicket();

		Assertions.assertEquals(HttpStatus.CREATED.value(), response.getStatusCode().value());
		log.info("update created response={}", response.getBody());

		Assertions.assertNotNull(response.getBody());
		String id = response.getBody().get("id").toString();

		ResponseEntity<String> update = restClient.put()
                .uri(URL_TICKET + "/" + id)
				.body(Ticket.builder().summary("int test" + UUID.randomUUID().toString()).assignee("Robert").status("OPEN").build())
                .contentType(MediaType.APPLICATION_JSON)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});

		Assertions.assertEquals(HttpStatus.OK.value(), update.getStatusCode().value());
		log.info("update response={}", update.getBody());
	}

	@Test
	void delete() throws Exception {
		ResponseEntity<Map<String, Object>> response = createTicket();

		Assertions.assertEquals(HttpStatus.CREATED.value(), response.getStatusCode().value());
		log.info("delete create response={}", response.getBody());

		Assertions.assertNotNull(response.getBody());
		String id = response.getBody().get("id").toString();

		ResponseEntity<String> delete = restClient.delete().uri(URL_TICKET + "/" + id).retrieve().toEntity(new ParameterizedTypeReference<>() {});

		Assertions.assertEquals(HttpStatus.NO_CONTENT.value(), delete.getStatusCode().value());
		log.info("delete response={}", delete.getBody());
	}
}
