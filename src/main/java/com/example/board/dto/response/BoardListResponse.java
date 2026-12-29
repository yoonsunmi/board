package com.example.board.dto.response;

import com.example.board.dto.query.BoardListDto;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BoardListResponse {

    private final Long id;
    private final String title;
    private final String writer;

    // query dto -> response dto
    public static BoardListResponse from(BoardListDto boardListDto) {
        return BoardListResponse.builder()
                .id(boardListDto.id())
                .title(boardListDto.title())
                .writer(boardListDto.writer())
                .build();
    }

}
