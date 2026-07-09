package com.example.demo.board;

import com.example.demo.board.entity.Post;
import com.example.demo.board.repository.PostRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 게시판 데모용 샘플 데이터 시더.
 * <p>
 * 페이지네이션을 확인할 수 있도록 여러 페이지 분량(23건)을 시딩한다.
 * (기존 {@code DemoDataSeeder} 와 동일하게 비어 있을 때만 1회 시딩)
 */
@Component
public class BoardDataSeeder implements CommandLineRunner {

    private final PostRepository postRepository;

    public BoardDataSeeder(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    public void run(String... args) {
        postRepository.count()
                .filter(count -> count == 0)
                .flatMapMany(count -> postRepository.saveAll(buildSamplePosts()))
                .then()
                .block();
    }

    private List<Post> buildSamplePosts() {
        List<Post> posts = new ArrayList<>();
        for (int i = 1; i <= 23; i++) {
            posts.add(new Post(
                    "샘플 게시글 " + i,
                    i + "번째 샘플 게시글 본문입니다.",
                    "작성자" + ((i % 3) + 1)));
        }
        return posts;
    }
}
