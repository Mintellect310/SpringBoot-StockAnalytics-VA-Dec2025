package io.endeavour.stocks.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.endeavour.stocks.entity.crud.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class CrudControllerTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(CrudControllerTest.class);

    @Autowired
    MockMvc mockMvc;

    // Does something
    ObjectMapper objectMapper = JsonMapper.builder().addModule(new JavaTimeModule()).build();

    // This threadLocal object is shared between the methods that are executed by the same Thread
    ThreadLocal<Person> personThreadLocal = new ThreadLocal<>();

    @Test
    public void getPerson_NotFound() throws Exception {
        // Request Builder is building a request with the URL and the http verb to be used in the request
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/crud/getPerson?personID=762");

        // Checking whether the HTTP status from the response is 404 or not using ResultMatcher
        // The "assert" statement is built into the andExpect() call
        mockMvc.perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    public void getPerson_Exists() throws Exception {
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/crud/getPerson?personID=2018");

        MvcResult mvcResult = mockMvc.perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        String contentAsString = mvcResult.getResponse().getContentAsString();
        LOGGER.info("Http Response extracted as a String is {} ", contentAsString);

        // Object Mapper readValue call converts a JSON string to an object
        Person returnedPerson = objectMapper.readValue(contentAsString, Person.class);
        LOGGER.info("Person object returned is {}", returnedPerson);

        assertEquals("Godzilla", returnedPerson.getFirstName());
        assertEquals(1980, returnedPerson.getDob().getYear());

        Person expectedPerson = new Person();
        expectedPerson.setPersonId(2018);
        expectedPerson.setFirstName("Godzilla");
        expectedPerson.setLastName("Titanus");
        expectedPerson.setDob(LocalDate.of(1980, 1, 1));
        assertEquals(expectedPerson, returnedPerson);
    }

    @Nested
    class UpdateDeletePerson {
        // Signifies that this code needs to run before each and every Test case runs
        @BeforeEach
        public void insertPerson() throws Exception {
            String inputJSON = readJsonFromFile("data/create-person.json");
            LOGGER.info("JSON to be inserted into the Person table is {}", inputJSON);

            Person personBeforeInsertion = objectMapper.readValue(inputJSON, Person.class);

            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/crud/insertPerson")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(inputJSON);

            MvcResult mvcResult = mockMvc.perform(requestBuilder)
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andReturn();

            String contentAsString = mvcResult.getResponse().getContentAsString();
            Person personAfterInsertion = objectMapper.readValue(contentAsString, Person.class);
            LOGGER.info("Person object after insertion is {}", personAfterInsertion);

            // assertTrue(personAfterInsertion.getPersonId() != 0);
            // assertEquals(personBeforeInsertion.getAddressList().size(), personAfterInsertion.getAddressList().size());

            // assertEquals(personBeforeInsertion, personAfterInsertion);

            // @BeforeEach and its @test will be run in the same thread.
            // Therefore, sharing the insertedPerson to the @Test methof through a ThreadLocal
            personThreadLocal.set(personAfterInsertion);
        }

        @Test
        public void updatePerson() throws Exception {
            Person originalInsertedPerson = personThreadLocal.get();
            Person person = originalInsertedPerson.clone();
            LOGGER.info("Person before update is {}", person);

            person.setFirstName("Yelena");
            person.setLastName("Belova");
            person.setDob(LocalDate.parse("1989-01-15", DateTimeFormatter.ofPattern("yyyy-MM-dd")));

            // Convert person object from above to a JSON String using objectMapper.writeValueAsBytes call
            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.put("/crud/updatePerson?personID=" + person.getPersonId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(person));

            MvcResult mvcResult = mockMvc.perform(requestBuilder)
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andReturn();

            String contentAsString = mvcResult.getResponse().getContentAsString();
            Person updatedPerson = objectMapper.readValue(contentAsString, Person.class);

            LOGGER.info("Person after update is {}", updatedPerson);

            assertEquals(person, updatedPerson);
            assertNotEquals(person, originalInsertedPerson);

            // After your thread execution is done,
            // good practice is to wipe your ThreadLocal blank
            personThreadLocal.remove();
        }

        @Test
        public void updatePerson_PersonIDMismatch() throws Exception {
            Person originalInsertPerson = personThreadLocal.get();
            Person person = originalInsertPerson.clone();

            LOGGER.info("Person before update is {}", originalInsertPerson);

            person.setFirstName("Yelena");
            person.setLastName("Belova");
            person.setDob(LocalDate.parse("1989-01-15", DateTimeFormatter.ofPattern("yyyy-MM-dd")));

            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.put("/crud/updatePerson?personID=" + person.getPersonId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(person));

            mockMvc.perform(requestBuilder)
                    .andExpect(MockMvcResultMatchers.status().isBadRequest());

            personThreadLocal.remove();
        }

        @Test
        public void deletePerson() throws Exception {
            Person personToBeDeleted = personThreadLocal.get();

            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.delete("/crud/deletePerson?personID=" + personToBeDeleted.getPersonId());
            mockMvc.perform(requestBuilder)
                    .andExpect(MockMvcResultMatchers.status().isOk());

            personThreadLocal.remove();
        }

        @Test
        public void deletePerson_DoesNotExist() throws Exception {
            Person personToBeDeleted = personThreadLocal.get();

            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.delete("/crud/deletePerson?personID=" + personToBeDeleted.getPersonId());

            mockMvc.perform(requestBuilder)
                    .andExpect(MockMvcResultMatchers.status().isBadRequest());

            personThreadLocal.remove();
        }
    }

    /**
     * Method to read a file as a String from the given input File Path
     *
     * @param filePath
     * @return
     * @throws IOException
     */
    private String readJsonFromFile(String filePath) throws IOException {
        ClassPathResource resource = new ClassPathResource(filePath);
        return Files.readString(resource.getFile().toPath());


    }
}
