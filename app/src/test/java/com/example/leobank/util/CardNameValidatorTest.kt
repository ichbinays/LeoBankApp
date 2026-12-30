package com.example.leobank.util

import com.example.leobank.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CardNameValidatorTest {

    @Test
    fun normalize_convertsAzerbaijaniCharactersAndCollapsesSpaces() {
        val input = "  əli  məmmədov  "
        val normalized = CardNameNormalizer.normalize(input)
        assertEquals("ALI MAMMADOV", normalized)
    }

    @Test
    fun normalize_handlesAllAzerbaijaniSpecialCharacters() {
        val input = "Əli Çingiz Ğəni İsmayıl Ömər Şahlar Ülvi"
        val normalized = CardNameNormalizer.normalize(input)
        assertEquals("ALI CINGIZ GANI ISMAYIL OMAR SAHLAR ULVI", normalized)
    }

    @Test
    fun validate_kamalName_passesWithoutFalsePositive() {
        val result = CardNameValidator.validate("Kamal Sabanov")
        assertTrue(result is CardNameValidator.ValidationResult.Success)
    }

    @Test
    fun validate_singleWord_returnsFormatError() {
        val result = CardNameValidator.validate("Aysun")
        assertTrue(result is CardNameValidator.ValidationResult.Error)
        assertEquals(R.string.card_holder_error_format, (result as CardNameValidator.ValidationResult.Error).messageResId)
    }

    @Test
    fun validate_threeConsecutiveIdenticalCharacters_returnsRepeatedError() {
        val result = CardNameValidator.validate("Nigar Caaamal")
        assertTrue(result is CardNameValidator.ValidationResult.Error)
        assertEquals(R.string.card_holder_error_repeated, (result as CardNameValidator.ValidationResult.Error).messageResId)
    }

    @Test
    fun validate_trailingAndLeadingSpaces_normalizedAndPasses() {
        val input = "   Aysun   Aghazade   "
        val normalized = CardNameNormalizer.normalize(input)
        assertEquals("AYSUN AGHAZADE", normalized)
        val result = CardNameValidator.validate(input)
        assertTrue(result is CardNameValidator.ValidationResult.Success)
    }

    @Test
    fun validate_blockedName_returnsBlockedError() {
        val result = CardNameValidator.validate("ADMIN USER")
        assertTrue(result is CardNameValidator.ValidationResult.Error)
        assertEquals(R.string.card_holder_error_blocked, (result as CardNameValidator.ValidationResult.Error).messageResId)
    }
}
