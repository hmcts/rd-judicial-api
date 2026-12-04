package uk.gov.hmcts.reform.judicialapi;

import io.restassured.response.Response;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.annotations.WithTag;
import net.serenitybdd.annotations.WithTags;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.codehaus.groovy.runtime.InvokerHelper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import uk.gov.hmcts.reform.judicialapi.elinks.controller.request.RefreshRoleRequest;
import uk.gov.hmcts.reform.judicialapi.elinks.response.UserProfileRefreshResponse;
import uk.gov.hmcts.reform.judicialapi.util.FeatureToggleConditionExtension;
import uk.gov.hmcts.reform.judicialapi.util.ToggleEnable;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.OK;

@ExtendWith(SerenityJUnit5Extension.class)
@SpringBootTest
@WithTags({@WithTag("testType:Functional")})
@Slf4j
public class JudicialRefreshUsersFunctionalTest extends AuthorizationFunctionalTest {

    public static final String REFRESH_USER = "JrdElinkController.refreshUserProfile";

    @DisplayName("Scenario: Get Judicial user based on page size and page number")
    @ParameterizedTest
    @ValueSource(strings = {"jrd-system-user", "jrd-admin"})
    @ExtendWith(FeatureToggleConditionExtension.class)
    @ToggleEnable(mapKey = REFRESH_USER, withFeature = true)
    void refreshUserProfileGet(String role) {

        RefreshRoleRequest refreshRoleRequest = RefreshRoleRequest.builder()
                .sidamIds(Collections.emptyList())
                .objectIds(List.of(
                        "85f3e8e4-609c-429a-9669-87396ffd9c33",
                        "41a029c9-8660-4664-89d7-d6735bcdc639",
                        "56709abc-d67e-41ae-9191-e064c40227bb"))
                .build();

        Response refreshResponse = judicialApiClient.refreshUserProfiles(refreshRoleRequest, 10, 0,
                "objectId", "ASC", role);

        if (OK.value() == refreshResponse.getStatusCode()) {
            List<UserProfileRefreshResponse> userProfiles = InvokerHelper.asList(refreshResponse.getBody()
                    .as(UserProfileRefreshResponse[].class));
            log.info("JRD get refreshResponse response: {}", userProfiles.get(0).getObjectId());
            assertNotNull(userProfiles.get(0).getObjectId());
        } else {
            assertEquals(NOT_FOUND.value(), refreshResponse.getStatusCode());
        }
    }
}
