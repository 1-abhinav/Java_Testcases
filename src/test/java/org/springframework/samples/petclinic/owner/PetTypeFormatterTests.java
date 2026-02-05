/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.format.Formatter;

import java.text.ParseException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link PetTypeFormatter}.
 */
@DisplayName("PetTypeFormatter Tests")
class PetTypeFormatterTests {

	private PetTypeFormatter formatter;

	private PetTypeRepository repository;

	@BeforeEach
	void setUp() {
		repository = mock(PetTypeRepository.class);
		formatter = new PetTypeFormatter(repository);
	}

	@Test
	@DisplayName("Should print pet type name")
	void print_WithPetType_ReturnsName() {
		PetType petType = new PetType();
		petType.setName("Dog");
		String result = formatter.print(petType, Locale.ENGLISH);
		assertThat(result).isEqualTo("Dog");
	}

	@Test
	@DisplayName("Should print null placeholder when name is null")
	void print_WithNullName_ReturnsNullPlaceholder() {
		PetType petType = new PetType();
		petType.setName(null);
		String result = formatter.print(petType, Locale.ENGLISH);
		assertThat(result).isEqualTo("<null>");
	}

	@Test
	@DisplayName("Should parse valid pet type name")
	void parse_WithValidName_ReturnsPetType() throws ParseException {
		PetType dogType = new PetType();
		dogType.setName("Dog");
		PetType catType = new PetType();
		catType.setName("Cat");
		Collection<PetType> types = Arrays.asList(dogType, catType);
		when(repository.findPetTypes()).thenReturn((java.util.List<PetType>) types);
		PetType result = formatter.parse("Dog", Locale.ENGLISH);
		assertThat(result).isEqualTo(dogType);
	}

	@Test
	@DisplayName("Should parse pet type name case-sensitively")
	void parse_WithCaseSensitiveName_ReturnsPetType() throws ParseException {
		PetType dogType = new PetType();
		dogType.setName("Dog");
		Collection<PetType> types = Arrays.asList(dogType);
		when(repository.findPetTypes()).thenReturn((java.util.List<PetType>) types);
		PetType result = formatter.parse("Dog", Locale.ENGLISH);
		assertThat(result).isEqualTo(dogType);
	}

	@Test
	@DisplayName("Should throw ParseException when pet type not found")
	void parse_WithInvalidName_ThrowsParseException() {
		PetType dogType = new PetType();
		dogType.setName("Dog");
		Collection<PetType> types = Arrays.asList(dogType);
		when(repository.findPetTypes()).thenReturn((java.util.List<PetType>) types);
		assertThatExceptionOfType(ParseException.class).isThrownBy(() -> formatter.parse("InvalidType", Locale.ENGLISH))
			.withMessage("type not found: InvalidType");
	}

	@Test
	@DisplayName("Should throw ParseException when pet type name is case mismatch")
	void parse_WithCaseMismatch_ThrowsParseException() {
		PetType dogType = new PetType();
		dogType.setName("Dog");
		Collection<PetType> types = Arrays.asList(dogType);
		when(repository.findPetTypes()).thenReturn((java.util.List<PetType>) types);
		assertThatExceptionOfType(ParseException.class).isThrownBy(() -> formatter.parse("dog", Locale.ENGLISH))
			.withMessage("type not found: dog");
	}

	@Test
	@DisplayName("Should handle empty pet types collection")
	void parse_WithEmptyCollection_ThrowsParseException() {
		when(repository.findPetTypes()).thenReturn(java.util.Collections.emptyList());
		assertThatExceptionOfType(ParseException.class).isThrownBy(() -> formatter.parse("Dog", Locale.ENGLISH))
			.withMessage("type not found: Dog");
	}

}
