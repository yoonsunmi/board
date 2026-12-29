package com.example.board.repository;

import com.example.board.dto.response.BoardListResponse;
import com.example.board.entity.Board;
import com.example.board.enums.SearchType;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static com.example.board.entity.QBoard.board;

@RequiredArgsConstructor
@Repository
public class BoardQueryRepository {

    private final JPAQueryFactory jpaQueryFactory;

    public List<BoardListResponse> findAll(int page, int size, String keyword, SearchType searchType) {
        return jpaQueryFactory
                .select(Projections.constructor(BoardListResponse.class, board.id, board.title, board.writer))
                .from(board)
                .where(searchCondition(keyword, searchType))
                .orderBy(board.id.desc())
                .offset((long) page * size)
                .limit(size)
                .fetch();
    }

    private BooleanExpression searchCondition(String keyword, SearchType searchType) {
        if (searchType == null || keyword == null || keyword.isBlank()) {
            return null;
        }

        return switch (searchType) {
            case TITLE -> board.title.containsIgnoreCase(keyword);
            case CONTENT -> board.content.containsIgnoreCase(keyword);
            case WRITER -> board.writer.containsIgnoreCase(keyword);
            case TITLE_CONTENT ->
                    board.title.containsIgnoreCase(keyword).or(board.content.containsIgnoreCase(keyword));
        };
    }

    public long count(String keyword, SearchType searchType) {
        Long count = jpaQueryFactory
                .select(board.count())
                .from(board)
                .where(searchCondition(keyword, searchType))
                .fetchOne();

        return count == null ? 0 : count;
    }

    public Optional<Board> findById(Long id) {
        Board result = jpaQueryFactory
                .selectFrom(board)
                .where(board.id.eq(id))
                .fetchOne();

        return Optional.ofNullable(result);
    }

}
