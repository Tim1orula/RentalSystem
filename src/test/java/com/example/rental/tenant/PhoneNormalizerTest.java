package com.example.rental.tenant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhoneNormalizerTest {

    @Test
    void sameNumberInDifferentFormsMatches() {
        assertEquals("0712345678", PhoneNormalizer.normalize("0712 345 678"));
        assertEquals("0712345678", PhoneNormalizer.normalize("+254 712 345 678"));
        assertEquals("0712345678", PhoneNormalizer.normalize("254712345678"));
        assertEquals("0712345678", PhoneNormalizer.normalize("00254712345678"));
        assertEquals("0712345678", PhoneNormalizer.normalize("712345678"));
    }

    @Test
    void emptyInputGivesNull() {
        assertNull(PhoneNormalizer.normalize(null));
        assertNull(PhoneNormalizer.normalize("  "));
    }
}
