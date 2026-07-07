package com.example.fama.models.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginationResponse<T> implements Serializable {

        private List<T> content;
        private int page;
        private int limit;
        private long totalElements;
        private int totalPages;
        private boolean last;

}
