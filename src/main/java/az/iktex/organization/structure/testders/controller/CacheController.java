package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.response.CacheStatsResponse;
import az.iktex.organization.structure.testders.service.CacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cache")
@RequiredArgsConstructor
public class CacheController {

    private final CacheService cacheService;

    @GetMapping("/stats")
    public CacheStatsResponse getStats() {
        return cacheService.getStats();
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearAll() {
        cacheService.clearAll();
    }

    @DeleteMapping("/{region}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearRegion(@PathVariable String region) {
        cacheService.clearRegion(region);
    }

    @DeleteMapping("/stats")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearStats() {
        cacheService.clearStats();
    }
}
