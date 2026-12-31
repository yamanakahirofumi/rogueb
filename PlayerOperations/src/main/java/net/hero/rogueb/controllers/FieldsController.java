package net.hero.rogueb.controllers;

import net.hero.rogueb.bookofadventureclient.o.PlayerDto;
import net.hero.rogueb.dungeonclient.o.DisplayData;
import net.hero.rogueb.dungeonclient.o.MoveEnum;
import net.hero.rogueb.services.DungeonTraversalService;
import net.hero.rogueb.services.FieldsService;
import net.hero.rogueb.services.PlayerLifecycleService;
import net.hero.rogueb.services.PlayerPickupService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class FieldsController {

    private final FieldsService fieldsService;
    private final PlayerLifecycleService playerLifecycleService;
    private final DungeonTraversalService dungeonTraversalService;
    private final PlayerPickupService playerPickupService;

    FieldsController(FieldsService fieldsService,
                     PlayerLifecycleService playerLifecycleService,
                     DungeonTraversalService dungeonTraversalService,
                     PlayerPickupService playerPickupService) {
        this.fieldsService = fieldsService;
        this.playerLifecycleService = playerLifecycleService;
        this.dungeonTraversalService = dungeonTraversalService;
        this.playerPickupService = playerPickupService;
    }

    @GetMapping("/user/name/{userName}/exist")
    public Mono<Boolean> existPlayer(@PathVariable("userName") String userName) {
        return this.playerLifecycleService.existPlayer(userName);
    }

    @PostMapping("/user/name/{userName}")
    public Mono<String> create(@PathVariable("userName") String userName) {
        return this.playerLifecycleService.create(userName);
    }

    @GetMapping("/player/{userId}")
    public Mono<PlayerDto> getPlayerInfo(@PathVariable("userId") String userId){
        return this.playerLifecycleService.getPlayerInfo(userId);
    }

    @PostMapping("/player/{userId}/command/dungeon/default")
    public Mono<Map<String, String>> gotoDungeon(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.gotoDungeon(userId);
    }

    @PutMapping("/player/{userId}/command/top")
    public Mono<Map<String, Boolean>> top(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.move(userId, MoveEnum.Top);
    }

    @PutMapping("/player/{userId}/command/down")
    public Mono<Map<String, Boolean>> down(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.move(userId, MoveEnum.Down);
    }

    @PutMapping("/player/{userId}/command/right")
    public Mono<Map<String, Boolean>> right(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.move(userId, MoveEnum.Right);
    }

    @PutMapping("/player/{userId}/command/left")
    public Mono<Map<String, Boolean>> left(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.move(userId, MoveEnum.Left);
    }

    @PutMapping("/player/{userId}/command/top-right")
    public Mono<Map<String, Boolean>> topRight(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.move(userId, MoveEnum.TopRight);
    }

    @PutMapping("/player/{userId}/command/top-left")
    public Mono<Map<String, Boolean>> topLeft(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.move(userId, MoveEnum.TopLeft);
    }

    @PutMapping("/player/{userId}/command/down-right")
    public Mono<Map<String, Boolean>> downRight(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.move(userId, MoveEnum.DownRight);
    }

    @PutMapping("/player/{userId}/command/down-left")
    public Mono<Map<String, Boolean>> downLeft(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.move(userId, MoveEnum.DownLeft);
    }

    @PutMapping("/player/{userId}/command/pickup")
    public Mono<Map<String, Object>> pickUp(@PathVariable("userId") String userId) {
        return this.playerPickupService.pickup(userId);
    }

    @PutMapping("/player/{userId}/command/downStairs")
    public Mono<Map<String, Boolean>> downStairs(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.downStairs(userId);
    }

    @PutMapping("/player/{userId}/command/upStairs")
    public Mono<Map<String, Boolean>> upStairs(@PathVariable("userId") String userId) {
        return this.dungeonTraversalService.upStairs(userId);
    }

    @GetMapping("/fields/{userId}")
    public Flux<DisplayData> getFields(@PathVariable("userId") String userId) {
        return this.fieldsService.getFields(userId);
    }

    @GetMapping("/fields/{userId}/now")
    public Flux<DisplayData> getFieldsNow(@PathVariable("userId") String userId) {
        return this.fieldsService.getFieldsNow(userId);
    }

    @GetMapping("fields/{userId}/info")
    public Mono<Map<String, String>> getDungeonInfo(@PathVariable("userId") String userId) {
        return this.fieldsService.getDungeonInfo(userId);
    }
}
