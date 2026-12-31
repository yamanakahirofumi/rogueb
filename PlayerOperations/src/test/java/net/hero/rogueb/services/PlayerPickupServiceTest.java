package net.hero.rogueb.services;

import net.hero.rogueb.bookofadventureclient.BookOfAdventureServiceClient;
import net.hero.rogueb.bookofadventureclient.o.PlayerDto;
import net.hero.rogueb.dungeon.base.o.ThingOverviewType;
import net.hero.rogueb.dungeonclient.DungeonServiceClient;
import net.hero.rogueb.dungeonclient.o.Coordinate2D;
import net.hero.rogueb.dungeonclient.o.DungeonLocation;
import net.hero.rogueb.dungeonclient.o.Gold;
import net.hero.rogueb.objectclient.ObjectServiceClient;
import net.hero.rogueb.objectclient.o.ThingInfo;
import net.hero.rogueb.objectclient.o.ThingSimple;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerPickupServiceTest {
    private static final String USER_ID = "player-1";
    private static final DungeonLocation LOCATION =
            new DungeonLocation("dungeon-1", USER_ID, 1, new Coordinate2D(3, 4));

    @Mock
    private BookOfAdventureServiceClient bookOfAdventureServiceClient;

    @Mock
    private DungeonServiceClient dungeonServiceClient;

    @Mock
    private ObjectServiceClient objectServiceClient;

    @InjectMocks
    private PlayerPickupService playerPickupService;

    @Test
    void pickupReturnsNoObjectMessageWhenFloorIsEmpty() {
        stubPlayer(playerAt(LOCATION));
        when(this.dungeonServiceClient.whatIsOnMyFeet(LOCATION)).thenReturn(Mono.just(ThingOverviewType.None));

        assertEquals(Map.of("result", false, "message", "NoObjectOnTheFloor"),
                this.playerPickupService.pickup(USER_ID).block());
        verify(this.dungeonServiceClient, never()).pickUpGold(LOCATION);
        verify(this.dungeonServiceClient, never()).pickUpObject(LOCATION);
    }

    @Test
    void pickupGoldAddsAmountAndReturnsGoldResult() {
        PlayerDto playerDto = playerAt(LOCATION);
        playerDto.setGold(10);
        stubPlayer(playerDto);
        when(this.dungeonServiceClient.whatIsOnMyFeet(LOCATION)).thenReturn(Mono.just(ThingOverviewType.Gold));
        when(this.dungeonServiceClient.pickUpGold(LOCATION)).thenReturn(Mono.just(new Gold(7)));

        assertEquals(Map.of("result", true, "type", 1, "gold", 7),
                this.playerPickupService.pickup(USER_ID).block());
        assertEquals(17, playerDto.getGold());
        verify(this.bookOfAdventureServiceClient).save(playerDto);
    }

    @Test
    void pickupGoldReturnsNoObjectMessageWhenDungeonPickupFails() {
        stubPlayer(playerAt(LOCATION));
        when(this.dungeonServiceClient.whatIsOnMyFeet(LOCATION)).thenReturn(Mono.just(ThingOverviewType.Gold));
        when(this.dungeonServiceClient.pickUpGold(LOCATION)).thenReturn(Mono.error(new IllegalStateException()));

        assertEquals(Map.of("result", false, "message", "NoObjectOnTheFloor"),
                this.playerPickupService.pickup(USER_ID).block());
        verify(this.bookOfAdventureServiceClient, never()).save(org.mockito.ArgumentMatchers.any(PlayerDto.class));
    }

    @Test
    void pickupObjectAddsItemToPlayerAndReturnsItemName() {
        PlayerDto playerDto = playerAt(LOCATION);
        playerDto.setName("Adventurer");
        stubPlayer(playerDto);
        when(this.dungeonServiceClient.whatIsOnMyFeet(LOCATION)).thenReturn(Mono.just(ThingOverviewType.Object));
        when(this.bookOfAdventureServiceClient.getItemList(USER_ID)).thenReturn(Flux.just("existing-item"));
        when(this.objectServiceClient.getObjects(anyCollection())).thenReturn(Mono.just(Map.of(
                "existing-item", new ThingSimple("existing-item", "object-1", "item"))));
        when(this.dungeonServiceClient.pickUpObject(LOCATION)).thenReturn(Mono.just("picked-item"));
        when(this.bookOfAdventureServiceClient.changeObject(USER_ID, java.util.List.of("existing-item", "picked-item")))
                .thenReturn(Mono.just("saved"));
        when(this.objectServiceClient.addHistory("picked-item", "player: Adventurerが取得"))
                .thenReturn(Mono.just(new ThingSimple("picked-item", "object-2", "item")));
        when(this.objectServiceClient.getObjectInfo("picked-item"))
                .thenReturn(Mono.just(new ThingInfo("picked-item", "Potion")));

        assertEquals(Map.of("result", true, "type", 2, "itemName", "Potion"),
                this.playerPickupService.pickup(USER_ID).block());
        verify(this.bookOfAdventureServiceClient).changeObject(USER_ID,
                java.util.List.of("existing-item", "picked-item"));
        verify(this.objectServiceClient).addHistory("picked-item", "player: Adventurerが取得");
    }

    @Test
    void pickupObjectReturnsNoObjectMessageWhenDungeonHasNoObject() {
        stubPlayer(playerAt(LOCATION));
        when(this.dungeonServiceClient.whatIsOnMyFeet(LOCATION)).thenReturn(Mono.just(ThingOverviewType.Object));
        when(this.bookOfAdventureServiceClient.getItemList(USER_ID)).thenReturn(Flux.empty());
        when(this.objectServiceClient.getObjects(anyCollection())).thenReturn(Mono.just(Map.of()));
        when(this.dungeonServiceClient.pickUpObject(LOCATION)).thenReturn(Mono.just(""));

        assertEquals(Map.of("result", false, "message", "NoObjectOnTheFloor"),
                this.playerPickupService.pickup(USER_ID).block());
        verify(this.bookOfAdventureServiceClient, never()).changeObject(eq(USER_ID), anyList());
    }

    private void stubPlayer(PlayerDto playerDto) {
        when(this.bookOfAdventureServiceClient.getPlayer(USER_ID)).thenReturn(Mono.just(playerDto));
    }

    private PlayerDto playerAt(DungeonLocation location) {
        PlayerDto playerDto = new PlayerDto();
        playerDto.setId(USER_ID);
        playerDto.setLocation(Map.of("dungeonId", location.dungeonId(), "level", location.level(),
                "x", location.coordinate2D().x(), "y", location.coordinate2D().y()));
        return playerDto;
    }
}