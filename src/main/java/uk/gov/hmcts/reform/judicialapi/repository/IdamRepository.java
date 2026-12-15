package uk.gov.hmcts.reform.judicialapi.repository;

import com.github.benmanes.caffeine.cache.Cache;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.stereotype.Component;
import uk.gov.hmcts.reform.idam.client.IdamClient;
import uk.gov.hmcts.reform.idam.client.models.UserInfo;
import uk.gov.hmcts.reform.judicialapi.controller.advice.UnauthorizedException;
import uk.gov.hmcts.reform.judicialapi.elinks.feign.IdamOpenIdFeignClient;

import static java.util.Objects.requireNonNull;

@Component
@Slf4j
public class IdamRepository {

    @Value("${loggingComponentName}")
    private String loggingComponentName;

    private final IdamClient idamClient;
    private final IdamOpenIdFeignClient idamOpenIdFeignClient;
    private final CacheManager cacheManager;

    @Value("${idam.oidc.use_oidc_api:false}")
    private boolean useOidcApi;

    @Autowired
    public IdamRepository(IdamClient idamClient,
                          IdamOpenIdFeignClient idamOpenIdFeignClient,
                          CacheManager cacheManager) {
        this.idamClient = idamClient;
        this.idamOpenIdFeignClient = idamOpenIdFeignClient;
        this.cacheManager = cacheManager;
    }

    @Cacheable(value = "token")
    public UserInfo getUserInfo(String jwtToken) {
        CaffeineCache caffeineCache = (CaffeineCache) cacheManager.getCache("token");
        Cache<Object, Object> nativeCache = requireNonNull(caffeineCache).getNativeCache();

        log.info("{}:: generating Bearer Token, current size of cache: "
                + nativeCache.estimatedSize(), loggingComponentName);


        try {
            String bearerToken = "Bearer " + jwtToken;
            UserInfo userInfo;
            if (useOidcApi) {
                userInfo = idamOpenIdFeignClient.retrieveUserInfo(bearerToken);
            } else {
                userInfo = idamClient.getUserInfo(bearerToken);
            }
            return userInfo;
        } catch (FeignException feignException) {
            log.error("FeignException Unauthorized: retrieve user info ", feignException);
            throw new UnauthorizedException("User is not authorized", feignException);
        }
    }

}
