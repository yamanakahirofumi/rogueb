package net.hero.rogueb.services;

import net.hero.rogueb.bookofadventureclient.BookOfAdventureServiceClient;
import net.hero.rogueb.bookofadventureclient.o.PlayerDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatcher;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerLifecycleServiceTest {
    private static final String USER_NAME = "Adventurer";
    private static final String USER_ID = "player-1";

    @Mock
    private BookOfAdventureServiceClient bookOfAdventureServiceClient;

    @InjectMocks
    private PlayerLifecycleService playerLifecycleService;

    @Test
    void existPlayerReturnsClientResult() {
        when(this.bookOfAdventureServiceClient.exist(USER_NAME)).thenReturn(Mono.just(true));

        assertEquals(true, this.playerLifecycleService.existPlayer(USER_NAME).block());
        verify(this.bookOfAdventureServiceClient).exist(USER_NAME);
    }

    @Test
    void createPassesGeneratedPlayerInfoToClient() {
        when(this.bookOfAdventureServiceClient.create(eq(USER_NAME), argThat(hasInitialPlayerInfo())))
                .thenReturn(Mono.just(USER_ID));

        assertEquals(USER_ID, this.playerLifecycleService.create(USER_NAME).block());
    }

    @Test
    void getPlayerInfoReturnsClientPlayer() {
        PlayerDto playerDto = new PlayerDto();
        playerDto.setId(USER_ID);
        when(this.bookOfAdventureServiceClient.getPlayer(USER_ID)).thenReturn(Mono.just(playerDto));

        assertEquals(playerDto, this.playerLifecycleService.getPlayerInfo(USER_ID).block());
        verify(this.bookOfAdventureServiceClient).getPlayer(USER_ID);
    }

    private ArgumentMatcher<Map<String, Object>> hasInitialPlayerInfo() {
        return playerInfo -> playerInfo.keySet().equals(Set.of("hp", "stamina", "actionInterval", "seed"))
                && playerInfo.values().stream().allMatch(Number.class::isInstance);
    }
}