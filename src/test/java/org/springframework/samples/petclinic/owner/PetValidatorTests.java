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
import org.springframework.samples.petclinic.model.Person;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link PetValidator}.
 */
@DisplayName("PetValidator Tests")
class PetValidatorTests {

	private PetValidator validator;

	@BeforeEach
	void setUp() {
		validator = new PetValidator();
	}

	@Test
	@DisplayName("Should support Pet class")
	void supports_WithPetClass_ReturnsTrue() {
		assertThat(validator.supports(Pet.class)).isTrue();
	}

	@Test
	@DisplayName("Should not support non-Pet class")
	void supports_WithNonPetClass_ReturnsFalse() {
		assertThat(validator.supports(Person.class)).isFalse();
		assertThat(validator.supports(String.class)).isFalse();
		assertThat(validator.supports(Object.class)).isFalse();
	}

	@Test
	@DisplayName("Should not have errors for valid pet")
	void validate_WithValidPet_HasNoErrors() {
		Pet pet = new Pet();
		pet.setName("Fluffy");
		PetType type = new PetType();
		type.setName("Cat");
		pet.setType(type);
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		Errors errors = new BeanPropertyBindingResult(pet, "pet");
		validator.validate(pet, errors);
		assertThat(errors.hasErrors()).isFalse();
	}

	@Test
	@DisplayName("Should have error when name is missing")
	void validate_WithMissingName_HasError() {
		Pet pet = new Pet();
		pet.setName(null);
		PetType type = new PetType();
		type.setName("Cat");
		pet.setType(type);
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		Errors errors = new BeanPropertyBindingResult(pet, "pet");
		validator.validate(pet, errors);
		assertThat(errors.hasErrors()).isTrue();
		assertThat(errors.getFieldError("name")).isNotNull();
		assertThat(errors.getFieldError("name").getCode()).isEqualTo("required");
	}

	@Test
	@DisplayName("Should have error when name is empty")
	void validate_WithEmptyName_HasError() {
		Pet pet = new Pet();
		pet.setName("");
		PetType type = new PetType();
		type.setName("Cat");
		pet.setType(type);
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		Errors errors = new BeanPropertyBindingResult(pet, "pet");
		validator.validate(pet, errors);
		assertThat(errors.hasErrors()).isTrue();
		assertThat(errors.getFieldError("name")).isNotNull();
	}

	@Test
	@DisplayName("Should have error when name is blank")
	void validate_WithBlankName_HasError() {
		Pet pet = new Pet();
		pet.setName("   ");
		PetType type = new PetType();
		type.setName("Cat");
		pet.setType(type);
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		Errors errors = new BeanPropertyBindingResult(pet, "pet");
		validator.validate(pet, errors);
		assertThat(errors.hasErrors()).isTrue();
		assertThat(errors.getFieldError("name")).isNotNull();
	}

	@Test
	@DisplayName("Should have error when type is missing for new pet")
	void validate_WithMissingTypeForNewPet_HasError() {
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setType(null);
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		Errors errors = new BeanPropertyBindingResult(pet, "pet");
		validator.validate(pet, errors);
		assertThat(errors.hasErrors()).isTrue();
		assertThat(errors.getFieldError("type")).isNotNull();
		assertThat(errors.getFieldError("type").getCode()).isEqualTo("required");
	}

	@Test
	@DisplayName("Should not have error when type is missing for existing pet")
	void validate_WithMissingTypeForExistingPet_HasNoError() {
		Pet pet = new Pet();
		pet.setId(1);
		pet.setName("Fluffy");
		pet.setType(null);
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		Errors errors = new BeanPropertyBindingResult(pet, "pet");
		validator.validate(pet, errors);
		assertThat(errors.hasFieldErrors("type")).isFalse();
	}

	@Test
	@DisplayName("Should have error when birth date is missing")
	void validate_WithMissingBirthDate_HasError() {
		Pet pet = new Pet();
		pet.setName("Fluffy");
		PetType type = new PetType();
		type.setName("Cat");
		pet.setType(type);
		pet.setBirthDate(null);
		Errors errors = new BeanPropertyBindingResult(pet, "pet");
		validator.validate(pet, errors);
		assertThat(errors.hasErrors()).isTrue();
		assertThat(errors.getFieldError("birthDate")).isNotNull();
		assertThat(errors.getFieldError("birthDate").getCode()).isEqualTo("required");
	}

	@Test
	@DisplayName("Should have multiple errors when multiple fields are invalid")
	void validate_WithMultipleInvalidFields_HasMultipleErrors() {
		Pet pet = new Pet();
		pet.setName(null);
		pet.setType(null);
		pet.setBirthDate(null);
		Errors errors = new BeanPropertyBindingResult(pet, "pet");
		validator.validate(pet, errors);
		assertThat(errors.hasErrors()).isTrue();
		assertThat(errors.getFieldError("name")).isNotNull();
		assertThat(errors.getFieldError("type")).isNotNull();
		assertThat(errors.getFieldError("birthDate")).isNotNull();
	}

}
