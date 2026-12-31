package net.hero.rogueb.services;

import net.hero.rogueb.bookofadventureclient.BookOfAdventureServiceClient;
import net.hero.rogueb.bookofadventureclient.o.PlayerDto;
import net.hero.rogueb.math.ReproducibleRandom;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class PlayerLifecycleService {
    private final BookOfAdventureServiceClient bookOfAdventureServiceClient;

    public PlayerLifecycleService(BookOfAdventureServiceClient bookOfAdventureServiceClient) {
        this.bookOfAdventureServiceClient = bookOfAdventureServiceClient;
    }

    public Mono<Boolean> existPlayer(String userName) {
        return this.bookOfAdventureServiceClient.exist(userName);
    }

    public Mono<String> create(String userName) {
        ReproducibleRandom r = new ReproducibleRandom(0);
        Map<String, Object> playerInfo =
                Map.of("hp", r.next(), "stamina", r.next(), "actionInterval", r.next(), "seed", r.next());
        return this.bookOfAdventureServiceClient.create(userName, playerInfo);
    }

    public Mono<PlayerDto> getPlayerInfo(String userId) {
        return this.bookOfAdventureServiceClient.getPlayer(userId);
    }
}