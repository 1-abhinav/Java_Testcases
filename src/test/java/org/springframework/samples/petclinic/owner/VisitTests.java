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

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link Visit}.
 */
@DisplayName("Visit Tests")
class VisitTests {

	@Test
	@DisplayName("Should set date to current date in default constructor")
	void constructor_SetsDateToCurrentDate() {
		Visit visit = new Visit();
		assertThat(visit.getDate()).isEqualTo(LocalDate.now());
	}

	@Test
	@DisplayName("Should return set date")
	void getDate_ReturnsSetDate() {
		Visit visit = new Visit();
		LocalDate testDate = LocalDate.of(2024, 1, 15);
		visit.setDate(testDate);
		assertThat(visit.getDate()).isEqualTo(testDate);
	}

	@Test
	@DisplayName("Should set date correctly")
	void setDate_SetsDate() {
		Visit visit = new Visit();
		LocalDate testDate = LocalDate.of(2024, 6, 20);
		visit.setDate(testDate);
		assertThat(visit.getDate()).isEqualTo(testDate);
	}

	@Test
	@DisplayName("Should return null description when not set")
	void getDescription_WhenNotSet_ReturnsNull() {
		Visit visit = new Visit();
		assertThat(visit.getDescription()).isNull();
	}

	@Test
	@DisplayName("Should return set description")
	void getDescription_WhenSet_ReturnsDescription() {
		Visit visit = new Visit();
		visit.setDescription("Annual checkup");
		assertThat(visit.getDescription()).isEqualTo("Annual checkup");
	}

	@Test
	@DisplayName("Should set description correctly")
	void setDescription_SetsDescription() {
		Visit visit = new Visit();
		visit.setDescription("Vaccination");
		assertThat(visit.getDescription()).isEqualTo("Vaccination");
	}

}
