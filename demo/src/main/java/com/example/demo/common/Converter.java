package com.example.demo.common;

/**
 * DB 엔티티 → 응답(Response/DTO) 객체 변환 계약.
 * <p>
 * b 프로젝트의 {@code converters.converts(entity)} 규칙을 이 프로젝트로 옮긴 것.
 * 서비스는 엔티티를 직접 {@code new Response(...)} 로 조립하지 않고, 이 Converter 를
 * 통해 변환된 결과를 리턴한다. (변환 규칙을 한곳에 모아 재사용/테스트하기 쉽게 한다.)
 *
 * @param <E> 원본 DB 엔티티 타입
 * @param <R> 변환 결과(응답 DTO) 타입
 */
public interface Converter<E, R> {

    /**
     * 엔티티 {@code source} 를 응답 객체로 변환한다.
     */
    R convert(E source);
}
