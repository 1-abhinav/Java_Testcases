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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link Pet}.
 */
@DisplayName("Pet Tests")
class PetTests {

	@Test
	@DisplayName("Should return null birthDate when not set")
	void getBirthDate_WhenNotSet_ReturnsNull() {
		Pet pet = new Pet();
		assertThat(pet.getBirthDate()).isNull();
	}

	@Test
	@DisplayName("Should return set birthDate")
	void getBirthDate_WhenSet_ReturnsBirthDate() {
		Pet pet = new Pet();
		LocalDate birthDate = LocalDate.of(2020, 5, 15);
		pet.setBirthDate(birthDate);
		assertThat(pet.getBirthDate()).isEqualTo(birthDate);
	}

	@Test
	@DisplayName("Should set birthDate correctly")
	void setBirthDate_SetsBirthDate() {
		Pet pet = new Pet();
		LocalDate birthDate = LocalDate.of(2019, 3, 10);
		pet.setBirthDate(birthDate);
		assertThat(pet.getBirthDate()).isEqualTo(birthDate);
	}

	@Test
	@DisplayName("Should return null type when not set")
	void getType_WhenNotSet_ReturnsNull() {
		Pet pet = new Pet();
		assertThat(pet.getType()).isNull();
	}

	@Test
	@DisplayName("Should return set type")
	void getType_WhenSet_ReturnsType() {
		Pet pet = new Pet();
		PetType type = new PetType();
		type.setName("Dog");
		pet.setType(type);
		assertThat(pet.getType()).isEqualTo(type);
	}

	@Test
	@DisplayName("Should set type correctly")
	void setType_SetsType() {
		Pet pet = new Pet();
		PetType type = new PetType();
		type.setName("Cat");
		pet.setType(type);
		assertThat(pet.getType()).isEqualTo(type);
	}

	@Test
	@DisplayName("Should return empty visits collection initially")
	void getVisits_Initially_ReturnsEmptyCollection() {
		Pet pet = new Pet();
		Collection<Visit> visits = pet.getVisits();
		assertThat(visits).isEmpty();
	}

	@Test
	@DisplayName("Should add visit to collection")
	void addVisit_AddsVisitToCollection() {
		Pet pet = new Pet();
		Visit visit = new Visit();
		visit.setDescription("Checkup");
		pet.addVisit(visit);
		assertThat(pet.getVisits()).hasSize(1);
		assertThat(pet.getVisits()).contains(visit);
	}

	@Test
	@DisplayName("Should add multiple visits to collection")
	void addVisit_AddsMultipleVisits() {
		Pet pet = new Pet();
		Visit visit1 = new Visit();
		visit1.setDescription("Checkup");
		Visit visit2 = new Visit();
		visit2.setDescription("Vaccination");
		pet.addVisit(visit1);
		pet.addVisit(visit2);
		assertThat(pet.getVisits()).hasSize(2);
		assertThat(pet.getVisits()).contains(visit1, visit2);
	}

}
