package solutions.sulfura.hyperkit.examples;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Use an in-memory database, so that the tests don't modify the database used when running the example
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:hsqldb:mem:app-test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
// Start each test with an empty database
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AppTest {

    private static final String USERS_URL = "/api/v1/users/";

    @Autowired
    private MockMvc mockMvc;

    private void createUsers() throws Exception {
        mockMvc.perform(post(USERS_URL).contentType(MediaType.APPLICATION_JSON).content("""
                        {"data": [
                            {"name": "User 1", "email": "user1@test.test"},
                            {"name": "User 2", "email": "user2@test.test"}
                        ]}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("User 1"))
                .andExpect(jsonPath("$.data[0].email").value("user1@test.test"));
    }

    @Test
    @DisplayName("Should create users and find them using an RSQL filter")
    void shouldCreateAndFilterUsers() throws Exception {

        createUsers();

        mockMvc.perform(get(USERS_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        mockMvc.perform(get(USERS_URL).param("filter", "name=='User 2'"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].email").value("user2@test.test"));

    }

    @Test
    @DisplayName("Should update an existing user")
    void shouldPatchUser() throws Exception {

        createUsers();

        mockMvc.perform(patch(USERS_URL + "1").contentType(MediaType.APPLICATION_JSON).content("""
                        {"data": {"id": 1, "name": "Patched User", "email": "patched@test.test"}}
                        """))
                .andExpect(status().isOk());

        mockMvc.perform(get(USERS_URL + "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("Patched User"))
                .andExpect(jsonPath("$.data[0].email").value("patched@test.test"));

    }

    @Test
    @DisplayName("Should generate the OpenAPI documentation with the projected schemas")
    void shouldGenerateOpenApiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/users/'].post").exists())
                .andExpect(jsonPath("$.components.schemas.StdUserResponseProjection_UserDto.properties.name").exists());
    }

}
