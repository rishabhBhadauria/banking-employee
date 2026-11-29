package com.banking.employee_management_service.controller;

import com.banking.employee_management_service.repository.EmployeeRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @BeforeEach
    void clearDatabase() {
        employeeRepository.deleteAll();
    }

    private static String body(String name, String department, String salary) {
        return """
                {"name":"%s","department":"%s","salary":%s}
                """.formatted(name, department, salary);
    }

    private ResultActions create(String json) throws Exception {
        return mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private long createAndGetId(String name, String department, String salary) throws Exception {
        String response = create(body(name, department, salary))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    @Test
    void createsEmployeeWithGeneratedId() throws Exception {
        create(body("  Alice ", "IT", "5000.00"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(header().string("Location", matchesPattern(".*/employees/\\d+$")));
    }

    @Test
    void generatesDistinctIds() throws Exception {
        long first = createAndGetId("Alice", "IT", "5000");
        long second = createAndGetId("Alice", "IT", "5000");
        assertNotEquals(first, second);
    }

    @Test
    void ignoresClientSuppliedId() throws Exception {
        long existing = createAndGetId("Alice", "IT", "5000");
        create("{\"id\":%d,\"name\":\"Bob\",\"department\":\"HR\",\"salary\":4000}".formatted(existing))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/employees/" + existing))
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        create(body(" ", "IT", "5000")).andExpect(status().isBadRequest());
        create(body("Alice", "IT", "-1")).andExpect(status().isBadRequest());
        create(body("Alice", "IT", "10.123")).andExpect(status().isBadRequest());
        create("{\"name\":\"Alice\",\"department\":\"IT\"}").andExpect(status().isBadRequest());
    }

    @Test
    void pagesEmployeesOrderedById() throws Exception {
        createAndGetId("Carol", "Ops", "3000");
        createAndGetId("Alice", "IT", "5000");
        createAndGetId("Bob", "HR", "4000");

        mockMvc.perform(get("/employees").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Carol"))
                .andExpect(jsonPath("$.content[1].name").value("Alice"))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));

        mockMvc.perform(get("/employees").param("page", "1").param("size", "2"))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Bob"));
    }

    @Test
    void rejectsInvalidPaging() throws Exception {
        mockMvc.perform(get("/employees").param("size", "0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/employees").param("size", "101")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/employees").param("page", "-1")).andExpect(status().isBadRequest());
    }

    @Test
    void getsEmployeeById() throws Exception {
        long id = createAndGetId("Alice", "IT", "5000.00");
        mockMvc.perform(get("/employees/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.salary").value(5000.00));
    }

    @Test
    void returnsNotFoundForMissingEmployee() throws Exception {
        mockMvc.perform(get("/employees/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Employee with id 99999 not found"));
        mockMvc.perform(put("/employees/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("Bob", "HR", "4000")))
                .andExpect(status().isNotFound());
    }

    @Test
    void updatesEmployee() throws Exception {
        long id = createAndGetId("Alice", "IT", "5000");
        mockMvc.perform(put("/employees/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(" Alicia ", "Ops", "6000.50")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Alicia"));
        mockMvc.perform(get("/employees/" + id))
                .andExpect(jsonPath("$.name").value("Alicia"))
                .andExpect(jsonPath("$.department").value("Ops"))
                .andExpect(jsonPath("$.salary").value(6000.50));
    }

    @Test
    void fetchAllReturnsFullListOrderedById() throws Exception {
        long bob = createAndGetId("Bob", "HR", "4000");
        long alice = createAndGetId("Alice", "IT", "5000");
        mockMvc.perform(get("/employees/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(bob))
                .andExpect(jsonPath("$[1].id").value(alice));
    }
}
