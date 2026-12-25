package et.aau.bookstore.authservice;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class AuthFlowTest {
    @Autowired WebApplicationContext context;
    @Autowired UserRepository users;

    @Test
    void registerHashesPasswordAndRejectsWrongLogin() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"a@test.local\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated());
        assertTrue(users.findByEmail("a@test.local").orElseThrow().getPasswordHash().startsWith("$2"));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"a@test.local\",\"password\":\"wrongpass1\"}"))
                .andExpect(status().isUnauthorized());
    }
}
