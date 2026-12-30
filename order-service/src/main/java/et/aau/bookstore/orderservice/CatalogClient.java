package et.aau.bookstore.orderservice;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;

@Component
public class CatalogClient {
    private static final String PATH = "/api/stock/reservations";
    private final LoadBalancerClient loadBalancer;
    private final RestClient http;
    private final String token;

    public CatalogClient(io.micrometer.observation.ObservationRegistry registry, LoadBalancerClient loadBalancer, @Value("${app.internal.token}") String token) {
        this.loadBalancer = loadBalancer;
        this.token = token;
        var factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build());
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.http = RestClient.builder().observationRegistry(registry).requestFactory(factory).build();
    }

    public List<ReservedItem> reserve(String orderNumber, List<OrderRequest.Line> items) {
        String url = baseUrl() + PATH;
        try {
            return http.post().uri(url)
                    .header("X-Internal-Token", token)
                    .body(new Reservation(orderNumber, items))
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ReservedItem>>() {});
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("A book in the order was not found");
        } catch (HttpClientErrorException.Conflict e) {
            throw new ConflictException("Not enough stock, or it just changed. Try again");
        } catch (RestClientException e) {
            try { release(orderNumber); } catch (UnavailableException ignored) { }
            throw new UnavailableException("The catalog is not available. Try again later");
        }
    }

    public void release(String orderNumber) {
        try {
            http.delete().uri(baseUrl() + PATH + "/" + orderNumber)
                    .header("X-Internal-Token", token)
                    .retrieve().toBodilessEntity();
        } catch (RestClientException e) {
            throw new UnavailableException("The catalog is not available. Try again later");
        }
    }

    private String baseUrl() {
        var instance = loadBalancer.choose("catalog-service");
        if (instance == null) throw new UnavailableException("The catalog is not available. Try again later");
        return instance.getUri().toString();
    }

    record Reservation(String orderNumber, List<OrderRequest.Line> items) {}
}


