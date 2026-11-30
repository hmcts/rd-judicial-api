package uk.gov.hmcts.reform.judicialapi.util;

import feign.Request;
import feign.RequestTemplate;
import feign.Response;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import tools.jackson.core.type.TypeReference;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class JsonFeignResponseUtilTest {

    @Test
    void toResponseEntityReadsTypedBodyAndCopiesHeaders() {
        Response response = Response.builder()
                .status(200)
                .request(Request.create(Request.HttpMethod.GET, "url",
                        new HashMap<>(), null, new RequestTemplate()))
                .headers(Map.of("X-Test", List.of("present")))
                .body("{\"name\":\"Ada\"}", StandardCharsets.UTF_8)
                .build();

        ResponseEntity<Object> entity = JsonFeignResponseUtil.toResponseEntity(
                response, new TypeReference<Map<String, String>>() { });

        assertThat(entity.getStatusCode().value()).isEqualTo(200);
        assertThat(entity.getHeaders().getFirst("X-Test")).isEqualTo("present");
        assertThat(entity.getBody()).isEqualTo(Map.of("name", "Ada"));
    }
}
