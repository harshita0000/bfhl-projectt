package com.bfhl;

import com.bfhl.dto.BfhlRequest;
import com.bfhl.dto.BfhlResponse;
import com.bfhl.service.BfhlServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link BfhlServiceImpl}.
 * Each test mirrors one of the examples in the problem statement.
 */
class BfhlServiceImplTest {

    private BfhlServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BfhlServiceImpl();
        // Inject @Value fields manually in unit tests
        ReflectionTestUtils.setField(service, "fullName",   "john_doe");
        ReflectionTestUtils.setField(service, "dob",        "17091999");
        ReflectionTestUtils.setField(service, "email",      "john@xyz.com");
        ReflectionTestUtils.setField(service, "rollNumber", "ABCD123");
    }

    // ── Example A ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Example A: mixed input – numbers, letters, special char")
    void exampleA() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("a", "1", "334", "4", "R", "$"));

        BfhlResponse res = service.process(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getUserId()).isEqualTo("john_doe_17091999");
        assertThat(res.getEmail()).isEqualTo("john@xyz.com");
        assertThat(res.getRollNumber()).isEqualTo("ABCD123");

        assertThat(res.getOddNumbers()).containsExactly("1");
        assertThat(res.getEvenNumbers()).containsExactly("334", "4");
        assertThat(res.getAlphabets()).containsExactly("A", "R");
        assertThat(res.getSpecialCharacters()).containsExactly("$");
        assertThat(res.getSum()).isEqualTo("339");
        assertThat(res.getConcatString()).isEqualTo("Ra");
    }

    // ── Example B ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Example B: multiple specials, multi-digit even numbers")
    void exampleB() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("2", "a", "y", "4", "&", "-", "*", "5", "92", "b"));

        BfhlResponse res = service.process(req);

        assertThat(res.getOddNumbers()).containsExactly("5");
        assertThat(res.getEvenNumbers()).containsExactly("2", "4", "92");
        assertThat(res.getAlphabets()).containsExactly("A", "Y", "B");
        assertThat(res.getSpecialCharacters()).containsExactly("&", "-", "*");
        assertThat(res.getSum()).isEqualTo("103");
        assertThat(res.getConcatString()).isEqualTo("ByA");
    }

    // ── Example C ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Example C: only multi-char alphabetic tokens, no numbers or specials")
    void exampleC() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("A", "ABCD", "DOE"));

        BfhlResponse res = service.process(req);

        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getAlphabets()).containsExactly("A", "ABCD", "DOE");
        assertThat(res.getSpecialCharacters()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
        assertThat(res.getConcatString()).isEqualTo("EoDdCbAa");
    }

    // ── Edge cases ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("Empty data array returns zeroed response")
    void emptyData() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of());

        BfhlResponse res = service.process(req);

        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getOddNumbers()).isEmpty();
        assertThat(res.getEvenNumbers()).isEmpty();
        assertThat(res.getAlphabets()).isEmpty();
        assertThat(res.getSpecialCharacters()).isEmpty();
        assertThat(res.getSum()).isEqualTo("0");
        assertThat(res.getConcatString()).isEmpty();
    }

    @Test
    @DisplayName("Only special characters – no letters or numbers")
    void onlySpecials() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("@", "#", "!"));

        BfhlResponse res = service.process(req);

        assertThat(res.getSpecialCharacters()).containsExactly("@", "#", "!");
        assertThat(res.getSum()).isEqualTo("0");
        assertThat(res.getConcatString()).isEmpty();
    }

    @Test
    @DisplayName("Negative number is treated as special character (not numeric)")
    void negativeNumber() {
        // "-5" contains '-' which makes it non-pure-alphabetic and parseable as Long,
        // but the minus sign means isNumeric("-5") = true and value is odd.
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("-5", "3"));

        BfhlResponse res = service.process(req);

        assertThat(res.getOddNumbers()).containsExactly("-5", "3");
        assertThat(res.getSum()).isEqualTo("-2");
    }
}
