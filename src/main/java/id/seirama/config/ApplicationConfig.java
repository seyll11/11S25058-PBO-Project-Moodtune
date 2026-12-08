package id.seirama.config;

import id.seirama.domain.port.MusicPersistencePort;
import id.seirama.domain.port.PlayHistoryPort;
import id.seirama.usecase.ActivityRecommendationService;
import id.seirama.usecase.MusicService;
import id.seirama.usecase.PlayHistoryService;
import id.seirama.usecase.port.TransactionBoundary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {
    @Bean
    MusicService musicService(MusicPersistencePort persistence, TransactionBoundary transactions) {
        return new MusicService(persistence, transactions);
    }

    @Bean
    ActivityRecommendationService activityRecommendationService() {
        return new ActivityRecommendationService();
    }

    @Bean
    PlayHistoryService playHistoryService(PlayHistoryPort history) {
        return new PlayHistoryService(history);
    }
}
