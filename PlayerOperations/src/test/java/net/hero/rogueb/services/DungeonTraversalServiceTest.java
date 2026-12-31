package net.hero.rogueb.services;

import net.hero.rogueb.bookofadventureclient.BookOfAdventureServiceClient;
import net.hero.rogueb.bookofadventureclient.o.PlayerDto;
import net.hero.rogueb.dungeonclient.DungeonServiceClient;
import net.hero.rogueb.dungeonclient.o.Coordinate2D;
import net.hero.rogueb.dungeonclient.o.DungeonLocation;
import net.hero.rogueb.dungeonclient.o.MoveEnum;
import net.hero.rogueb.worldclient.WorldServiceClient;
import net.hero.rogueb.worldclient.o.DungeonInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DungeonTraversalServiceTest {
    private static final String USER_ID = "player-1";
    private static final DungeonLocation INITIAL_LOCATION =
            new DungeonLocation("dungeon-1", USER_ID, 1, new Coordinate2D(3, 4));

    @Mock
    private WorldServiceClient worldServiceClient;

    @Mock
    private BookOfAdventureServiceClient bookOfAdventureServiceClient;

    @Mock
    private DungeonServiceClient dungeonServiceClient;

    @InjectMocks
    private DungeonTraversalService dungeonTraversalService;

    @Test
    void gotoDungeonResolvesStartAndSavesPlayerLocation() {
        PlayerDto playerDto = playerAt(INITIAL_LOCATION);
        DungeonLocation destination = new DungeonLocation("dungeon-start", USER_ID, 0, new Coordinate2D(8, 9));
        when(this.bookOfAdventureServiceClient.getPlayer(USER_ID)).thenReturn(Mono.just(playerDto));
        when(this.worldServiceClient.getStartDungeon()).thenReturn(Mono.just(new DungeonInfo("dungeon-start", "Start")));
        when(this.dungeonServiceClient.gotoDungeon("dungeon-start", USER_ID)).thenReturn(Mono.just(destination));
        when(this.bookOfAdventureServiceClient.save(playerDto)).thenReturn(Mono.just("saved"));

        assertEquals(Map.of("key", "Hello World"), this.dungeonTraversalService.gotoDungeon(USER_ID).block());
        assertEquals(Map.of("dungeonId", "dungeon-start", "level", 0, "x", 8, "y", 9), playerDto.getLocation());
        verify(this.bookOfAdventureServiceClient).save(playerDto);
    }

    @Test
    void moveUpdatesPlayerLocationAndReturnsSuccess() {
        PlayerDto playerDto = playerAt(INITIAL_LOCATION);
        Coordinate2D destination = new Coordinate2D(4, 4);
        when(this.bookOfAdventureServiceClient.getPlayer(USER_ID)).thenReturn(Mono.just(playerDto));
        when(this.dungeonServiceClient.move(INITIAL_LOCATION, MoveEnum.Right)).thenReturn(Mono.just(destination));
        when(this.bookOfAdventureServiceClient.save(playerDto)).thenReturn(Mono.just("saved"));

        assertEquals(Map.of("result", true), this.dungeonTraversalService.move(USER_ID, MoveEnum.Right).block());
        assertEquals(Map.of("dungeonId", "dungeon-1", "level", 1, "x", 4, "y", 4), playerDto.getLocation());
        verify(this.dungeonServiceClient).move(INITIAL_LOCATION, MoveEnum.Right);
        verify(this.bookOfAdventureServiceClient).save(playerDto);
    }

    @Test
    void downStairsUpdatesPlayerLocation() {
        assertStairsTraversal(true);
    }

    @Test
    void upStairsUpdatesPlayerLocation() {
        assertStairsTraversal(false);
    }

    private void assertStairsTraversal(boolean down) {
        PlayerDto playerDto = playerAt(INITIAL_LOCATION);
        DungeonLocation destination = new DungeonLocation("dungeon-1", USER_ID, down ? 2 : 0,
                new Coordinate2D(7, 6));
        when(this.bookOfAdventureServiceClient.getPlayer(USER_ID)).thenReturn(Mono.just(playerDto));
        if (down) {
            when(this.dungeonServiceClient.downStairs(INITIAL_LOCATION)).thenReturn(Mono.just(destination));
        } else {
            when(this.dungeonServiceClient.upStairs(INITIAL_LOCATION)).thenReturn(Mono.just(destination));
        }
        when(this.bookOfAdventureServiceClient.save(playerDto)).thenReturn(Mono.just("saved"));

        var result = down ? this.dungeonTraversalService.downStairs(USER_ID)
                : this.dungeonTraversalService.upStairs(USER_ID);

        assertEquals(Map.of("result", true), result.block());
        assertEquals(Map.of("dungeonId", "dungeon-1", "level", down ? 2 : 0, "x", 7, "y", 6),
                playerDto.getLocation());
        if (down) {
            verify(this.dungeonServiceClient).downStairs(INITIAL_LOCATION);
        } else {
            verify(this.dungeonServiceClient).upStairs(INITIAL_LOCATION);
        }
        verify(this.bookOfAdventureServiceClient).save(playerDto);
    }

    private PlayerDto playerAt(DungeonLocation location) {
        PlayerDto playerDto = new PlayerDto();
        playerDto.setId(USER_ID);
        playerDto.setLocation(Map.of("dungeonId", location.dungeonId(), "level", location.level(),
                "x", location.coordinate2D().x(), "y", location.coordinate2D().y()));
        return playerDto;
    }
}