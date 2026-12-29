package com.example.board.dto.response;

import lombok.Builder;

import java.util.List;

@Builder
public record BoardPageResponse (
        int page,
        int size,
        int totalPages,
        boolean firstPage,
        boolean lastPage,
        List<BoardListResponse> content
) {

}
