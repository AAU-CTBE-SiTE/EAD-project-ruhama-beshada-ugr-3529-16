package et.aau.bookstore.aiservice;
import java.util.Map;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ServiceClient {
    private final LoadBalancerClient loadBalancer;
    private final RestClient http;

    public ServiceClient(LoadBalancerClient loadBalancer, io.micrometer.observation.ObservationRegistry registry) { this.loadBalancer = loadBalancer; var factory = new org.springframework.http.client.JdkClientHttpRequestFactory(java.net.http.HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(2)).build()); factory.setReadTimeout(java.time.Duration.ofSeconds(5)); this.http = RestClient.builder().observationRegistry(registry).requestFactory(factory).build(); }

    // The caller's own token is forwarded, so each service applies that user's permissions.
    public Map<String, Object> get(String service, String path, String token, Object... values) {
        var instance = loadBalancer.choose(service);
        if (instance == null) throw new IllegalStateException(service + " is not available");
        return http.get().uri(instance.getUri() + path, values)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
}



