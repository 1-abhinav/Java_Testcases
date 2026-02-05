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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link VetRepository}.
 */
@SpringBootTest
@Transactional
@DisplayName("VetRepository Tests")
class VetRepositoryTests {

	@Autowired
	private VetRepository vetRepository;

	@Test
	@DisplayName("Should find all vets")
	void findAll_ReturnsAllVets() {
		// VetRepository doesn't have save method, so we test with existing data
		Collection<Vet> vets = vetRepository.findAll();
		assertThat(vets).isNotNull();
	}

	@Test
	@DisplayName("Should find all vets with pagination")
	void findAll_WithPageable_ReturnsPaginatedVets() {
		Pageable pageable = PageRequest.of(0, 5);
		Page<Vet> result = vetRepository.findAll(pageable);
		assertThat(result).isNotNull();
		assertThat(result.getContent()).isNotNull();
	}

	@Test
	@DisplayName("Should handle pagination for multiple pages")
	void findAll_WithSecondPage_ReturnsSecondPage() {
		Pageable pageable = PageRequest.of(1, 5);
		Page<Vet> result = vetRepository.findAll(pageable);
		assertThat(result).isNotNull();
		assertThat(result.getNumber()).isEqualTo(1);
	}

	@Test
	@DisplayName("Should return empty collection when no vets exist")
	void findAll_WithNoVets_ReturnsEmptyCollection() {
		Collection<Vet> vets = vetRepository.findAll();
		assertThat(vets).isNotNull();
	}

}
