package com.example.board.dto.response;

import com.example.board.entity.Board;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record BoardResponse (
        Long id,
        String title,
        String writer,
        String content,
        LocalDateTime createdAt,
        LocalDateTime modifiedAt
) {

    // entity -> dto
    public static BoardResponse from(Board board) {
        return BoardResponse.builder()
                .id(board.getId())
                .title(board.getTitle())
                .writer(board.getWriter())
                .content(board.getContent())
                .createdAt(board.getCreatedAt())
                .modifiedAt(board.getModifiedAt())
                .build();
    }

}
