package com.example.board.dto.request;

import com.example.board.enums.SearchType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoardPageRequest {

    private int page = 0;
    private int size = 10;

    private String keyword;
    private SearchType type = SearchType.TITLE;

}
