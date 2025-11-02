package com.htkg.htkgbackend.controller;


import java.util.concurrent.CompletableFuture;

public class Main {
    public static void main(String[] args) {
        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {

            return "First Result";
        });

        // 处理结果
        future.thenAccept(result -> {
            System.out.println("Received: " + result);
            try {
                executeNextCode(); // 执行后续代码
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        // 等待任务完成
        future.join();
    }

    public static void executeNextCode() throws InterruptedException {
        Thread.sleep(5000); // 模拟延迟
        System.out.println("业务逻辑");
    }
}