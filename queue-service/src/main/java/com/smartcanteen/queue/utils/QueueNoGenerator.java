package com.smartcanteen.queue.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class QueueNoGenerator {

    private static final AtomicInteger SEQUENCE = new AtomicInteger(1);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyMMdd");

    public static String generate(String prefix) {
        String date = LocalDateTime.now().format(FORMATTER);
        int seq = SEQUENCE.getAndIncrement() % 1000;
        return prefix + date + String.format("%03d", seq);
    }

    public static void reset() {
        SEQUENCE.set(1);
    }
}