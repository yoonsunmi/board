package com.example.board.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class BoardPageResponse {

    private final int page;
    private final int size;
    private final int totalPages;
    private final boolean firstPage;
    private final boolean lastPage;
    private final List<BoardListResponse> content;

}
