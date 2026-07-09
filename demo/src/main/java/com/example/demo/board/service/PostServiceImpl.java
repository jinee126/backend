package com.example.demo.board.service;

import com.example.demo.board.converter.PostConverters;
import com.example.demo.board.dto.PostResponse;
import com.example.demo.board.repository.PostRepository;
import com.example.demo.common.ApiPageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 게시판 조회 로직. (WebFlux/R2DBC)
 * <p>
 * 리액티브 페이징에서는 {@code Page} 를 직접 얻을 수 없으므로:
 * <ol>
 *     <li>{@code findAllBy(Pageable)} 로 현재 페이지 데이터를 논블로킹 조회</li>
 *     <li>{@code count()} 로 전체 건수를 논블로킹 조회</li>
 *     <li>{@link Mono#zip} 으로 둘을 합쳐 {@link ApiPageResponse} 로 조립</li>
 * </ol>
 */
@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final PostConverters postConverters;

    public PostServiceImpl(PostRepository postRepository, PostConverters postConverters) {
        this.postRepository = postRepository;
        this.postConverters = postConverters;
    }

    @Override
    public Mono<ApiPageResponse<PostResponse>> getPosts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Mono<List<PostResponse>> contentMono = postRepository.findAllBy(pageable)
                .map(postConverters::converts)
                .collectList();
        Mono<Long> totalMono = postRepository.count();

        return Mono.zip(contentMono, totalMono)
                .map(tuple -> {
                    List<PostResponse> content = tuple.getT1();
                    long totalElements = tuple.getT2();
                    int totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
                    boolean isLast = page >= totalPages - 1;
                    // ApiPageResponse.of 파라미터 순서(Kotlin 규격): content, totalElements, pageNumber, totalPages, currentPage, isLast
                    return ApiPageResponse.of(content, totalElements, page, totalPages, page, isLast);
                });
    }
}
