package com.halcyon.uniplace.ai;

import com.halcyon.uniplace.domain.Student;
import com.halcyon.uniplace.domain.Posting;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PromptBuilderTest {

    private final PromptBuilder builder = new PromptBuilder();

    private AiRequestContext context() {
        Student student = mock(Student.class);
        when(student.getFullName()).thenReturn("Test Student");
        when(student.getStudentNumber()).thenReturn("12345678");
        when(student.getGpa()).thenReturn(new BigDecimal("3.75"));

        Posting posting = mock(Posting.class);
        when(posting.getTitle()).thenReturn("Backend Developer Intern");
        when(posting.getRequiredSkills()).thenReturn(List.of("Java", "SQL"));
        when(posting.getNiceToHaveSkills()).thenReturn(List.of("Git"));

        return new AiRequestContext(student, posting,
                "I have experience in Java and SQL.");
    }

    @Test
    void personalDataIsNotIncluded() {
        String prompt = builder.feedbackPrompt(context())
                .get(0).content();

        assertAll(
            () -> assertFalse(prompt.contains("Test Student")),
            () -> assertFalse(prompt.contains("12345678")),
            () -> assertFalse(prompt.contains("3.75"))
        );
    }

    @Test
    void internalThresholdIsNotIncluded() {
        String prompt = builder.feedbackPrompt(context())
                .get(0).content();

        assertFalse(prompt.contains("score below 60"));
    }

    @Test
    void feedbackExampleUsesIntegerScore() {
        String prompt = builder.feedbackPrompt(context())
                .get(0).content();

        assertFalse(prompt.contains("\"score\": 8.5"));
    }
}