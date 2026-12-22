package az.iktex.organization.structure.testders.response;

import java.util.List;

public record CacheStatsResponse(
        long hitCount,
        long missCount,
        long putCount,
        long queryCacheHitCount,
        long queryCacheMissCount,
        List<CacheRegionResponse> regions
) {
}
