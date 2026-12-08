package uz.resourceprocessor.infrastructure.config;

import java.time.Duration;

import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.client.JdkClientHttpRequestFactory;

@Configuration
public class HttpClient {

    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public RestClient resourceServiceClient(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
            @Value("${clients.resource.url}") String baseUrl) {
        return createHttpClientBasedOnUrl(builder, baseUrl);
    }

    @Bean
    public RestClient songServiceClient(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
            @Value("${clients.song.url}") String baseUrl) {
        return createHttpClientBasedOnUrl(builder, baseUrl);
    }

    private RestClient createHttpClientBasedOnUrl( RestClient.Builder builder, String baseUrl) {
        java.net.http.HttpClient httpClient = java.net.http.HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        return builder.clone().baseUrl(baseUrl).requestFactory(factory).build();
    }
}