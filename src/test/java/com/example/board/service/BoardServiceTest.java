package com.example.board.service;

import com.example.board.dto.response.BoardListResponse;
import com.example.board.dto.response.BoardPageResponse;
import com.example.board.enums.ErrorCode;
import com.example.board.enums.SearchType;
import com.example.board.exception.BoardException;
import com.example.board.repository.BoardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class BoardServiceTest {

    @Autowired
    private BoardService boardService;

    @Autowired
    private BoardRepository boardRepository;

    @BeforeEach
    void setUp() {
        boardRepository.deleteAllInBatch();
    }

    @Test
    @DisplayName("첫 페이지는 최신 글부터 size만큼 조회한다")
    void getFirstPage() {
        createBoards(25);

        BoardPageResponse result = boardService.getList(0, 10, null, SearchType.TITLE);

        assertThat(titles(result)).hasSize(10).startsWith("제목 25", "제목 24").endsWith("제목 16");
        assertThat(result.totalPages()).isEqualTo(3);
        assertThat(result.firstPage()).isTrue();
        assertThat(result.lastPage()).isFalse();
    }

    @Test
    @DisplayName("마지막 페이지는 남은 글만 조회한다")
    void getLastPage() {
        createBoards(25);

        BoardPageResponse result = boardService.getList(2, 10, null, SearchType.TITLE);

        assertThat(titles(result)).containsExactly("제목 5", "제목 4", "제목 3", "제목 2", "제목 1");
        assertThat(result.firstPage()).isFalse();
        assertThat(result.lastPage()).isTrue();
    }

    @Test
    @DisplayName("전체 페이지를 넘는 요청은 마지막 페이지를 조회한다")
    void getPageOverTotalPages() {
        createBoards(20);

        BoardPageResponse result = boardService.getList(2, 10, null, SearchType.TITLE);

        assertThat(result.page()).isEqualTo(1);
        assertThat(titles(result)).hasSize(10).startsWith("제목 10");
        assertThat(result.lastPage()).isTrue();
    }

    @Test
    @DisplayName("게시글이 없으면 빈 목록을 조회한다")
    void getEmptyList() {
        BoardPageResponse result = boardService.getList(0, 10, null, SearchType.TITLE);

        assertThat(result.content()).isEmpty();
        assertThat(result.totalPages()).isZero();
        assertThat(result.firstPage()).isTrue();
        assertThat(result.lastPage()).isTrue();
    }

    @Test
    @DisplayName("페이지가 음수이거나 size가 1보다 작으면 예외가 발생한다")
    void getInvalidPage() {
        assertPageNotFound(-1, 10);
        assertPageNotFound(0, 0);
    }

    @Test
    @DisplayName("검색 조건에 맞는 게시글만 조회한다")
    void searchByType() {
        boardService.create("spring 제목", "홍길동", "내용");
        boardService.create("제목", "spring 작성자", "내용");
        boardService.create("다른 제목", "홍길동", "spring 내용");

        assertThat(search("spring", SearchType.TITLE)).containsExactly("spring 제목");
        assertThat(search("spring", SearchType.WRITER)).containsExactly("제목");
        assertThat(search("spring", SearchType.CONTENT)).containsExactly("다른 제목");
        assertThat(search("spring", SearchType.TITLE_CONTENT)).containsExactly("다른 제목", "spring 제목");
    }

    @Test
    @DisplayName("대소문자를 구분하지 않고 검색한다")
    void searchIgnoreCase() {
        boardService.create("Spring Boot", "홍길동", "내용");

        assertThat(search("sPRING", SearchType.TITLE)).containsExactly("Spring Boot");
    }

    @Test
    @DisplayName("검색어가 비어 있으면 전체 게시글을 조회한다")
    void searchBlankKeyword() {
        boardService.create("첫번째", "홍길동", "내용");
        boardService.create("두번째", "홍길동", "내용");

        assertThat(search(null, SearchType.TITLE)).hasSize(2);
        assertThat(search("", SearchType.TITLE)).hasSize(2);
        assertThat(search(" ", SearchType.TITLE)).hasSize(2);
    }

    @Test
    @DisplayName("검색 결과가 없으면 빈 목록을 조회한다")
    void searchNoResult() {
        createBoards(3);

        assertThat(search("없는 검색어", SearchType.TITLE)).isEmpty();
    }

    @Test
    @DisplayName("전체 페이지 수는 검색 결과를 기준으로 계산한다")
    void searchWithPaging() {
        createBoards(15);
        for (int i = 1; i <= 12; i++) {
            boardService.create("spring " + i, "홍길동", "내용");
        }

        BoardPageResponse result = boardService.getList(1, 10, "spring", SearchType.TITLE);

        assertThat(result.totalPages()).isEqualTo(2);
        assertThat(titles(result)).containsExactly("spring 2", "spring 1");
        assertThat(result.lastPage()).isTrue();
    }

    private void createBoards(int count) {
        for (int i = 1; i <= count; i++) {
            boardService.create("제목 " + i, "작성자", "내용");
        }
    }

    private List<String> search(String keyword, SearchType searchType) {
        return titles(boardService.getList(0, 10, keyword, searchType));
    }

    private List<String> titles(BoardPageResponse response) {
        return response.content().stream()
                .map(BoardListResponse::title)
                .toList();
    }

    private void assertPageNotFound(int page, int size) {
        assertThatThrownBy(() -> boardService.getList(page, size, null, SearchType.TITLE))
                .isInstanceOf(BoardException.class)
                .hasMessage(ErrorCode.PAGE_NOT_FOUND.getMessage());
    }

}
