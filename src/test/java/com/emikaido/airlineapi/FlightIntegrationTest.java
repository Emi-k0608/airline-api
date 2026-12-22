package com.emikaido.airlineapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.emikaido.airlineapi.model.Flight;
import com.emikaido.airlineapi.model.FlightStatus;
import com.emikaido.airlineapi.repository.FlightRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FlightIntegrationTest {
	
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private FlightRepository flightRepository;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	@Test
	void findFlightByNumber_success() throws Exception {
		
		// Safety check
		assertEquals(
		    "airline_test_db",
		    jdbcTemplate.queryForObject(
		        "SELECT current_database()", String.class
		    )
		);

		assertEquals(
		    "airline_test_user",
		    jdbcTemplate.queryForObject(
		        "SELECT current_user", String.class
		    )
		);

	    // 1. Arrange
	    Flight flight = new Flight(
	        "AC123",
	        "YVR",
	        "YYZ",
	        FlightStatus.ON_TIME
	    );

	    flightRepository.saveAndFlush(flight);

	    // 2. Act
	    ResultActions result = mockMvc.perform(
	        get("/flights/{flightNum}", "AC123")
	    );
	    
	    // 3. Assert
	    result.andExpect(status().isOk())
	          .andExpect(jsonPath("$.flightNum").value("AC123"))
	          .andExpect(jsonPath("$.origin").value("YVR"))
	          .andExpect(jsonPath("$.destination").value("YYZ"))
	          .andExpect(jsonPath("$.status").value("ON_TIME"));
	}

}
