package et.aau.bookstore.orderservice;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class OrderFlowTest {
    @Autowired WebApplicationContext context;
    @Autowired OrderRepository orders;
    @MockitoBean CatalogClient catalog;

    private static JwtRequestPostProcessor as(String role, String id) {
        return jwt().jwt(j -> j.subject(id).claim("role", role))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Test
    void orderFollowsTheAllowedStates() throws Exception {
        when(catalog.reserve(any(), any())).thenReturn(List.of(new ReservedItem(1L, "Book", BigDecimal.TEN, 2)));
        var mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();
        mvc.perform(post("/api/orders").with(as("CUSTOMER", "7")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\":\"Addis\",\"items\":[{\"bookId\":1,\"quantity\":2}]}"))
                .andExpect(status().isCreated());
        String url = "/api/orders/" + orders.findAll().get(0).getOrderNumber();

        mvc.perform(get(url).with(as("CUSTOMER", "8"))).andExpect(status().isNotFound());
        mvc.perform(patch(url + "/status").with(as("ADMIN", "1")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"SHIPPED\"}")).andExpect(status().isConflict());
        mvc.perform(patch(url + "/status").with(as("ADMIN", "1")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"CONFIRMED\"}")).andExpect(status().isOk());
        mvc.perform(post(url + "/cancel").with(as("CUSTOMER", "7"))).andExpect(status().isConflict());
        mvc.perform(post(url + "/cancel").with(as("ADMIN", "1"))).andExpect(status().isOk());
        verify(catalog).release(any());
    }
}
