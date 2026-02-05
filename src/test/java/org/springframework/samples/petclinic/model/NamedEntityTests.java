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
package org.springframework.samples.petclinic.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link NamedEntity}.
 */
@DisplayName("NamedEntity Tests")
class NamedEntityTests {

	@Test
	@DisplayName("Should return null name when not set")
	void getName_WhenNotSet_ReturnsNull() {
		NamedEntity entity = new NamedEntity();
		assertThat(entity.getName()).isNull();
	}

	@Test
	@DisplayName("Should return set name")
	void getName_WhenSet_ReturnsName() {
		NamedEntity entity = new NamedEntity();
		entity.setName("Test Name");
		assertThat(entity.getName()).isEqualTo("Test Name");
	}

	@Test
	@DisplayName("Should set name correctly")
	void setName_SetsName() {
		NamedEntity entity = new NamedEntity();
		entity.setName("New Name");
		assertThat(entity.getName()).isEqualTo("New Name");
	}

	@Test
	@DisplayName("Should return name in toString when name is set")
	void toString_WhenNameIsSet_ReturnsName() {
		NamedEntity entity = new NamedEntity();
		entity.setName("Test Entity");
		assertThat(entity.toString()).isEqualTo("Test Entity");
	}

	@Test
	@DisplayName("Should return null placeholder in toString when name is null")
	void toString_WhenNameIsNull_ReturnsNullPlaceholder() {
		NamedEntity entity = new NamedEntity();
		assertThat(entity.toString()).isEqualTo("<null>");
	}

}
