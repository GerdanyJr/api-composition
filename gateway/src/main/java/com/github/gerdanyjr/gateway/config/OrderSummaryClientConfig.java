package com.github.gerdanyjr.gateway.config;

import com.github.gerdanyjr.gateway.client.OrderSummaryClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class OrderSummaryClientConfig {

    @Value("${self-url}")
    private String selfUrl;

    @Bean
    public OrderSummaryClient orderSummaryClient(WebClient.Builder builder) {
        WebClient webClient = builder.baseUrl(selfUrl).build();
        WebClientAdapter adapter = WebClientAdapter.create(webClient);

        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builder()
                .exchangeAdapter(adapter)
                .build();

        return factory.createClient(OrderSummaryClient.class);
    }
}
