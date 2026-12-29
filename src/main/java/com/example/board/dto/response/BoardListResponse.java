package com.example.board.dto.response;

import com.example.board.dto.query.BoardListDto;
import lombok.Builder;

@Builder
public record BoardListResponse (
        Long id,
        String title,
        String writer
) {

    // query dto -> response dto
    public static BoardListResponse from(BoardListDto boardListDto) {
        return BoardListResponse.builder()
                .id(boardListDto.id())
                .title(boardListDto.title())
                .writer(boardListDto.writer())
                .build();
    }

}
