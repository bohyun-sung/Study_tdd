package com.tdd.study;

import org.junit.jupiter.api.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class LifecycleTest {

    private int count = 0;

    @BeforeAll
    static void beforeAll() {
        System.out.println("BeforeAll 실행");
    }

    @BeforeEach
    void beforeEach() {
        System.out.println("BeforeEach 실행");
    }

    @Test
    void test1() {
        count++;
        System.out.println("test1 count = " + count);
    }

    @Test
    void test2() {
        count++;
        System.out.println("test2 count = " + count);
    }

    @Test
    void test3() {
        count++;
        System.out.println("test3 count = " + count);
    }

    @AfterEach
    void afterEach() {
        System.out.println("AfterEach 실행");
    }

    @AfterAll
    static void afterAll() {
        System.out.println("AfterAll 실행");
    }
}
