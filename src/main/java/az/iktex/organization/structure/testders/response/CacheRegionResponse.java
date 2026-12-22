package az.iktex.organization.structure.testders.response;

public record CacheRegionResponse(
        String region,
        long hitCount,
        long missCount,
        long putCount
) {
}
