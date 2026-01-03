package com.ai.ollama;

import org.junit.jupiter.api.Test;
class OllamaSpringAiApplicationMainTest {

    @Test
    void mainStartsWithMinimalConfig() {
        String previousWebType = System.getProperty("spring.main.web-application-type");
        String previousLazy = System.getProperty("spring.main.lazy-initialization");
        String previousExclude = System.getProperty("spring.autoconfigure.exclude");
        try {
            System.setProperty("spring.main.web-application-type", "none");
            System.setProperty("spring.main.lazy-initialization", "true");
            System.setProperty(
                    "spring.autoconfigure.exclude",
                    "org.springframework.ai.autoconfigure.ollama.OllamaAutoConfiguration"
            );

            OllamaSpringAiApplication.main(new String[] {});
        } finally {
            restoreProperty("spring.main.web-application-type", previousWebType);
            restoreProperty("spring.main.lazy-initialization", previousLazy);
            restoreProperty("spring.autoconfigure.exclude", previousExclude);
        }
    }

    private static void restoreProperty(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }
}
