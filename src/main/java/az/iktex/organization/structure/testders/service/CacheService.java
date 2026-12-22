package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Author;
import az.iktex.organization.structure.testders.entity.AuthorBook;
import az.iktex.organization.structure.testders.entity.Book;
import az.iktex.organization.structure.testders.entity.Course;
import az.iktex.organization.structure.testders.entity.Department;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.exception.NotFoundException;
import az.iktex.organization.structure.testders.response.CacheRegionResponse;
import az.iktex.organization.structure.testders.response.CacheStatsResponse;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.hibernate.stat.CacheRegionStatistics;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CacheService {

    private static final Map<String, Class<?>> ENTITY_REGIONS = Map.of(
            "departments", Department.class,
            "courses", Course.class,
            "authors", Author.class,
            "books", Book.class,
            "author-books", AuthorBook.class
    );

    private static final List<String> ALL_REGIONS = List.of(
            "departments", "courses", "authors", "books", "author-books",
            "author-authorBooks", "book-authorBooks", "default-query-results-region"
    );

    private final EntityManagerFactory entityManagerFactory;

    public CacheStatsResponse getStats() {
        Statistics statistics = getStatistics();
        List<CacheRegionResponse> regions = new ArrayList<>();
        for (String region : ALL_REGIONS) {
            // region hələ istifadə olunmayıbsa null qayıda bilər
            CacheRegionStatistics stats = statistics.getCacheRegionStatistics(region);
            if (stats != null) {
                regions.add(new CacheRegionResponse(region,
                        stats.getHitCount(), stats.getMissCount(), stats.getPutCount()));
            }
        }
        return new CacheStatsResponse(
                statistics.getSecondLevelCacheHitCount(),
                statistics.getSecondLevelCacheMissCount(),
                statistics.getSecondLevelCachePutCount(),
                statistics.getQueryCacheHitCount(),
                statistics.getQueryCacheMissCount(),
                regions);
    }

    public void clearAll() {
        // evictAll() yalnız entity region-larını təmizləyir, evictAllRegions() isə collection və query cache-i də
        entityManagerFactory.getCache().evictAll();
        entityManagerFactory.unwrap(SessionFactory.class).getCache().evictAllRegions();
    }

    public void clearRegion(String region) {
        Class<?> entityClass = ENTITY_REGIONS.get(region);
        if (entityClass == null) {
            throw new NotFoundException(ErrorCode.CACHE_REGION_NOT_FOUND, region);
        }
        entityManagerFactory.getCache().evict(entityClass);
    }

    public void clearStats() {
        getStatistics().clear();
    }

    private Statistics getStatistics() {
        return entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    }
}
