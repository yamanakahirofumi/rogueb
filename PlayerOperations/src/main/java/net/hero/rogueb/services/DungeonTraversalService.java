package net.hero.rogueb.services;

import net.hero.rogueb.bookofadventureclient.BookOfAdventureServiceClient;
import net.hero.rogueb.bookofadventureclient.o.PlayerDto;
import net.hero.rogueb.converts.Convert;
import net.hero.rogueb.dungeonclient.DungeonServiceClient;
import net.hero.rogueb.dungeonclient.o.MoveEnum;
import net.hero.rogueb.worldclient.WorldServiceClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

import java.util.Map;

@Service
public class DungeonTraversalService {
    private final WorldServiceClient worldServiceClient;
    private final BookOfAdventureServiceClient bookOfAdventureServiceClient;
    private final DungeonServiceClient dungeonServiceClient;

    public DungeonTraversalService(WorldServiceClient worldServiceClient,
                                   BookOfAdventureServiceClient bookOfAdventureServiceClient,
                                   DungeonServiceClient dungeonServiceClient) {
        this.worldServiceClient = worldServiceClient;
        this.bookOfAdventureServiceClient = bookOfAdventureServiceClient;
        this.dungeonServiceClient = dungeonServiceClient;
    }

    public Mono<Map<String, String>> gotoDungeon(String userId) {
        Mono<PlayerDto> playerDtoMono = this.bookOfAdventureServiceClient.getPlayer(userId);
        Mono<Map<String, Object>> locationDtoMono = this.worldServiceClient.getStartDungeon()
                .flatMap(dungeonInfo -> this.dungeonServiceClient.gotoDungeon(dungeonInfo.id(), userId))
                .map(Convert::dungeonLocation2PlayerLocation);
        return Mono.zip(playerDtoMono, locationDtoMono)
                .doOnNext(tuple -> tuple.getT1().setLocation(tuple.getT2()))
                .map(Tuple2::getT1)
                .flatMap(this.bookOfAdventureServiceClient::save)
                .map(it -> Map.of("key", "Hello World"));
    }

    public Mono<Map<String, Boolean>> move(String userId, MoveEnum moveEnum) {
        return this.bookOfAdventureServiceClient.getPlayer(userId)
                .flatMap(playerDto -> Mono.zip(Mono.just(playerDto),
                        this.dungeonServiceClient.move(Convert.playDto2DungeonLocation(playerDto), moveEnum)))
                .doOnNext(tuple -> Convert.changeLocation(tuple.getT1(), tuple.getT2()))
                .map(Tuple2::getT1)
                .flatMap(this.bookOfAdventureServiceClient::save)
                .map(it -> Map.of("result", true));
    }

    public Mono<Map<String, Boolean>> downStairs(String userId) {
        return this.bookOfAdventureServiceClient.getPlayer(userId)
                .flatMap(playerDto -> Mono.zip(Mono.just(playerDto),
                        this.dungeonServiceClient.downStairs(Convert.playDto2DungeonLocation(playerDto))))
                .map(tuple -> {
                    tuple.getT1().setLocation(Convert.dungeonLocation2PlayerLocation(tuple.getT2()));
                    return tuple.getT1();
                })
                .flatMap(this.bookOfAdventureServiceClient::save)
                .map(it -> Map.of("result", true));
    }

    public Mono<Map<String, Boolean>> upStairs(String userId) {
        return this.bookOfAdventureServiceClient.getPlayer(userId)
                .flatMap(playerDto -> Mono.zip(Mono.just(playerDto),
                        this.dungeonServiceClient.upStairs(Convert.playDto2DungeonLocation(playerDto))))
                .map(tuple -> {
                    tuple.getT1().setLocation(Convert.dungeonLocation2PlayerLocation(tuple.getT2()));
                    return tuple.getT1();
                })
                .flatMap(this.bookOfAdventureServiceClient::save)
                .map(it -> Map.of("result", true));
    }
}