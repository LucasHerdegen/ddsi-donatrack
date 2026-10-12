package com.donatrack.frontend.dto.api.incentivos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RankingQuery {

    @Builder.Default
    private Integer page = 1;

    @Builder.Default
    private Integer size = 6;

    public MultiValueMap<String, String> toQueryParams() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        int p = (page != null && page > 0) ? page : 1;
        int s = (size != null && size > 0) ? size : 6;
        params.add("page", String.valueOf(p));
        params.add("size", String.valueOf(s));
        return params;
    }
}
