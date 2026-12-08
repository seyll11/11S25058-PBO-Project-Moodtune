package id.nadarasa.config;

import id.nadarasa.domain.port.MusicPersistencePort;
import id.nadarasa.domain.port.PlayHistoryPort;
import id.nadarasa.usecase.MoodRecommendationService;
import id.nadarasa.usecase.MusicService;
import id.nadarasa.usecase.PlayHistoryService;
import id.nadarasa.usecase.port.TransactionBoundary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {
    @Bean
    MusicService musicService(MusicPersistencePort persistence, TransactionBoundary transactions) {
        return new MusicService(persistence, transactions);
    }

    @Bean
    MoodRecommendationService moodRecommendationService() {
        return new MoodRecommendationService();
    }

    @Bean
    PlayHistoryService playHistoryService(PlayHistoryPort history) {
        return new PlayHistoryService(history);
    }
}
