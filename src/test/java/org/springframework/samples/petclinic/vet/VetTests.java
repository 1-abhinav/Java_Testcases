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
package org.springframework.samples.petclinic.vet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link Vet}.
 */
@DisplayName("Vet Tests")
class VetTests {

	@Test
	@DisplayName("Should return empty list when specialties is null")
	void getSpecialties_WhenNull_ReturnsEmptyList() {
		Vet vet = new Vet();
		List<Specialty> specialties = vet.getSpecialties();
		assertThat(specialties).isEmpty();
	}

	@Test
	@DisplayName("Should return sorted specialties list")
	void getSpecialties_ReturnsSortedList() {
		Vet vet = new Vet();
		Specialty specialty1 = new Specialty();
		specialty1.setName("Dentistry");
		Specialty specialty2 = new Specialty();
		specialty2.setName("Surgery");
		Specialty specialty3 = new Specialty();
		specialty3.setName("Radiology");
		vet.addSpecialty(specialty1);
		vet.addSpecialty(specialty2);
		vet.addSpecialty(specialty3);
		List<Specialty> specialties = vet.getSpecialties();
		assertThat(specialties).hasSize(3);
		assertThat(specialties.get(0).getName()).isEqualTo("Dentistry");
		assertThat(specialties.get(1).getName()).isEqualTo("Radiology");
		assertThat(specialties.get(2).getName()).isEqualTo("Surgery");
	}

	@Test
	@DisplayName("Should return zero specialties count when null")
	void getNrOfSpecialties_WhenNull_ReturnsZero() {
		Vet vet = new Vet();
		assertThat(vet.getNrOfSpecialties()).isZero();
	}

	@Test
	@DisplayName("Should return correct specialties count")
	void getNrOfSpecialties_ReturnsCount() {
		Vet vet = new Vet();
		Specialty specialty1 = new Specialty();
		specialty1.setName("Dentistry");
		Specialty specialty2 = new Specialty();
		specialty2.setName("Surgery");
		vet.addSpecialty(specialty1);
		vet.addSpecialty(specialty2);
		assertThat(vet.getNrOfSpecialties()).isEqualTo(2);
	}

	@Test
	@DisplayName("Should add specialty and initialize set if null")
	void addSpecialty_InitializesSetIfNull() {
		Vet vet = new Vet();
		Specialty specialty = new Specialty();
		specialty.setName("Dentistry");
		vet.addSpecialty(specialty);
		assertThat(vet.getNrOfSpecialties()).isEqualTo(1);
		assertThat(vet.getSpecialties()).contains(specialty);
	}

	@Test
	@DisplayName("Should add multiple specialties")
	void addSpecialty_AddsMultipleSpecialties() {
		Vet vet = new Vet();
		Specialty specialty1 = new Specialty();
		specialty1.setName("Dentistry");
		Specialty specialty2 = new Specialty();
		specialty2.setName("Surgery");
		vet.addSpecialty(specialty1);
		vet.addSpecialty(specialty2);
		assertThat(vet.getNrOfSpecialties()).isEqualTo(2);
		assertThat(vet.getSpecialties()).contains(specialty1, specialty2);
	}

	@Test
	@DisplayName("Should initialize specialties set when accessing internal method")
	void getSpecialtiesInternal_InitializesSetIfNull() {
		Vet vet = new Vet();
		java.util.Set<Specialty> specialties = vet.getSpecialtiesInternal();
		assertThat(specialties).isNotNull();
		assertThat(specialties).isEmpty();
	}

	@Test
	@DisplayName("Should return same set on multiple calls to getSpecialtiesInternal")
	void getSpecialtiesInternal_ReturnsSameSet() {
		Vet vet = new Vet();
		java.util.Set<Specialty> set1 = vet.getSpecialtiesInternal();
		java.util.Set<Specialty> set2 = vet.getSpecialtiesInternal();
		assertThat(set1).isSameAs(set2);
	}

}
