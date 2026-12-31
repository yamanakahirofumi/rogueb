package net.hero.rogueb.services;

import net.hero.rogueb.bag.Bag;
import net.hero.rogueb.bookofadventureclient.BookOfAdventureServiceClient;
import net.hero.rogueb.bookofadventureclient.o.PlayerDto;
import net.hero.rogueb.converts.Convert;
import net.hero.rogueb.dungeonclient.DungeonServiceClient;
import net.hero.rogueb.objectclient.ObjectServiceClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

import java.util.ArrayList;
import java.util.Map;

@Service
public class PlayerPickupService {
    private final BookOfAdventureServiceClient bookOfAdventureServiceClient;
    private final DungeonServiceClient dungeonServiceClient;
    private final ObjectServiceClient objectServiceClient;

    public PlayerPickupService(BookOfAdventureServiceClient bookOfAdventureServiceClient,
                               DungeonServiceClient dungeonServiceClient,
                               ObjectServiceClient objectServiceClient) {
        this.bookOfAdventureServiceClient = bookOfAdventureServiceClient;
        this.dungeonServiceClient = dungeonServiceClient;
        this.objectServiceClient = objectServiceClient;
    }

    public Mono<Map<String, Object>> pickup(String userId) {
        return this.bookOfAdventureServiceClient.getPlayer(userId)
                .flatMap(playerDto -> Mono.zip(Mono.just(playerDto),
                        this.dungeonServiceClient.whatIsOnMyFeet(Convert.playDto2DungeonLocation(playerDto))))
                .flatMap(tuple -> switch (tuple.getT2()) {
                    case None -> Mono.just(Map.of("result", false, "message", "NoObjectOnTheFloor"));
                    case Gold -> this.pickupGold(tuple.getT1());
                    case Object -> this.pickupObject(tuple.getT1());
                });
    }

    private Mono<Map<String, Object>> pickupGold(PlayerDto playerDto) {
        return this.dungeonServiceClient.pickUpGold(Convert.playDto2DungeonLocation(playerDto))
                .doOnNext(gold -> playerDto.setGold(playerDto.getGold() + gold.gold()))
                .doOnNext(_ -> this.bookOfAdventureServiceClient.save(playerDto))
                .map(gold -> Map.<String, Object>of("result", true, "type", 1, "gold", gold.gold()))
                .onErrorResume(_ -> Mono.just(Map.of("result", false, "message", "NoObjectOnTheFloor")));
    }

    private Mono<Map<String, Object>> pickupObject(PlayerDto playerDto) {
        return this.bookOfAdventureServiceClient.getItemList(playerDto.getId())
                .collectList()
                .flatMap(this.objectServiceClient::getObjects)
                .map(thingMap -> {
                    Bag bag = new Bag();
                    bag.setContents(new ArrayList<>(thingMap.values()));
                    return bag;
                })
                .flatMap(bag -> Mono.zip(Mono.just(bag),
                        this.dungeonServiceClient.pickUpObject(Convert.playDto2DungeonLocation(playerDto))))
                .flatMap(tuple -> pickUpObjectExecute(playerDto, tuple));
    }

    private Mono<Map<String, Object>> pickUpObjectExecute(PlayerDto playerDto, Tuple2<Bag, String> tuple) {
        if (tuple.getT1().getEmptySize() <= 0) {
            return Mono.just(Map.of("result", false, "message", "BagNoEmpty"));
        } else if (tuple.getT2().isEmpty()) {
            return Mono.just(Map.of("result", false, "message", "NoObjectOnTheFloor"));
        } else {
            var objectIdList = tuple.getT1().getThingIdList();
            objectIdList.add(tuple.getT2());
            return this.bookOfAdventureServiceClient.changeObject(playerDto.getId(), objectIdList)
                    .flatMap(_ -> this.objectServiceClient.addHistory(tuple.getT2(), this.createMessageForPickUp(playerDto)))
                    .flatMap(it -> this.objectServiceClient.getObjectInfo(it.instanceId()))
                    .map(thingInfo -> Map.of("result", true, "type", 2, "itemName", thingInfo.name()));
        }
    }

    private String createMessageForPickUp(PlayerDto playerDto) {
        return "player: " + playerDto.getName() + "が取得";
    }
}