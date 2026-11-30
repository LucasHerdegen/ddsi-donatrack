package com.donatrack.frontend.dto.api;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true, value = {"pageable", "sort"})
public class RestPage<T> extends PageImpl<T> {

    private static final long serialVersionUID = 1L;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public RestPage(
            @JsonProperty("content") List<T> content,
            @JsonProperty("number") int number,
            @JsonProperty("size") int size,
            @JsonProperty("totalElements") Long totalElements) {
        super(
            content != null ? content : List.of(),
            PageRequest.of(Math.max(0, number), size > 0 ? size : 10),
            totalElements != null ? totalElements : (content != null ? content.size() : 0)
        );
    }

    public RestPage(List<T> content) {
        super(content != null ? content : List.of());
    }

    public RestPage() {
        super(List.of());
    }
}
