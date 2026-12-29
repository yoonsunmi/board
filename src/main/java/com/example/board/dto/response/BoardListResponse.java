package com.example.board.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BoardListResponse {

    private final Long id;
    private final String title;
    private final String writer;

}
